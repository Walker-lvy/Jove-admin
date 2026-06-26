package com.jove.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jove.common.core.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import com.jove.system.domain.dto.form.SysUserForm;
import com.jove.system.domain.dto.query.SysUserQuery;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.domain.vo.detail.SysUserDetailVo;
import com.jove.system.mapper.SysUserMapper;
import com.jove.system.service.ISysUserService;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    @Override
    public PageResult<SysUserDetailVo> list(SysUserQuery query) {
        Page<SysUser> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getAvatar() != null, SysUser::getAvatar, query.getAvatar());
        wrapper.eq(query.getCreateBy() != null, SysUser::getCreateBy, query.getCreateBy());
        wrapper.eq(query.getCreateTime() != null, SysUser::getCreateTime, query.getCreateTime());
        wrapper.eq(query.getDeleted() != null, SysUser::getDeleted, query.getDeleted());
        wrapper.eq(query.getDeptId() != null, SysUser::getDeptId, query.getDeptId());
        wrapper.eq(query.getEmail() != null, SysUser::getEmail, query.getEmail());
        wrapper.eq(query.getGender() != null, SysUser::getGender, query.getGender());
        wrapper.eq(query.getLockTime() != null, SysUser::getLockTime, query.getLockTime());
        wrapper.eq(query.getLoginDate() != null, SysUser::getLoginDate, query.getLoginDate());
        wrapper.eq(query.getLoginIp() != null, SysUser::getLoginIp, query.getLoginIp());
        wrapper.eq(query.getMustChangePwd() != null, SysUser::getMustChangePwd, query.getMustChangePwd());
        wrapper.eq(query.getNickname() != null, SysUser::getNickname, query.getNickname());
        wrapper.eq(query.getPassword() != null, SysUser::getPassword, query.getPassword());
        wrapper.eq(query.getPhone() != null, SysUser::getPhone, query.getPhone());
        wrapper.eq(query.getPwdUpdateTime() != null, SysUser::getPwdUpdateTime, query.getPwdUpdateTime());
        wrapper.eq(query.getRemark() != null, SysUser::getRemark, query.getRemark());
        wrapper.eq(query.getStatus() != null, SysUser::getStatus, query.getStatus());
        wrapper.eq(query.getUpdateBy() != null, SysUser::getUpdateBy, query.getUpdateBy());
        wrapper.eq(query.getUpdateTime() != null, SysUser::getUpdateTime, query.getUpdateTime());
        wrapper.eq(query.getUsername() != null, SysUser::getUsername, query.getUsername());
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> result = page(page, wrapper);
        return PageResult.of(result.convert(this::toDetailVo).getRecords(), result.getTotal());
    }

    @Override
    public SysUserDetailVo getDetail(Long id) {
        return toDetailVo(getById(id));
    }

    @Override
    public void add(SysUserForm form) {
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(form, entity);
        save(entity);
    }

    @Override
    public void edit(SysUserForm form) {
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(form, entity);
        updateById(entity);
    }

    @Override
    public void remove(Long[] ids) {
        removeByIds(java.util.Arrays.asList(ids));
    }

    private SysUserDetailVo toDetailVo(SysUser entity) {
        if (entity == null) return null;
        SysUserDetailVo vo = new SysUserDetailVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
