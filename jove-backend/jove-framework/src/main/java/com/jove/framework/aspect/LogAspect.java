package com.jove.framework.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jove.common.annotation.Log;
import com.jove.common.utils.IpUtils;
import com.jove.common.utils.ServletUtils;
import com.jove.common.utils.SecurityUtils;
import com.jove.framework.event.OperLogEvent;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * 操作日志切面
 * <p>
 * 拦截标记了 @Log 注解的 Controller 方法，通过 Spring Event 异步持久化到 sys_oper_log。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "jove.operation-log", name = "enabled", havingValue = "true")
public class LogAspect {

    private static final ThreadLocal<Long> TIME_THREADLOCAL = new ThreadLocal<>();

    private static final int MAX_PARAM_LENGTH = 2000;

    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @Before("@annotation(controllerLog)")
    public void doBefore(JoinPoint joinPoint, Log controllerLog) {
        TIME_THREADLOCAL.set(System.currentTimeMillis());
    }

    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Log controllerLog, Object result) {
        handleLog(joinPoint, controllerLog, null, result);
    }

    @AfterThrowing(pointcut = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Log controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e, null);
    }

    private void handleLog(JoinPoint joinPoint, Log controllerLog, Exception e, Object result) {
        try {
            long costTime = System.currentTimeMillis() - TIME_THREADLOCAL.get();
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();

            HttpServletRequest request = ServletUtils.getRequest();

            OperLogEvent event = new OperLogEvent(this);
            event.setTitle(controllerLog.title());
            event.setBusinessType(controllerLog.businessType().getCode());
            event.setMethod(className + "." + methodName);
            event.setRequestMethod(request != null ? request.getMethod() : "unknown");
            event.setOperatorType(controllerLog.operatorType().getCode());
            event.setOperTime(LocalDateTime.now());
            event.setCostTime(costTime);

            String operName = "anonymous";
            try {
                operName = SecurityUtils.getUsername();
            } catch (Exception ignored) {
            }
            event.setOperName(operName);
            event.setDeptName("");

            if (request != null) {
                event.setOperUrl(request.getRequestURI());
                String ip = IpUtils.getClientIp(request);
                event.setOperIp(ip);
                event.setOperLocation(IpUtils.getIpLocation(ip));
            }

            if (controllerLog.isSaveRequestData()) {
                String params = getRequestParams(joinPoint, request);
                event.setOperParam(truncate(params));
            }

            if (controllerLog.isSaveResponseData() && result != null) {
                try {
                    event.setJsonResult(truncate(objectMapper.writeValueAsString(result)));
                } catch (Exception ignored) {
                }
            }

            event.setStatus(e == null ? 0 : 1);
            if (e != null) {
                event.setErrorMsg(e.getMessage());
            }

            eventPublisher.publishEvent(event);

        } catch (Exception ex) {
            log.error("操作日志事件发布失败", ex);
        } finally {
            TIME_THREADLOCAL.remove();
        }
    }

    private String getRequestParams(JoinPoint joinPoint, HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        if (request != null && request.getQueryString() != null) {
            sb.append(request.getQueryString());
        }
        try {
            Object[] args = joinPoint.getArgs();
            if (args != null) {
                for (Object arg : args) {
                    if (arg == null) continue;
                    if (arg instanceof MultipartFile) continue;
                    if (arg instanceof HttpServletRequest) continue;
                    if (arg instanceof jakarta.servlet.http.HttpServletResponse) continue;
                    String json = objectMapper.writeValueAsString(arg);
                    if (!sb.isEmpty()) sb.append(" | ");
                    sb.append(json);
                }
            }
        } catch (Exception ignored) {
        }
        return sb.toString();
    }

    private String truncate(String str) {
        if (str == null) return null;
        return str.length() > MAX_PARAM_LENGTH ? str.substring(0, MAX_PARAM_LENGTH) + "..." : str;
    }
}
