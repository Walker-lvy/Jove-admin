package com.jove.framework.security;

import com.jove.common.exception.ServiceException;
import com.jove.common.utils.SecurityUtils;

/**
 * Framework 层 Security 工具类
 *
 * @author jove
 */
public final class SecurityFrameworkUtils {

    private SecurityFrameworkUtils() {
    }

    /**
     * 获取当前登录用户
     */
    public static LoginUser getLoginUser() {
        Object principal = SecurityUtils.getPrincipal();
        if (principal instanceof LoginUser loginUser) {
            return loginUser;
        }
        throw new ServiceException("无法获取登录用户信息");
    }
}
