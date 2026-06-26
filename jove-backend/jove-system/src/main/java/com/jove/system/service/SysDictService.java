package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.common.core.SortItem;
import com.jove.common.exception.ServiceException;
import com.jove.system.domain.dto.SysDictForm;
import com.jove.system.domain.dto.SysDictQuery;
import com.jove.system.domain.entity.SysDict;
import com.jove.system.domain.vo.SysDictVo;
import com.jove.system.mapper.SysDictMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysDictService {

    private static final String CACHE_KEY_PREFIX = "sys_dict:TYPE:";
    private static final long CACHE_EXPIRE_HOURS = 24;

    private static final int NODE_TYPE_TYPE = 1;
    private static final int NODE_TYPE_DATA = 2;
    private static final long ROOT_PARENT_ID = 0L;

    private final SysDictMapper sysDictMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public PageResult<SysDictVo> page(SysDictQuery query, int pageNum, int pageSize) {
        LambdaQueryWrapper<SysDict> wrapper = buildQueryWrapper(query);
        wrapper.orderByAsc(SysDict::getParentId, SysDict::getSort, SysDict::getId);

        Page<SysDict> page = sysDictMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<SysDictVo> voList = page.getRecords().stream().map(this::toVo).toList();
        return new PageResult<>(voList, page.getTotal());
    }

    public SysDictVo getById(Long id) {
        SysDict entity = sysDictMapper.selectById(id);
        if (entity == null) {
            throw new ServiceException("字典不存在");
        }
        return toVo(entity);
    }

    public List<SysDictVo> tree(SysDictQuery query) {
        LambdaQueryWrapper<SysDict> wrapper = buildQueryWrapper(query);
        wrapper.orderByAsc(SysDict::getParentId, SysDict::getSort, SysDict::getId);

        List<SysDictVo> all = sysDictMapper.selectList(wrapper).stream().map(this::toVo).toList();
        Map<Long, List<SysDictVo>> childrenMap = all.stream()
                .filter(item -> !Objects.equals(item.getParentId(), ROOT_PARENT_ID))
                .collect(Collectors.groupingBy(SysDictVo::getParentId));

        return all.stream()
                .filter(item -> Objects.equals(item.getParentId(), ROOT_PARENT_ID))
                .peek(item -> item.setChildren(buildTreeChildren(item.getId(), childrenMap)))
                .toList();
    }

    public List<SysDictVo> treeSelect() {
        SysDictQuery query = new SysDictQuery();
        query.setStatus(1);
        query.setNodeType(NODE_TYPE_TYPE);
        return tree(query);
    }

    @SuppressWarnings("unchecked")
    public List<SysDictVo> getByDictType(String dictType) {
        if (StrUtil.isBlank(dictType)) {
            return Collections.emptyList();
        }

        String cacheKey = CACHE_KEY_PREFIX + dictType;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return (List<SysDictVo>) cached;
        }

        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, dictType);
        wrapper.eq(SysDict::getNodeType, NODE_TYPE_DATA);
        wrapper.eq(SysDict::getStatus, 1);
        wrapper.orderByAsc(SysDict::getSort, SysDict::getId);

        List<SysDictVo> voList = sysDictMapper.selectList(wrapper).stream().map(this::toVo).toList();
        redisTemplate.opsForValue().set(cacheKey, voList, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        return voList;
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(SysDictForm form) {
        normalizeCreateForm(form);
        SysDict entity = new SysDict();
        BeanUtils.copyProperties(form, entity);
        sysDictMapper.insert(entity);
        evictCache(form.getDictType());
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysDictForm form) {
        SysDict existing = sysDictMapper.selectById(form.getId());
        if (existing == null) {
            throw new ServiceException("字典不存在");
        }

        form.setNodeType(existing.getNodeType());
        normalizeUpdateForm(form, existing);

        BeanUtils.copyProperties(form, existing);
        sysDictMapper.updateById(existing);
        evictCache(form.getDictType());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        Set<String> evictTypes = new HashSet<>();
        for (Long id : ids) {
            SysDict entity = sysDictMapper.selectById(id);
            if (entity == null) {
                continue;
            }

            ensureNotSystem(entity);
            if (entity.getNodeType() == NODE_TYPE_TYPE) {
                deleteChildrenRecursive(entity.getId(), evictTypes);
            }

            sysDictMapper.deleteById(id);
            addEvictType(evictTypes, entity.getDictType());
        }
        evictTypes.forEach(this::evictCache);
    }

    public void updateSort(List<SortItem> items) {
        Set<String> evictTypes = new HashSet<>();
        for (SortItem item : items) {
            SysDict entity = sysDictMapper.selectById(item.getId());
            if (entity == null) {
                continue;
            }
            entity.setSort(item.getSort());
            sysDictMapper.updateById(entity);
            addEvictType(evictTypes, entity.getDictType());
        }
        evictTypes.forEach(this::evictCache);
    }

    private LambdaQueryWrapper<SysDict> buildQueryWrapper(SysDictQuery query) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getDictName()), SysDict::getDictName, query.getDictName());
        wrapper.like(StrUtil.isNotBlank(query.getDictType()), SysDict::getDictType, query.getDictType());
        wrapper.eq(query.getNodeType() != null, SysDict::getNodeType, query.getNodeType());
        wrapper.eq(query.getParentId() != null, SysDict::getParentId, query.getParentId());
        wrapper.eq(query.getStatus() != null, SysDict::getStatus, query.getStatus());
        return wrapper;
    }

    private List<SysDictVo> buildTreeChildren(Long parentId, Map<Long, List<SysDictVo>> childrenMap) {
        List<SysDictVo> children = childrenMap.get(parentId);
        if (children == null || children.isEmpty()) {
            return Collections.emptyList();
        }
        children.forEach(child -> child.setChildren(buildTreeChildren(child.getId(), childrenMap)));
        return children;
    }

    private void normalizeCreateForm(SysDictForm form) {
        if (form.getNodeType() == null) {
            form.setNodeType(NODE_TYPE_TYPE);
        }
        normalizeDefaults(form);
        if (form.getNodeType() == NODE_TYPE_TYPE) {
            normalizeTypeForm(form, null);
            return;
        }
        if (form.getNodeType() == NODE_TYPE_DATA) {
            normalizeDataForm(form, null);
            return;
        }
        throw new ServiceException("字典节点类型无效");
    }

    private void normalizeUpdateForm(SysDictForm form, SysDict existing) {
        normalizeDefaults(form);
        if (form.getNodeType() == NODE_TYPE_TYPE) {
            String oldType = existing.getDictType();
            normalizeTypeForm(form, form.getId());
            if (!Objects.equals(oldType, form.getDictType())) {
                updateChildrenDictType(oldType, form.getDictType());
                evictCache(oldType);
            }
            return;
        }

        String oldType = existing.getDictType();
        normalizeDataForm(form, form.getId());
        if (!Objects.equals(oldType, form.getDictType())) {
            evictCache(oldType);
        }
    }

    private void normalizeDefaults(SysDictForm form) {
        if (form.getStatus() == null) {
            form.setStatus(1);
        }
        if (form.getSort() == null) {
            form.setSort(0);
        }
        if (form.getIsDefault() == null) {
            form.setIsDefault(0);
        }
    }

    private void normalizeTypeForm(SysDictForm form, Long excludeId) {
        if (StrUtil.isBlank(form.getDictName())) {
            throw new ServiceException("字典名称不能为空");
        }
        if (StrUtil.isBlank(form.getDictType())) {
            throw new ServiceException("字典类型编码不能为空");
        }
        form.setParentId(ROOT_PARENT_ID);
        form.setDictValue(null);
        checkDictTypeUnique(form.getDictType(), excludeId);
    }

    private void normalizeDataForm(SysDictForm form, Long excludeId) {
        if (StrUtil.isBlank(form.getDictName())) {
            throw new ServiceException("字典名称不能为空");
        }
        if (form.getParentId() == null || form.getParentId() <= ROOT_PARENT_ID) {
            throw new ServiceException("字典数据必须选择所属字典类型");
        }
        if (StrUtil.isBlank(form.getDictValue())) {
            throw new ServiceException("字典键值不能为空");
        }

        SysDict parent = sysDictMapper.selectById(form.getParentId());
        if (parent == null
                || parent.getNodeType() != NODE_TYPE_TYPE
                || !Objects.equals(parent.getParentId(), ROOT_PARENT_ID)) {
            throw new ServiceException("字典数据只能挂在字典类型下");
        }

        form.setDictType(parent.getDictType());
        checkDictValueUnique(form.getDictType(), form.getDictValue(), excludeId);
    }

    private void checkDictTypeUnique(String dictType, Long excludeId) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, dictType);
        wrapper.eq(SysDict::getNodeType, NODE_TYPE_TYPE);
        wrapper.ne(excludeId != null, SysDict::getId, excludeId);
        Long count = sysDictMapper.selectCount(wrapper);
        if (count > 0) {
            throw new ServiceException("字典类型'" + dictType + "'已存在");
        }
    }

    private void checkDictValueUnique(String dictType, String dictValue, Long excludeId) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, dictType);
        wrapper.eq(SysDict::getNodeType, NODE_TYPE_DATA);
        wrapper.eq(SysDict::getDictValue, dictValue);
        wrapper.ne(excludeId != null, SysDict::getId, excludeId);
        Long count = sysDictMapper.selectCount(wrapper);
        if (count > 0) {
            throw new ServiceException("字典键值'" + dictValue + "'已存在");
        }
    }

    private void updateChildrenDictType(String oldType, String newType) {
        if (StrUtil.isBlank(oldType) || Objects.equals(oldType, newType)) {
            return;
        }

        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictType, oldType);
        wrapper.eq(SysDict::getNodeType, NODE_TYPE_DATA);
        List<SysDict> children = sysDictMapper.selectList(wrapper);
        for (SysDict child : children) {
            child.setDictType(newType);
            sysDictMapper.updateById(child);
        }
    }

    private void deleteChildrenRecursive(Long parentId, Set<String> evictTypes) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getParentId, parentId);
        List<SysDict> children = new ArrayList<>(sysDictMapper.selectList(wrapper));

        for (SysDict child : children) {
            ensureNotSystem(child);
            if (child.getNodeType() == NODE_TYPE_TYPE) {
                deleteChildrenRecursive(child.getId(), evictTypes);
            }
            sysDictMapper.deleteById(child.getId());
            addEvictType(evictTypes, child.getDictType());
        }
    }

    private void ensureNotSystem(SysDict entity) {
        if (entity.getIsSystem() != null && entity.getIsSystem() == 1) {
            throw new ServiceException("系统内置字典「" + entity.getDictName() + "」禁止删除");
        }
    }

    private void addEvictType(Set<String> evictTypes, String dictType) {
        if (StrUtil.isNotBlank(dictType)) {
            evictTypes.add(dictType);
        }
    }

    private void evictCache(String dictType) {
        if (StrUtil.isNotBlank(dictType)) {
            redisTemplate.delete(CACHE_KEY_PREFIX + dictType);
        }
    }

    private SysDictVo toVo(SysDict entity) {
        SysDictVo vo = new SysDictVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
