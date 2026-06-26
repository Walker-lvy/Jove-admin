package com.jove.common.constants;

/**
 * 安全相关常量
 *
 * @author jove
 */
public interface SecurityConstants {

    /**
     * 授权信息 Header 名称
     */
    String AUTHORIZATION_HEADER = "Authorization";

    /**
     * Token 前缀
     */
    String TOKEN_PREFIX = "Bearer ";

    /**
     * 用户ID字段（JWT Claims 中的自定义字段）
     */
    String DETAILS_USER_ID = "userId";

    /**
     * 用户名字段
     */
    String DETAILS_USERNAME = "username";

    /**
     * 部门ID字段
     */
    String DETAILS_DEPT_ID = "deptId";

    /**
     * Token 唯一标识（JWT Claims / Redis 会话 Key）
     */
    String TOKEN_KEY = "tokenKey";

    /**
     * 登录用户存储在 SecurityContext Attribute 中的 Key
     */
    String LOGIN_USER_KEY = "loginUser";

    /**
     * 请求来源 Header（内部服务间调用）
     */
    String FROM_SOURCE = "from-source";

    /**
     * 内部服务调用标识
     */
    String INNER = "inner";

    /**
     * 超级管理员角色标识
     */
    String SUPER_ADMIN = "admin";
}
