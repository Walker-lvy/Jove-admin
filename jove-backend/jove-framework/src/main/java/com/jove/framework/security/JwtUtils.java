package com.jove.framework.security;

import com.jove.common.constants.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * <p>
 * 基于 jjwt 0.12.x 实现 Token 的生成、解析和验证。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtils {

    private final JwtProperties jwtProperties;

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 根据登录用户生成 JWT Token
     */
    public String generateToken(LoginUser loginUser) {
        Map<String, Object> claims = new HashMap<>(8);
        claims.put(SecurityConstants.DETAILS_USER_ID, loginUser.getUserId());
        claims.put(SecurityConstants.DETAILS_USERNAME, loginUser.getUsername());
        claims.put(SecurityConstants.DETAILS_DEPT_ID, loginUser.getDeptId());
        claims.put(SecurityConstants.TOKEN_KEY, loginUser.getTokenKey());

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtProperties.getExpiration());

        return Jwts.builder()
                .claims(claims)
                .subject(loginUser.getUsername())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 解析 JWT Token
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsernameFromToken(String token) {
        return parseToken(token).getSubject();
    }

    /**
     * 从 Token 中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        return getLongClaim(parseToken(token), SecurityConstants.DETAILS_USER_ID);
    }

    /**
     * 从 Token 中获取部门ID
     */
    public Long getDeptIdFromToken(String token) {
        return getLongClaim(parseToken(token), SecurityConstants.DETAILS_DEPT_ID);
    }

    /**
     * 从 Token 中获取会话标识
     */
    public String getTokenKeyFromToken(String token) {
        return parseToken(token).get(SecurityConstants.TOKEN_KEY, String.class);
    }

    /**
     * 验证 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            log.warn("JWT Token 验证失败: {}", e.getMessage());
            return false;
        }
    }

    private Long getLongClaim(Claims claims, String key) {
        Object value = claims.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(value.toString());
    }
}
