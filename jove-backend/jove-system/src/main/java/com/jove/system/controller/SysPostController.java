package com.jove.system.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.system.domain.dto.SysPostForm;
import com.jove.system.domain.dto.SysPostStatusBody;
import com.jove.system.domain.dto.SysPostQuery;
import com.jove.system.domain.vo.SysPostVo;
import com.jove.system.service.SysPostService;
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
 * 岗位管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/system/post")
@RequiredArgsConstructor
public class SysPostController {

    private final SysPostService sysPostService;

    @PreAuthorize("@ss.hasPermission('system:post:list')")
    @GetMapping("/list")
    public R<PageResult<SysPostVo>> list(SysPostQuery query) {
        return R.ok(sysPostService.page(query));
    }

    @PreAuthorize("@ss.hasPermission('system:post:query')")
    @GetMapping("/{id}")
    public R<SysPostVo> getInfo(@PathVariable Long id) {
        return R.ok(sysPostService.getById(id));
    }

    @Log(title = "岗位管理", businessType = BusinessTypeEnum.INSERT)
    @PreAuthorize("@ss.hasPermission('system:post:add')")
    @PostMapping
    public R<Void> add(@Valid @RequestBody SysPostForm form) {
        sysPostService.add(form);
        return R.ok();
    }

    @Log(title = "岗位管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:post:edit')")
    @PutMapping
    public R<Void> edit(@Valid @RequestBody SysPostForm form) {
        sysPostService.update(form);
        return R.ok();
    }

    @Log(title = "岗位管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:post:edit')")
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@Valid @RequestBody SysPostStatusBody body) {
        sysPostService.changeStatus(body.getId(), body.getStatus());
        return R.ok();
    }

    @Log(title = "岗位管理", businessType = BusinessTypeEnum.DELETE)
    @PreAuthorize("@ss.hasPermission('system:post:remove')")
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable List<Long> ids) {
        sysPostService.remove(ids);
        return R.ok();
    }

    @Log(title = "岗位管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:post:edit')")
    @PutMapping("/sort")
    public R<Void> updateSort(@RequestBody List<com.jove.common.core.SortItem> items) {
        sysPostService.updateSort(items);
        return R.ok();
    }
}
