package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jove.common.exception.ServiceException;
import com.jove.system.domain.dto.SysDeptForm;
import com.jove.system.domain.dto.SysDeptQuery;
import com.jove.system.domain.entity.SysDept;
import com.jove.system.domain.vo.SysDeptVo;
import com.jove.system.mapper.SysDeptMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门管理服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysDeptService {

    private final SysDeptMapper sysDeptMapper;

    /**
     * 查询部门列表（扁平）
     */
    public List<SysDeptVo> list(SysDeptQuery query) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<SysDept>()
                .like(StrUtil.isNotBlank(query.getDeptName()), SysDept::getDeptName, query.getDeptName())
                .eq(query.getStatus() != null, SysDept::getStatus, query.getStatus())
                .orderByAsc(SysDept::getSort);
        List<SysDept> list = sysDeptMapper.selectList(wrapper);
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    /**
     * 查询部门树
     */
    public List<SysDeptVo> tree(SysDeptQuery query) {
        List<SysDeptVo> all = list(query);
        return buildTree(all);
    }

    /**
     * 获取部门详情
     */
    public SysDeptVo getById(Long id) {
        SysDept dept = sysDeptMapper.selectById(id);
        if (dept == null) {
            throw new ServiceException("部门不存在");
        }
        return toVo(dept);
    }

    /**
     * 新增部门
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(SysDeptForm form) {
        if (form.getParentId() == null) {
            form.setParentId(0L);
        }
        String ancestors = buildAncestors(form.getParentId());
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(form, dept);
        dept.setAncestors(ancestors);
        sysDeptMapper.insert(dept);
    }

    /**
     * 编辑部门
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDeptForm form) {
        if (form.getId() == null) {
            throw new ServiceException("部门ID不能为空");
        }
        SysDept oldDept = sysDeptMapper.selectById(form.getId());
        if (oldDept == null) {
            throw new ServiceException("部门不存在");
        }
        if (form.getId().equals(form.getParentId())) {
            throw new ServiceException("上级部门不能是自己");
        }

        String oldAncestors = oldDept.getAncestors();
        String newAncestors = buildAncestors(form.getParentId() != null ? form.getParentId() : oldDept.getParentId());

        SysDept dept = new SysDept();
        BeanUtils.copyProperties(form, dept);
        dept.setAncestors(newAncestors);
        sysDeptMapper.updateById(dept);

        if (!oldAncestors.equals(newAncestors)) {
            updateChildAncestors(form.getId(), oldAncestors, newAncestors);
        }
    }

    /**
     * 删除部门
     */
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        long childCount = sysDeptMapper.selectCount(
                new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, id));
        if (childCount > 0) {
            throw new ServiceException("存在子部门，不允许删除");
        }
        int userCount = sysDeptMapper.countUserByDeptId(id);
        if (userCount > 0) {
            throw new ServiceException("部门下存在用户，不允许删除");
        }
        sysDeptMapper.deleteById(id);
    }
    private String buildAncestors(Long parentId) {
        if (parentId == null || parentId == 0L) {
            return "0";
        }
        SysDept parent = sysDeptMapper.selectById(parentId);
        if (parent == null) {
            throw new ServiceException("上级部门不存在");
        }
        return parent.getAncestors() + "," + parentId;
    }

    /**
     * 级联更新子孙部门的 ancestors
     */
    private void updateChildAncestors(Long deptId, String oldAncestors, String newAncestors) {
        List<SysDept> children = sysDeptMapper.selectList(
                new LambdaQueryWrapper<SysDept>()
                        .apply("FIND_IN_SET({0}, ancestors)", deptId));
        for (SysDept child : children) {
            String childAncestors = child.getAncestors().replaceFirst(
                    java.util.regex.Pattern.quote(oldAncestors), newAncestors);
            sysDeptMapper.update(null, new LambdaUpdateWrapper<SysDept>()
                    .eq(SysDept::getId, child.getId())
                    .set(SysDept::getAncestors, childAncestors));
        }
    }

    private List<SysDeptVo> buildTree(List<SysDeptVo> all) {
        Map<Long, List<SysDeptVo>> parentIdMap = all.stream()
                .collect(Collectors.groupingBy(SysDeptVo::getParentId));

        all.forEach(node -> {
            List<SysDeptVo> children = parentIdMap.get(node.getId());
            if (children != null) {
                children.sort(Comparator.comparing(SysDeptVo::getSort));
                node.setChildren(children);
            }
        });

        List<SysDeptVo> roots = parentIdMap.getOrDefault(0L, List.of());
        roots.sort(Comparator.comparing(SysDeptVo::getSort));
        return roots;
    }

    private SysDeptVo toVo(SysDept entity) {
        SysDeptVo vo = new SysDeptVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        SysDept dept = sysDeptMapper.selectById(id);
        if (dept == null) {
            throw new ServiceException("部门不存在");
        }
        dept.setStatus(status);
        sysDeptMapper.updateById(dept);
    }

    /**
     * 批量更新排序
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(List<com.jove.common.core.SortItem> items) {
        for (com.jove.common.core.SortItem item : items) {
            SysDept dept = sysDeptMapper.selectById(item.getId());
            if (dept == null) continue;
            dept.setSort(item.getSort());
            sysDeptMapper.updateById(dept);
        }
    }
}
