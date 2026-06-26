package com.jove.common.constants;

/**
 * 缓存 Key 常量
 *
 * @author jove
 */
public interface CacheConstants {

    /**
     * 登录用户 Redis Key 前缀
     */
    String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 Redis Key 前缀
     */
    String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 Redis Key
     */
    String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 Redis Key
     */
    String SYS_DICT_KEY = "sys_dict:";

    /**
     * 防重提交 Redis Key 前缀
     */
    String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 限流 Redis Key 前缀
     */
    String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 登录账户密码错误次数 Redis Key 前缀
     */
    String PWD_ERR_CNT_KEY = "pwd_err_cnt:";

    /**
     * 登录IP黑名单 Redis Key 前缀
     */
    String SYS_LOGIN_BLACKLIST = "sys_login_blacklist";

    /**
     * 在线用户 Redis Key 前缀
     */
    String ONLINE_TOKEN_KEY = "online_tokens:";

    /**
     * 用户权限缓存 Key 前缀
     */
    String USER_PERMS_KEY = "user_perms:";

    /**
     * 用户角色缓存 Key 前缀
     */
    String USER_ROLES_KEY = "user_roles:";

    /**
     * 默认过期时间（30分钟）
     */
    long DEFAULT_EXPIRATION = 30 * 60 * 1000L;

    /**
     * 验证码过期时间（2分钟）
     */
    long CAPTCHA_EXPIRATION = 2 * 60 * 1000L;
}
