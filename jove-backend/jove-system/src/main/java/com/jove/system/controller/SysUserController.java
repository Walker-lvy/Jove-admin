package com.jove.system.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.system.domain.dto.SysUserForm;
import com.jove.system.domain.dto.SysUserQuery;
import com.jove.system.domain.dto.SysUserResetPwdBody;
import com.jove.system.domain.dto.SysUserStatusBody;
import com.jove.system.domain.vo.SysUserDetailVo;
import com.jove.system.domain.vo.SysUserVo;
import com.jove.system.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @PreAuthorize("@ss.hasPermission('system:user:list')")
    @GetMapping("/list")
    public R<PageResult<SysUserVo>> list(SysUserQuery query) {
        return R.ok(sysUserService.page(query));
    }

    @PreAuthorize("@ss.hasPermission('system:user:query')")
    @GetMapping("/{id}")
    public R<SysUserDetailVo> getInfo(@PathVariable Long id) {
        return R.ok(sysUserService.getDetail(id));
    }

    @Log(title = "用户管理", businessType = BusinessTypeEnum.INSERT)
    @PreAuthorize("@ss.hasPermission('system:user:add')")
    @PostMapping
    public R<Void> add(@Valid @RequestBody SysUserForm form) {
        sysUserService.add(form);
        return R.ok();
    }

    @Log(title = "用户管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:user:edit')")
    @PutMapping
    public R<Void> edit(@Valid @RequestBody SysUserForm form) {
        sysUserService.update(form);
        return R.ok();
    }

    @Log(title = "用户管理", businessType = BusinessTypeEnum.DELETE)
    @PreAuthorize("@ss.hasPermission('system:user:remove')")
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable List<Long> ids) {
        sysUserService.remove(ids);
        return R.ok();
    }

    @Log(title = "用户管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:user:resetPwd')")
    @PutMapping("/resetPwd")
    public R<Void> resetPwd(@Valid @RequestBody SysUserResetPwdBody body) {
        sysUserService.resetPwd(body.getUserId(), body.getNewPassword());
        return R.ok();
    }

    @Log(title = "用户管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:user:edit')")
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@Valid @RequestBody SysUserStatusBody body) {
        sysUserService.changeStatus(body.getUserId(), body.getStatus());
        return R.ok();
    }
}
