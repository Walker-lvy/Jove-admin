package com.jove.system.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.system.domain.dto.SysDeptForm;
import com.jove.system.domain.dto.SysDeptStatusBody;
import com.jove.system.domain.dto.SysDeptQuery;
import com.jove.system.domain.vo.SysDeptVo;
import com.jove.system.service.SysDeptService;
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
 * 部门管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/system/dept")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService sysDeptService;

    @PreAuthorize("@ss.hasPermission('system:dept:list')")
    @GetMapping("/list")
    public R<List<SysDeptVo>> list(SysDeptQuery query) {
        return R.ok(sysDeptService.list(query));
    }

    @PreAuthorize("@ss.hasPermission('system:dept:list')")
    @GetMapping("/tree")
    public R<List<SysDeptVo>> tree(SysDeptQuery query) {
        return R.ok(sysDeptService.tree(query));
    }

    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    @GetMapping("/{id}")
    public R<SysDeptVo> getInfo(@PathVariable Long id) {
        return R.ok(sysDeptService.getById(id));
    }

    @Log(title = "部门管理", businessType = BusinessTypeEnum.INSERT)
    @PreAuthorize("@ss.hasPermission('system:dept:add')")
    @PostMapping
    public R<Void> add(@Valid @RequestBody SysDeptForm form) {
        sysDeptService.add(form);
        return R.ok();
    }

    @Log(title = "部门管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:dept:edit')")
    @PutMapping
    public R<Void> edit(@Valid @RequestBody SysDeptForm form) {
        sysDeptService.update(form);
        return R.ok();
    }

    @Log(title = "部门管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:dept:edit')")
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@Valid @RequestBody SysDeptStatusBody body) {
        sysDeptService.changeStatus(body.getId(), body.getStatus());
        return R.ok();
    }

    @Log(title = "部门管理", businessType = BusinessTypeEnum.DELETE)
    @PreAuthorize("@ss.hasPermission('system:dept:remove')")
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        sysDeptService.remove(id);
        return R.ok();
    }

    @Log(title = "部门管理", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('system:dept:edit')")
    @PutMapping("/sort")
    public R<Void> updateSort(@RequestBody List<com.jove.common.core.SortItem> items) {
        sysDeptService.updateSort(items);
        return R.ok();
    }
}
