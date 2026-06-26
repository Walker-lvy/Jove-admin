package com.jove.job.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.job.domain.dto.SysJobLogQuery;
import com.jove.job.domain.entity.SysJobLog;
import com.jove.job.service.SysJobLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 调度日志管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/monitor/jobLog")
@RequiredArgsConstructor
public class SysJobLogController {

    private final SysJobLogService sysJobLogService;

    @PreAuthorize("@ss.hasPermission('monitor:joblog:list')")
    @GetMapping("/list")
    public R<PageResult<SysJobLog>> list(SysJobLogQuery query) {
        return R.ok(sysJobLogService.page(query));
    }

    @Log(title = "调度日志", businessType = BusinessTypeEnum.DELETE)
    @PreAuthorize("@ss.hasPermission('monitor:joblog:remove')")
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable List<Long> ids) {
        sysJobLogService.delete(ids);
        return R.ok();
    }

    @PreAuthorize("@ss.hasPermission('monitor:joblog:clean')")
    @DeleteMapping("/clean")
    public R<Void> clean() {
        sysJobLogService.clean();
        return R.ok();
    }
}
