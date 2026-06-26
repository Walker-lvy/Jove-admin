package com.jove.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性
 * <p>
 * 从 application.yml 中读取 jove.jwt.* 配置。
 * </p>
 *
 * @author jove
 */
@Data
@Component
@ConfigurationProperties(prefix = "jove.jwt")
public class JwtProperties {

    /** JWT 签名密钥 */
    private String secret;

    /** Token 有效期（毫秒） */
    private long expiration;

    /** Token 请求头名称 */
    private String header;

    /** Token 前缀 */
    private String prefix;
}
