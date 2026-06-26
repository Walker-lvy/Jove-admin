package com.jove.system.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.system.domain.dto.SysRoleForm;
import com.jove.system.domain.dto.SysRoleQuery;
import com.jove.system.domain.dto.SysRoleDataScopeBody;
import com.jove.system.domain.dto.SysRoleStatusBody;
import com.jove.system.domain.vo.SysRoleVo;
import com.jove.system.service.SysRoleService;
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
 * 角色管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @PreAuthorize("@ss.hasPermission('system:role:list')")
    @GetMapping("/list")
    public R<PageResult<SysRoleVo>> list(SysRoleQuery query) {
        return R.ok(sysRoleService.page(query));
    }

    @PreAuthorize("@ss.hasPermission('system:role:query')")
    @GetMapping("/{id}")
    public R<SysRoleVo> getInfo(@PathVariable Long id) {
        return R.ok(sysRoleService.getById(id));
    }

    @PreAuthorize("@ss.hasPermission('system:role:query')")
    @GetMapping("/{id}/menus")
    public R<List<Long>> getMenuIds(@PathVariable Long id) {
        return R.ok(sysRoleService.getMenuIds(id));
    }

    @Log(title = "角色管理", businessType = BusinessTypeEnum.GRANT)
    @PreAuthorize("@ss.hasPermission('system:role:edit')")
    @PutMapping("/{id}/menus")
    public R<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(id, menuIds);
        return R.ok();
    }

    @Log(title = "角色管理", businessType = BusinessTypeEnum.INSERT)
    @PreAuthorize("@ss.hasPermission('system:role:add')")
    @PostMapping
    public R<Void> add(@Valid @RequestBody SysRoleForm form) {
        sysRoleService.add(form);
        return R.ok();
    }

    @Log(title = "角色管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:role:edit')")
    @PutMapping
    public R<Void> edit(@Valid @RequestBody SysRoleForm form) {
        sysRoleService.update(form);
        return R.ok();
    }

    @Log(title = "角色管理", businessType = BusinessTypeEnum.DELETE)
    @PreAuthorize("@ss.hasPermission('system:role:remove')")
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable List<Long> ids) {
        sysRoleService.remove(ids);
        return R.ok();
    }

    @Log(title = "角色管理", businessType = BusinessTypeEnum.GRANT)
    @PreAuthorize("@ss.hasPermission('system:role:edit')")
    @PutMapping("/assignDataScope")
    public R<Void> assignDataScope(@Valid @RequestBody SysRoleDataScopeBody body) {
        List<Long> deptIds = body.getDeptIds() != null ? body.getDeptIds() : List.of();
        sysRoleService.assignDataScope(body.getRoleId(), body.getDataScope(), deptIds);
        return R.ok();
    }

    @Log(title = "角色管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:role:edit')")
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@Valid @RequestBody SysRoleStatusBody body) {
        sysRoleService.changeStatus(body.getId(), body.getStatus());
        return R.ok();
    }

    @Log(title = "角色管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:role:edit')")
    @PutMapping("/sort")
    public R<Void> updateSort(@RequestBody List<com.jove.common.core.SortItem> items) {
        sysRoleService.updateSort(items);
        return R.ok();
    }
}
