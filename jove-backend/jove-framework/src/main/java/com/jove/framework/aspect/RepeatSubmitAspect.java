package com.jove.framework.aspect;

import com.jove.common.annotation.RepeatSubmit;
import com.jove.common.constants.CacheConstants;
import com.jove.common.constants.HttpStatus;
import com.jove.common.exception.ServiceException;
import com.jove.common.utils.ServletUtils;
import com.jove.common.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * 防重复提交切面
 * <p>
 * 拦截标记了 @RepeatSubmit 注解的方法，基于 Redis 实现分布式防重复提交。
 * 在指定时间间隔内，同一用户对同一接口的重复请求将被拦截。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RepeatSubmitAspect {

    private final RedisTemplate<String, Object> redisTemplate;

    @Before("@annotation(repeatSubmit)")
    public void doBefore(JoinPoint joinPoint, RepeatSubmit repeatSubmit) {
        String key = buildKey(joinPoint);
        long intervalMillis = repeatSubmit.timeUnit().toMillis(repeatSubmit.interval());

        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", intervalMillis, TimeUnit.MILLISECONDS);

        if (Boolean.FALSE.equals(success)) {
            log.warn("重复提交拦截 - key={}, interval={}ms", key, intervalMillis);
            throw new ServiceException(HttpStatus.BAD_REQUEST, repeatSubmit.message());
        }
    }

    /**
     * 构建防重 Key：repeat_submit:{username}:{uri}:{methodName}
     */
    private String buildKey(JoinPoint joinPoint) {
        String username;
        try {
            username = SecurityUtils.getUsername();
        } catch (Exception e) {
            username = "anonymous";
        }

        String uri = ServletUtils.getRequest() != null ? ServletUtils.getRequest().getRequestURI() : "unknown";

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getDeclaringClass().getSimpleName() + "." + method.getName();

        return CacheConstants.REPEAT_SUBMIT_KEY + username + ":" + uri + ":" + methodName;
    }
}
