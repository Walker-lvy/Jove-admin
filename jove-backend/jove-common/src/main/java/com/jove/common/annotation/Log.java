package com.jove.common.annotation;

import com.jove.common.enums.BusinessTypeEnum;
import com.jove.common.enums.OperatorTypeEnum;

import java.lang.annotation.*;

/**
 * 操作日志记录注解
 * <p>
 * 标记在 Controller 方法上，由 AOP 切面自动记录操作日志到 sys_oper_log。
 * </p>
 *
 * @author jove
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 操作模块
     */
    String title() default "";

    /**
     * 业务操作类型
     */
    BusinessTypeEnum businessType() default BusinessTypeEnum.OTHER;

    /**
     * 操作者类型
     */
    OperatorTypeEnum operatorType() default OperatorTypeEnum.MANAGE;

    /**
     * 是否保存请求参数
     */
    boolean isSaveRequestData() default true;

    /**
     * 是否保存响应数据
     */
    boolean isSaveResponseData() default true;
}
