package com.jove.system.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jove.common.constants.HttpStatus;
import com.jove.common.constants.UserConstants;
import com.jove.common.exception.ServiceException;
import com.jove.common.utils.IpUtils;
import com.jove.common.utils.ServletUtils;
import com.jove.framework.event.LoginLogEvent;
import com.jove.framework.security.LoginUser;
import com.jove.framework.security.SecurityFrameworkUtils;
import com.jove.framework.security.TokenService;
import com.jove.system.domain.dto.ChangePasswordBody;
import com.jove.system.domain.dto.LoginBody;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.domain.vo.LoginVo;
import com.jove.system.domain.vo.UserInfoVo;
import com.jove.system.mapper.SysUserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final CaptchaService captchaService;
    private final LoginRiskService loginRiskService;
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 登录日志开关(jove.login-log.enabled,默认 true)。
     * 关闭后 {@link #publishLoginLog} 直接 return,事件不构造不入队。
     */
    @Value("${jove.login-log.enabled:true}")
    private boolean loginLogEnabled;

    /**
     * 用户登录
     */
    public LoginVo login(LoginBody loginBody) {
        captchaService.validateCaptcha(loginBody.getUuid(), loginBody.getCode());
        loginRiskService.checkAccountNotLocked(loginBody.getUsername());

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginBody.getUsername(), loginBody.getPassword())
            );
        } catch (LockedException e) {
            publishLoginLog(loginBody.getUsername(), 1, "账号已锁定：" + e.getMessage());
            throw new ServiceException(HttpStatus.ACCOUNT_LOCKED, e.getMessage());
        } catch (DisabledException e) {
            publishLoginLog(loginBody.getUsername(), 1, "账号已停用：" + e.getMessage());
            throw new ServiceException(e.getMessage());
        } catch (BadCredentialsException e) {
            loginRiskService.recordLoginFailure(loginBody.getUsername());
            int remaining = loginRiskService.getRemainingRetryCount(loginBody.getUsername());
            String msg;
            if (remaining <= 0) {
                msg = "密码错误次数过多，账号已锁定";
                publishLoginLog(loginBody.getUsername(), 1, msg);
                throw new ServiceException(HttpStatus.ACCOUNT_LOCKED, msg);
            }
            msg = "用户名或密码错误，还可尝试 " + remaining + " 次";
            publishLoginLog(loginBody.getUsername(), 1, msg);
            throw new ServiceException(msg);
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        loginRiskService.clearLoginFailure(loginUser.getUsername());
        recordLoginInfo(loginUser.getUserId());

        String token = tokenService.createToken(loginUser);
        publishLoginLog(loginBody.getUsername(), 0, "登录成功");
        return new LoginVo(token, loginUser.isMustChangePwd());
    }

    /**
     * 获取当前登录用户信息
     */
    public UserInfoVo getInfo() {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();

        UserInfoVo vo = new UserInfoVo();
        UserInfoVo.UserVo userVo = new UserInfoVo.UserVo();
        userVo.setUserId(loginUser.getUserId());
        userVo.setUsername(loginUser.getUsername());
        userVo.setNickname(loginUser.getNickname());
        userVo.setAvatar(null);
        userVo.setDeptId(loginUser.getDeptId());
        userVo.setNeedChangePassword(loginUser.isMustChangePwd());
        vo.setUser(userVo);
        vo.setRoles(loginUser.getRoles());
        vo.setPermissions(loginUser.getPermissions());
        return vo;
    }

    /**
     * 修改密码（首次登录强制改密亦走此接口）
     */
    public void changePassword(ChangePasswordBody body) {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        SysUser user = sysUserMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        if (!passwordEncoder.matches(body.getOldPassword(), user.getPassword())) {
            throw new ServiceException("旧密码错误");
        }
        if (passwordEncoder.matches(body.getNewPassword(), user.getPassword())) {
            throw new ServiceException("新密码不能与旧密码相同");
        }

        String encodedPassword = passwordEncoder.encode(body.getNewPassword());
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, user.getId())
                .set(SysUser::getPassword, encodedPassword)
                .set(SysUser::getMustChangePwd, UserConstants.MUST_CHANGE_PWD_NO)
                .set(SysUser::getPwdUpdateTime, LocalDateTime.now()));

        loginUser.setMustChangePwd(false);
        tokenService.refreshLoginUser(loginUser);
    }

    private void recordLoginInfo(Long userId) {
        HttpServletRequest request = ServletUtils.getRequest();
        String ip = request != null ? IpUtils.getClientIp(request) : "unknown";

        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getLoginIp, ip)
                .set(SysUser::getLoginDate, LocalDateTime.now()));
    }

    /**
     * 发布登录日志事件
     */
    private void publishLoginLog(String username, int status, String msg) {
        if (!loginLogEnabled) {
            return;
        }
        try {
            HttpServletRequest request = ServletUtils.getRequest();
            LoginLogEvent event = new LoginLogEvent(this);
            event.setUsername(username);
            event.setStatus(status);
            event.setMsg(msg);
            event.setLoginTime(LocalDateTime.now());
            if (request != null) {
                String ip = IpUtils.getClientIp(request);
                event.setLoginIp(ip);
                event.setLoginLocation(IpUtils.getIpLocation(ip));
                String userAgent = request.getHeader("User-Agent");
                if (userAgent != null) {
                    userAgent = getBrowserName(userAgent);
                }
                event.setBrowser(userAgent);
            }
            eventPublisher.publishEvent(event);
        } catch (Exception ignored) {
        }
    }



    /**
     * 从 User-Agent 提取浏览器名称
     */
    public static String getBrowserName(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return "Unknown";
        }
        String ua = userAgent;

        if (ua.contains("Edg")) {
            return "Microsoft Edge";
        }
        if (ua.contains("OPR")) {
            return "Opera";
        }
        if (ua.contains("Chrome")) {
            return "Google Chrome";
        }
        if (ua.contains("Firefox")) {
            return "Firefox";
        }
        if (ua.contains("Safari")) {
            return "Safari";
        }
        if (ua.contains("MSIE") || ua.contains("Trident")) {
            return "Internet Explorer";
        }
        return "Unknown";
    }
}
