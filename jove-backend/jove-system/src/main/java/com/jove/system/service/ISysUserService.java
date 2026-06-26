package com.jove.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jove.system.domain.dto.form.SysUserForm;
import com.jove.system.domain.dto.query.SysUserQuery;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.domain.vo.detail.SysUserDetailVo;
import com.jove.common.core.PageResult;

public interface ISysUserService extends IService<SysUser> {

    PageResult<SysUserDetailVo> list(SysUserQuery query);

    SysUserDetailVo getDetail(Long id);

    void add(SysUserForm form);

    void edit(SysUserForm form);

    void remove(Long[] ids);
}
