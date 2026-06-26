package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jove.common.constants.CacheConstants;
import com.jove.common.constants.HttpStatus;
import com.jove.common.exception.ServiceException;
import com.jove.framework.security.LoginSecurityProperties;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;

/**
 * 登录风控服务
 * <p>
 * 密码错误计数（Redis）+ 账号锁定截止时间（数据库）。
 * </p>
 *
 * @author jove
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginRiskService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final LoginSecurityProperties loginSecurityProperties;
    private final SysUserMapper sysUserMapper;

    /**
     * 登录前检查账号是否处于锁定状态
     */
    public void checkAccountNotLocked(String username) {
        if (StrUtil.isBlank(username)) {
            return;
        }
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            return;
        }
        if (isLocked(user)) {
            throw new ServiceException(HttpStatus.ACCOUNT_LOCKED,
                    "账号已锁定，请于 " + user.getLockTime() + " 后再试");
        }
    }

    /**
     * 记录一次登录失败，达到阈值后锁定账号
     */
    public void recordLoginFailure(String username) {
        if (StrUtil.isBlank(username)) {
            return;
        }
        String key = CacheConstants.PWD_ERR_CNT_KEY + username;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, loginSecurityProperties.getErrorCountExpire(), TimeUnit.MILLISECONDS);
        }
        int maxRetry = loginSecurityProperties.getMaxRetryCount();
        if (count != null && count >= maxRetry) {
            LocalDateTime lockUntil = LocalDateTime.now()
                    .plus(loginSecurityProperties.getLockDuration(), ChronoUnit.MILLIS);
            sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                    .eq(SysUser::getUsername, username)
                    .set(SysUser::getLockTime, lockUntil));
            redisTemplate.delete(key);
            log.warn("账号因密码错误次数过多已锁定 - username={}, lockUntil={}", username, lockUntil);
        }
    }

    /**
     * 登录成功后清除失败计数与锁定状态
     */
    public void clearLoginFailure(String username) {
        if (StrUtil.isBlank(username)) {
            return;
        }
        redisTemplate.delete(CacheConstants.PWD_ERR_CNT_KEY + username);
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .set(SysUser::getLockTime, null));
    }

    /**
     * 剩余可尝试次数（用于提示）
     */
    public int getRemainingRetryCount(String username) {
        String key = CacheConstants.PWD_ERR_CNT_KEY + username;
        Object value = redisTemplate.opsForValue().get(key);
        int current = value == null ? 0 : Integer.parseInt(value.toString());
        return Math.max(0, loginSecurityProperties.getMaxRetryCount() - current);
    }

    public boolean isLocked(SysUser user) {
        return user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now());
    }
}
