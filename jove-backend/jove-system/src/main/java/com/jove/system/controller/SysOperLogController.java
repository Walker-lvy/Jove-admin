package com.jove.system.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.system.domain.dto.SysOperLogQuery;
import com.jove.system.domain.entity.SysOperLog;
import com.jove.system.service.SysOperLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/monitor/operlog")
@RequiredArgsConstructor
public class SysOperLogController {

    private final SysOperLogService sysOperLogService;

    @PreAuthorize("@ss.hasPermission('monitor:operlog:list')")
    @GetMapping("/list")
    public R<PageResult<SysOperLog>> list(SysOperLogQuery query) {
        return R.ok(sysOperLogService.page(query));
    }

    @PreAuthorize("@ss.hasPermission('monitor:operlog:remove')")
    @DeleteMapping("/clean")
    public R<Void> clean() {
        sysOperLogService.clean();
        return R.ok();
    }
}
