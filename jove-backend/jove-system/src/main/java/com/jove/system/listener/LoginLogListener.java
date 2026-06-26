package com.jove.system.listener;

import com.jove.framework.event.LoginLogEvent;
import com.jove.system.domain.entity.SysLoginLog;
import com.jove.system.service.SysLoginLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 登录日志异步监听器
 * <p>
 * 通过 jove.login-log.enabled 控制(默认 true)。关闭后 LoginLogEvent 发布后无人消费,业务零开销。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "jove.login-log", name = "enabled", havingValue = "true", matchIfMissing = true)
public class LoginLogListener {

    private final SysLoginLogService sysLoginLogService;

    @Async("logTaskExecutor")
    @EventListener
    public void handleLoginLogEvent(LoginLogEvent event) {
        try {
            SysLoginLog loginLog = new SysLoginLog();
            loginLog.setUsername(event.getUsername());
            loginLog.setLoginIp(event.getLoginIp());
            loginLog.setLoginLocation(event.getLoginLocation());
            loginLog.setBrowser(event.getBrowser());
            loginLog.setOs(event.getOs());
            loginLog.setStatus(event.getStatus());
            loginLog.setMsg(event.getMsg());
            loginLog.setLoginTime(event.getLoginTime());
            sysLoginLogService.recordLoginLog(loginLog);
        } catch (Exception e) {
            log.error("登录日志异步入库失败", e);
        }
    }
}
