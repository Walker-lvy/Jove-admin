package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.common.exception.ServiceException;
import com.jove.system.domain.dto.SysPostForm;
import com.jove.system.domain.dto.SysPostQuery;
import com.jove.system.domain.entity.SysPost;
import com.jove.system.domain.vo.SysPostVo;
import com.jove.system.mapper.SysPostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 岗位管理服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysPostService {

    private final SysPostMapper sysPostMapper;

    public PageResult<SysPostVo> page(SysPostQuery query) {
        LambdaQueryWrapper<SysPost> wrapper = new LambdaQueryWrapper<SysPost>()
                .like(StrUtil.isNotBlank(query.getPostCode()), SysPost::getPostCode, query.getPostCode())
                .like(StrUtil.isNotBlank(query.getPostName()), SysPost::getPostName, query.getPostName())
                .eq(query.getStatus() != null, SysPost::getStatus, query.getStatus())
                .orderByAsc(SysPost::getSort);
        Page<SysPost> page = sysPostMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<SysPostVo> list = page.getRecords().stream().map(this::toVo).toList();
        return PageResult.of(list, page.getTotal());
    }

    public SysPostVo getById(Long id) {
        SysPost post = sysPostMapper.selectById(id);
        if (post == null) {
            throw new ServiceException("岗位不存在");
        }
        return toVo(post);
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysPostForm form) {
        checkPostCodeUnique(form.getPostCode(), null);
        SysPost post = new SysPost();
        BeanUtils.copyProperties(form, post);
        sysPostMapper.insert(post);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysPostForm form) {
        if (form.getId() == null) {
            throw new ServiceException("岗位ID不能为空");
        }
        if (sysPostMapper.selectById(form.getId()) == null) {
            throw new ServiceException("岗位不存在");
        }
        checkPostCodeUnique(form.getPostCode(), form.getId());
        SysPost post = new SysPost();
        BeanUtils.copyProperties(form, post);
        sysPostMapper.updateById(post);
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(List<Long> ids) {
        for (Long id : ids) {
            int count = sysPostMapper.countUserByPostId(id);
            if (count > 0) {
                SysPost post = sysPostMapper.selectById(id);
                throw new ServiceException("岗位「" + post.getPostName() + "」已分配给用户，不允许删除");
            }
            sysPostMapper.deleteById(id);
        }
    }

    private void checkPostCodeUnique(String postCode, Long excludeId) {
        LambdaQueryWrapper<SysPost> wrapper = new LambdaQueryWrapper<SysPost>()
                .eq(SysPost::getPostCode, postCode)
                .ne(excludeId != null, SysPost::getId, excludeId);
        if (sysPostMapper.selectCount(wrapper) > 0) {
            throw new ServiceException("岗位编码「" + postCode + "」已存在");
        }
    }

    private SysPostVo toVo(SysPost entity) {
        SysPostVo vo = new SysPostVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        SysPost post = sysPostMapper.selectById(id);
        if (post == null) {
            throw new ServiceException("岗位不存在");
        }
        post.setStatus(status);
        sysPostMapper.updateById(post);
    }

    /**
     * 批量更新排序
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(List<com.jove.common.core.SortItem> items) {
        for (com.jove.common.core.SortItem item : items) {
            SysPost post = sysPostMapper.selectById(item.getId());
            if (post == null) continue;
            post.setSort(item.getSort());
            sysPostMapper.updateById(post);
        }
    }
}
