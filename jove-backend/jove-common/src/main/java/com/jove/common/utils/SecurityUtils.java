package com.jove.common.utils;

import com.jove.common.constants.SecurityConstants;
import com.jove.common.core.AuthenticatedUser;
import com.jove.common.exception.ServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Security 工具类
 * <p>
 * 提供获取当前登录用户信息、判断权限等便捷方法。
 * 注意：本类依赖 Spring Security，仅在 Security 上下文可用时使用。
 * </p>
 *
 * @author jove
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前认证信息
     *
     * @return Authentication 对象
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 获取当前登录用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {
        Object principal = getPrincipal();
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.getUserId();
        }
        throw new ServiceException("无法获取用户ID");
    }

    /**
     * 获取当前认证主体
     */
    public static Object getPrincipal() {
        Authentication authentication = getAuthentication();
        if (authentication == null) {
            throw new ServiceException("未登录或 Token 已过期");
        }
        return authentication.getPrincipal();
    }

    /**
     * 获取当前登录用户名
     *
     * @return 用户名
     */
    public static String getUsername() {
        Object principal = getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        return principal.toString();
    }

    /**
     * 判断是否为超级管理员
     *
     * @param username 用户名
     * @return true=超级管理员
     */
    public static boolean isSuperAdmin(String username) {
        return SecurityConstants.SUPER_ADMIN.equals(username);
    }

    /**
     * 判断当前用户是否为超级管理员
     *
     * @return true=超级管理员
     */
    public static boolean isSuperAdmin() {
        try {
            return isSuperAdmin(getUsername());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 判断是否已登录
     *
     * @return true=已登录
     */
    public static boolean isAuthenticated() {
        Authentication authentication = getAuthentication();
        return authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal().toString());
    }
}
