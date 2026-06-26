package com.jove.framework.datascope;

import com.jove.common.annotation.DataScope;
import com.jove.common.constants.RoleDataScope;
import com.jove.common.enums.DataScopeEnum;
import com.jove.framework.security.LoginUser;
import com.jove.framework.security.SecurityFrameworkUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据权限 AOP 切面
 * <p>
 * 拦截 {@link DataScope} 注解标记的方法，根据当前登录用户的角色数据权限配置，
 * 自动拼接 SQL WHERE 条件片段到 ThreadLocal，供 Mapper XML 引用。
 * </p>
 * <p>
 * 5 种数据权限范围：
 * <ul>
 *   <li>ALL（1）：全部数据，不追加条件</li>
 *   <li>CUSTOM（2）：自定义部门，dept_id IN (sys_role_dept)</li>
 *   <li>DEPT（3）：本部门，dept_id = loginUser.deptId</li>
 *   <li>DEPT_AND_CHILD（4）：本部门及下级，FIND_IN_SET(deptId, ancestors)</li>
 *   <li>SELF（5）：仅本人，user_id = loginUser.userId</li>
 * </ul>
 * 多角色时取并集（OR 连接），任一角色为 ALL 则跳过数据过滤。
 *
 * @author jove
 */
@Slf4j
@Aspect
@Component
public class DataScopeAspect {

    @Around("@annotation(dataScope)")
    public Object around(ProceedingJoinPoint pjp, DataScope dataScope) throws Throwable {
        try {
            String condition = buildCondition(dataScope);
            DataScopeContextHolder.set(condition);
            return pjp.proceed();
        } finally {
            DataScopeContextHolder.clear();
        }
    }

    /**
     * 构建数据权限 SQL 条件
     */
    private String buildCondition(DataScope dataScope) {
        String deptAlias = dataScope.deptAlias();
        String userAlias = dataScope.userAlias();

        if (deptAlias.isEmpty() && userAlias.isEmpty()) {
            return "";
        }

        LoginUser loginUser;
        try {
            loginUser = SecurityFrameworkUtils.getLoginUser();
        } catch (Exception e) {
            return "";
        }

        if (loginUser.isSuperAdmin()) {
            return "";
        }

        List<RoleDataScope> dataScopes = loginUser.getDataScopes();
        if (dataScopes == null || dataScopes.isEmpty()) {
            if (!userAlias.isEmpty()) {
                return " AND " + userAlias + ".user_id = " + loginUser.getUserId();
            }
            return "";
        }

        List<String> conditions = new ArrayList<>();
        boolean hasDeptCondition = false;

        for (RoleDataScope rds : dataScopes) {
            DataScopeEnum scopeEnum = DataScopeEnum.of(String.valueOf(rds.getDataScope()));
            if (scopeEnum == null) {
                continue;
            }

            switch (scopeEnum) {
                case ALL -> {
                    return "";
                }
                case CUSTOM -> {
                    if (!deptAlias.isEmpty() && rds.getDeptIds() != null && !rds.getDeptIds().isEmpty()) {
                        String ids = rds.getDeptIds().stream()
                                .map(String::valueOf)
                                .collect(Collectors.joining(","));
                        conditions.add(deptAlias + ".dept_id IN (" + ids + ")");
                        hasDeptCondition = true;
                    }
                }
                case DEPT -> {
                    if (!deptAlias.isEmpty()) {
                        conditions.add(deptAlias + ".dept_id = " + loginUser.getDeptId());
                        hasDeptCondition = true;
                    }
                }
                case DEPT_AND_CHILD -> {
                    if (!deptAlias.isEmpty()) {
                        conditions.add("(FIND_IN_SET(" + loginUser.getDeptId() + ", " + deptAlias + ".ancestors) > 0 OR " + deptAlias + ".dept_id = " + loginUser.getDeptId() + ")");
                        hasDeptCondition = true;
                    }
                }
                case SELF -> {
                    if (!userAlias.isEmpty()) {
                        conditions.add(userAlias + ".user_id = " + loginUser.getUserId());
                    }
                }
            }
        }

        if (conditions.isEmpty()) {
            if (!userAlias.isEmpty()) {
                return " AND " + userAlias + ".user_id = " + loginUser.getUserId();
            }
            return "";
        }

        return " AND (" + String.join(" OR ", conditions) + ")";
    }
}
