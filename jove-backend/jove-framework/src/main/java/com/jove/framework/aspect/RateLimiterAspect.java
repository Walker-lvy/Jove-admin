package com.jove.framework.aspect;

import cn.hutool.core.util.StrUtil;
import com.jove.common.annotation.RateLimiter;
import com.jove.common.constants.CacheConstants;
import com.jove.common.constants.HttpStatus;
import com.jove.common.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 限流切面
 * <p>
 * 拦截标记了 @RateLimiter 注解的方法，基于 Redisson 实现分布式限流。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimiterAspect {

    private final RedissonClient redissonClient;

    @Before("@annotation(rateLimiter)")
    public void doBefore(JoinPoint joinPoint, RateLimiter rateLimiter) {
        String key = buildKey(joinPoint, rateLimiter);

        RRateLimiter rateLimiterObj = redissonClient.getRateLimiter(key);
        Duration interval = toDuration(rateLimiter.timeout(), rateLimiter.timeUnit());

        rateLimiterObj.trySetRate(RateType.OVERALL, rateLimiter.maxCount(), interval);

        if (!rateLimiterObj.tryAcquire(1)) {
            log.warn("接口限流触发 - key={}, maxCount={}, timeout={}{}",
                    key, rateLimiter.maxCount(), rateLimiter.timeout(), rateLimiter.timeUnit());
            throw new ServiceException(HttpStatus.TOO_MANY_REQUESTS, rateLimiter.message());
        }
    }

    /**
     * 构建限流 Key
     */
    private String buildKey(JoinPoint joinPoint, RateLimiter rateLimiter) {
        if (StrUtil.isNotBlank(rateLimiter.key())) {
            return CacheConstants.RATE_LIMIT_KEY + rateLimiter.key();
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return CacheConstants.RATE_LIMIT_KEY + method.getDeclaringClass().getName() + "." + method.getName();
    }

    /**
     * TimeUnit 转 Duration
     */
    private Duration toDuration(long timeout, TimeUnit timeUnit) {
        return Duration.of(timeout, timeUnit.toChronoUnit());
    }
}
