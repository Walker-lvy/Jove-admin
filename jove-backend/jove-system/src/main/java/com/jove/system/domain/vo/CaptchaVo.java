package com.jove.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证码响应
 * <p>
 * enabled=false 时,uuid/img 为 null,前端不渲染验证码输入框。
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaVo {

    /** 是否启用验证码(与后端 jove.captcha.enabled 一致) */
    private Boolean enabled;

    /** 验证码唯一标识 */
    private String uuid;

    /** 验证码图片 Base64 */
    private String img;
}
