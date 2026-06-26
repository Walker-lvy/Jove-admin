package com.jove.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 限流注解
 * <p>
 * 标记在 Controller 方法上，基于 Redisson 实现分布式限流。
 * 支持固定窗口、滑动窗口、令牌桶等限流算法。
 * </p>
 *
 * @author jove
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiter {

    /**
     * 限流 Key 前缀（默认使用方法全路径名）
     */
    String key() default "";

    /**
     * 限流时间窗口内最大访问次数
     */
    int maxCount() default 10;

    /**
     * 限流时间窗口
     */
    long timeout() default 60;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 限流提示消息
     */
    String message() default "访问过于频繁，请稍后再试";
}
