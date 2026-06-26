package com.jove.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 登录风控配置
 *
 * @author jove
 */
@Data
@Component
@ConfigurationProperties(prefix = "jove.security.login")
public class LoginSecurityProperties {

    /** 最大密码错误次数，超过后锁定账号 */
    private int maxRetryCount = 5;

    /** 账号锁定时长（毫秒） */
    private long lockDuration = 30 * 60 * 1000L;

    /** 密码错误计数窗口（毫秒），超时后计数清零 */
    private long errorCountExpire = 10 * 60 * 1000L;
}
