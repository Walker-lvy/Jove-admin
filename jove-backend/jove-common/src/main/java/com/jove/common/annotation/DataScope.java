package com.jove.common.annotation;

import java.lang.annotation.*;

/**
 * 数据权限注解
 * <p>
 * 标记在 Service / Mapper 方法上，由 AOP 切面自动拼接数据权限 SQL 条件。
 * 支持按部门和按用户两种维度进行数据过滤。
 * </p>
 *
 * @author jove
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /**
     * 部门表的别名（SQL 中对应的表别名）
     * <p>例如：@DataScope(deptAlias = "d") → d.dept_id IN (...)</p>
     */
    String deptAlias() default "";

    /**
     * 用户表的别名（SQL 中对应的表别名）
     * <p>例如：@DataScope(userAlias = "u") → u.user_id = #{userId}</p>
     */
    String userAlias() default "";

    /**
     * 权限字符（用于多个角色拥有不同数据权限时，指定要匹配的权限标识）
     */
    String permission() default "";
}
