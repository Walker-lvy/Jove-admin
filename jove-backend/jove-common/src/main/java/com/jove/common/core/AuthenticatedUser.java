package com.jove.common.core;

/**
 * 已认证用户标识接口
 * <p>
 * 供 {@link com.jove.common.utils.SecurityUtils} 在不依赖 framework 模块的情况下获取用户 ID。
 * </p>
 *
 * @author jove
 */
public interface AuthenticatedUser {

    /**
     * 获取用户 ID
     */
    Long getUserId();
}
