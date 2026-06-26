package com.jove.job.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.job.domain.dto.SysJobForm;
import com.jove.job.domain.dto.SysJobQuery;
import com.jove.job.domain.entity.SysJob;
import com.jove.job.service.SysJobService;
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
 * 定时任务管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/monitor/job")
@RequiredArgsConstructor
public class SysJobController {

    private final SysJobService sysJobService;

    @PreAuthorize("@ss.hasPermission('monitor:job:list')")
    @GetMapping("/list")
    public R<PageResult<SysJob>> list(SysJobQuery query) {
        return R.ok(sysJobService.page(query));
    }

    @PreAuthorize("@ss.hasPermission('monitor:job:query')")
    @GetMapping("/{id}")
    public R<SysJob> getInfo(@PathVariable Long id) {
        return R.ok(sysJobService.getById(id));
    }

    @Log(title = "定时任务", businessType = BusinessTypeEnum.INSERT)
    @PreAuthorize("@ss.hasPermission('monitor:job:add')")
    @PostMapping
    public R<Void> add(@Valid @RequestBody SysJobForm form) {
        sysJobService.add(form);
        return R.ok();
    }

    @Log(title = "定时任务", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('monitor:job:edit')")
    @PutMapping
    public R<Void> edit(@Valid @RequestBody SysJobForm form) {
        sysJobService.update(form);
        return R.ok();
    }

    @Log(title = "定时任务", businessType = BusinessTypeEnum.DELETE)
    @PreAuthorize("@ss.hasPermission('monitor:job:remove')")
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable List<Long> ids) {
        sysJobService.delete(ids);
        return R.ok();
    }

    @Log(title = "定时任务", businessType = BusinessTypeEnum.UPDATE)
    @PreAuthorize("@ss.hasPermission('monitor:job:changeStatus')")
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody SysJob job) {
        sysJobService.changeStatus(job.getId(), job.getStatus());
        return R.ok();
    }

    @Log(title = "定时任务", businessType = BusinessTypeEnum.OTHER)
    @PreAuthorize("@ss.hasPermission('monitor:job:run')")
    @PutMapping("/run/{id}")
    public R<Void> run(@PathVariable Long id) {
        sysJobService.run(id);
        return R.ok();
    }
}
