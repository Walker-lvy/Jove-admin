package com.jove.framework.security;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.jove.common.constants.CacheConstants;
import com.jove.common.utils.IpUtils;
import com.jove.common.utils.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Token 会话服务
 * <p>
 * JWT 仅携带会话标识，完整 {@link LoginUser} 存储在 Redis 中，支持登出失效与权限刷新。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenService {

    private final JwtUtils jwtUtils;
    private final JwtProperties jwtProperties;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 创建 Token 并缓存登录用户
     */
    public String createToken(LoginUser loginUser) {
        String tokenKey = IdUtil.fastUUID();
        loginUser.setTokenKey(tokenKey);

        long now = System.currentTimeMillis();
        loginUser.setLoginTime(now);
        loginUser.setExpireTime(now + jwtProperties.getExpiration());

        HttpServletRequest request = ServletUtils.getRequest();
        if (request != null) {
            String ip = IpUtils.getClientIp(request);
            loginUser.setIp(ip);
            loginUser.setLocation(IpUtils.getIpLocation(ip));
        }

        cacheLoginUser(loginUser);
        return jwtUtils.generateToken(loginUser);
    }

    /**
     * 从请求中解析并获取登录用户
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
        String token = resolveToken(request);
        return getLoginUser(token);
    }

    /**
     * 根据 JWT 字符串获取登录用户
     */
    public LoginUser getLoginUser(String token) {
        if (StrUtil.isBlank(token) || !jwtUtils.validateToken(token)) {
            return null;
        }
        try {
            String tokenKey = jwtUtils.getTokenKeyFromToken(token);
            if (StrUtil.isBlank(tokenKey)) {
                return null;
            }
            String cacheKey = getCacheKey(tokenKey);
            LoginUser loginUser = (LoginUser) redisTemplate.opsForValue().get(cacheKey);
            if (loginUser != null) {
                if (loginUser.getAuthorities() == null) {
                    loginUser.initAuthorities();
                }
                verifyAndRefreshToken(loginUser);
            }
            return loginUser;
        } catch (Exception e) {
            log.warn("获取登录用户失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 刷新 Redis 中的登录用户（改密等场景）
     */
    public void refreshLoginUser(LoginUser loginUser) {
        if (loginUser == null || StrUtil.isBlank(loginUser.getTokenKey())) {
            return;
        }
        cacheLoginUser(loginUser);
    }

    /**
     * 删除 Token 会话
     */
    public void deleteToken(String token) {
        if (StrUtil.isBlank(token)) {
            return;
        }
        try {
            String tokenKey = jwtUtils.getTokenKeyFromToken(token);
            if (StrUtil.isNotBlank(tokenKey)) {
                redisTemplate.delete(getCacheKey(tokenKey));
            }
        } catch (Exception e) {
            log.warn("删除 Token 会话失败: {}", e.getMessage());
        }
    }

    /**
     * 从请求头提取 JWT（不含 Bearer 前缀）
     */
    public String resolveToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String bearerToken = request.getHeader(jwtProperties.getHeader());
        String prefix = jwtProperties.getPrefix();
        if (StrUtil.isNotBlank(bearerToken) && bearerToken.startsWith(prefix)) {
            return bearerToken.substring(prefix.length()).trim();
        }
        return null;
    }

    private void cacheLoginUser(LoginUser loginUser) {
        String cacheKey = getCacheKey(loginUser.getTokenKey());
        redisTemplate.opsForValue().set(cacheKey, loginUser, jwtProperties.getExpiration(), TimeUnit.MILLISECONDS);
    }

    private void verifyAndRefreshToken(LoginUser loginUser) {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= 20 * 60 * 1000L) {
            loginUser.setExpireTime(currentTime + jwtProperties.getExpiration());
            cacheLoginUser(loginUser);
        }
    }

    private String getCacheKey(String tokenKey) {
        return CacheConstants.LOGIN_TOKEN_KEY + tokenKey;
    }
}
