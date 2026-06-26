package com.jove.system.service;

import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.jove.common.constants.CacheConstants;
import com.jove.common.exception.ServiceException;
import com.jove.system.domain.vo.CaptchaVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 验证码服务
 *
 * @author jove
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 验证码开关(jove.captcha.enabled,默认 true)
     * 关闭后:
     *   - getCaptcha 接口返回空 uuid + 空图片
     *   - validateCaptcha 直接通过,不校验
     */
    @Value("${jove.captcha.enabled:true}")
    private boolean captchaEnabled;

    /**
     * 生成验证码
     */
    public CaptchaVo createCaptcha() {
        if (!captchaEnabled) {
            log.debug("验证码功能已关闭,跳过生成");
            return new CaptchaVo(false, null, null);
        }
        LineCaptcha captcha = new LineCaptcha(120, 40, 4, 20);
        String code = captcha.getCode();
        String uuid = IdUtil.fastUUID();

        String cacheKey = CacheConstants.CAPTCHA_CODE_KEY + uuid;
        redisTemplate.opsForValue().set(cacheKey, code, CacheConstants.CAPTCHA_EXPIRATION, TimeUnit.MILLISECONDS);

        return new CaptchaVo(true, uuid, captcha.getImageBase64Data());
    }

    /**
     * 校验验证码(校验后删除)
     */
    public void validateCaptcha(String uuid, String code) {
        if (!captchaEnabled) {
            log.debug("验证码功能已关闭,跳过校验");
            return;
        }
        if (StrUtil.isBlank(uuid) || StrUtil.isBlank(code)) {
            throw new ServiceException("验证码不能为空");
        }
        String cacheKey = CacheConstants.CAPTCHA_CODE_KEY + uuid;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        redisTemplate.delete(cacheKey);

        if (cached == null) {
            throw new ServiceException("验证码已过期");
        }
        if (!code.equalsIgnoreCase(cached.toString())) {
            throw new ServiceException("验证码错误");
        }
    }
}
