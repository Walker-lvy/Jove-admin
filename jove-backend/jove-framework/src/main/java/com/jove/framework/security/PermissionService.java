package com.jove.framework.security;

import org.springframework.stereotype.Component;

/**
 * 权限校验服务（供 {@code @PreAuthorize("@ss.hasPermission('xxx')")} 使用）
 *
 * @author jove
 */
@Component("ss")
public class PermissionService {

    public boolean hasPermission(String permission) {
        try {
            return SecurityFrameworkUtils.getLoginUser().hasPermission(permission);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasRole(String role) {
        try {
            return SecurityFrameworkUtils.getLoginUser().hasRole(role);
        } catch (Exception e) {
            return false;
        }
    }
}
