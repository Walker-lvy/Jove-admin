package com.jove.common.annotation;

import com.jove.common.enums.SensitiveStrategy;

import java.lang.annotation.*;

/**
 * 数据脱敏注解
 * <p>
 * 标记在 VO/DTO 字段上，序列化时自动对敏感数据进行脱敏处理。
 * 支持手机号、身份证、邮箱、银行卡、地址等常见脱敏策略。
 * </p>
 *
 * @author jove
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sensitive {

    /**
     * 脱敏策略
     */
    SensitiveStrategy strategy();
}
