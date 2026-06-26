package com.jove.system.listener;

import com.jove.framework.event.OperLogEvent;
import com.jove.system.domain.entity.SysOperLog;
import com.jove.system.service.SysOperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 操作日志异步监听器
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperLogListener {

    private final SysOperLogService sysOperLogService;

    @Async("logTaskExecutor")
    @EventListener
    public void handleOperLogEvent(OperLogEvent event) {
        try {
            SysOperLog operLog = new SysOperLog();
            operLog.setTitle(event.getTitle());
            operLog.setBusinessType(event.getBusinessType());
            operLog.setMethod(event.getMethod());
            operLog.setRequestMethod(event.getRequestMethod());
            operLog.setOperatorType(event.getOperatorType());
            operLog.setOperName(event.getOperName());
            operLog.setDeptName(event.getDeptName());
            operLog.setOperUrl(event.getOperUrl());
            operLog.setOperIp(event.getOperIp());
            operLog.setOperLocation(event.getOperLocation());
            operLog.setOperParam(event.getOperParam());
            operLog.setJsonResult(event.getJsonResult());
            operLog.setStatus(event.getStatus());
            operLog.setErrorMsg(event.getErrorMsg());
            operLog.setOperTime(event.getOperTime());
            operLog.setCostTime(event.getCostTime());
            sysOperLogService.recordLog(operLog);
        } catch (Exception e) {
            log.error("操作日志异步入库失败", e);
        }
    }
}
