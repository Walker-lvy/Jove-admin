package com.jove.system.controller;

import com.jove.common.core.R;
import com.jove.system.domain.dto.ChangePasswordBody;
import com.jove.system.domain.dto.LoginBody;
import com.jove.system.domain.vo.CaptchaVo;
import com.jove.system.domain.vo.LoginVo;
import com.jove.system.domain.vo.UserInfoVo;
import com.jove.system.service.AuthService;
import com.jove.system.service.CaptchaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 认证接口
 *
 * @author jove
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;

    /**
     * 获取验证码
     */
    @GetMapping("/captcha")
    public R<CaptchaVo> captcha() {
        return R.ok(captchaService.createCaptcha());
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R<LoginVo> login(@Valid @RequestBody LoginBody loginBody) {
        return R.ok(authService.login(loginBody));
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/getInfo")
    public R<UserInfoVo> getInfo() {
        return R.ok(authService.getInfo());
    }

    /**
     * 修改密码
     */
    @PostMapping("/changePassword")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordBody body) {
        authService.changePassword(body);
        return R.ok();
    }
}
