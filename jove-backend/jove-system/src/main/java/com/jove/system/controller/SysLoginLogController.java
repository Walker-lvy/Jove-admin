package com.jove.system.controller;

import com.jove.common.annotation.Log;
import com.jove.common.core.PageResult;
import com.jove.common.core.R;
import com.jove.common.enums.BusinessTypeEnum;
import com.jove.system.domain.dto.SysLoginLogQuery;
import com.jove.system.domain.entity.SysLoginLog;
import com.jove.system.service.SysLoginLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录日志管理
 *
 * @author jove
 */
@RestController
@RequestMapping("/monitor/logininfor")
@RequiredArgsConstructor
public class SysLoginLogController {

    private final SysLoginLogService sysLoginLogService;

    @PreAuthorize("@ss.hasPermission('monitor:logininfor:list')")
    @GetMapping("/list")
    public R<PageResult<SysLoginLog>> list(SysLoginLogQuery query) {
        return R.ok(sysLoginLogService.page(query));
    }

    @Log(title = "登录日志", businessType = BusinessTypeEnum.CLEAN)
    @DeleteMapping("/clean")
    public R<Void> clean() {
        sysLoginLogService.clean();
        return R.ok();
    }
}
