package com.jove.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 防重复提交注解
 * <p>
 * 标记在 Controller 方法上，基于 Redis 实现分布式防重复提交。
 * 在指定时间间隔内，同一用户对同一接口的重复请求将被拦截。
 * </p>
 *
 * @author jove
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatSubmit {

    /**
     * 间隔时间（默认 5 秒）
     */
    long interval() default 5;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 提示消息
     */
    String message() default "不允许重复提交，请稍后再试";
}
