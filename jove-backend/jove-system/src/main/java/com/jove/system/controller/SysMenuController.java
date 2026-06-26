package com.jove.system.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.system.domain.dto.SysMenuForm;
import com.jove.system.domain.dto.SysMenuQuery;
import com.jove.system.domain.dto.SysMenuStatusBody;
import com.jove.system.domain.dto.SysMenuTreeSortItem;
import com.jove.system.domain.vo.SysMenuTreeSelectVo;
import com.jove.system.domain.vo.SysMenuVo;
import com.jove.system.service.SysMenuService;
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
 * 菜单管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService sysMenuService;

    @PreAuthorize("@ss.hasPermission('system:menu:list')")
    @GetMapping("/list")
    public R<PageResult<SysMenuVo>> list(SysMenuQuery query) {
        return R.ok(sysMenuService.list(query));
    }

    @PreAuthorize("@ss.hasPermission('system:menu:list')")
    @GetMapping("/tree")
    public R<List<SysMenuVo>> tree(SysMenuQuery query) {
        return R.ok(sysMenuService.tree(query));
    }

    @GetMapping("/current")
    public R<List<SysMenuVo>> current() {
        return R.ok(sysMenuService.currentUserTree());
    }

    @PreAuthorize("@ss.hasPermission('system:menu:query')")
    @GetMapping("/{id}")
    public R<SysMenuVo> getInfo(@PathVariable Long id) {
        return R.ok(sysMenuService.getById(id));
    }

    @GetMapping("/treeselect")
    public R<List<SysMenuTreeSelectVo>> treeSelect() {
        return R.ok(sysMenuService.treeSelect());
    }

    @Log(title = "菜单管理", businessType = BusinessTypeEnum.INSERT)
    @PreAuthorize("@ss.hasPermission('system:menu:add')")
    @PostMapping
    public R<Void> add(@Valid @RequestBody SysMenuForm form) {
        sysMenuService.add(form);
        return R.ok();
    }

    @Log(title = "菜单管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:menu:edit')")
    @PutMapping
    public R<Void> edit(@Valid @RequestBody SysMenuForm form) {
        sysMenuService.update(form);
        return R.ok();
    }

    @Log(title = "菜单管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:menu:edit')")
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@Valid @RequestBody SysMenuStatusBody body) {
        sysMenuService.changeStatus(body.getId(), body.getStatus());
        return R.ok();
    }

    @Log(title = "菜单管理", businessType = BusinessTypeEnum.DELETE)
    @PreAuthorize("@ss.hasPermission('system:menu:remove')")
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        sysMenuService.remove(id);
        return R.ok();
    }

    @Log(title = "菜单管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:menu:edit')")
    @PutMapping("/sort")
    public R<Void> updateSort(@RequestBody List<com.jove.common.core.SortItem> items) {
        sysMenuService.updateSort(items);
        return R.ok();
    }

    @Log(title = "菜单管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:menu:edit')")
    @PutMapping("/treeSort")
    public R<Void> treeSort(@Valid @RequestBody List<SysMenuTreeSortItem> items) {
        sysMenuService.treeSort(items);
        return R.ok();
    }
}
