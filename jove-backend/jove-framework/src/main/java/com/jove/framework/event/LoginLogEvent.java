package com.jove.framework.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

/**
 * 登录日志事件
 *
 * @author jove
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LoginLogEvent extends ApplicationEvent {

    /** 登录账号 */
    private String username;

    /** 登录IP */
    private String loginIp;

    /** IP归属地 */
    private String loginLocation;

    /** 浏览器类型 */
    private String browser;

    /** 操作系统 */
    private String os;

    /** 状态（0-成功, 1-失败） */
    private Integer status;

    /** 提示消息 */
    private String msg;

    /** 登录时间 */
    private LocalDateTime loginTime;

    public LoginLogEvent(Object source) {
        super(source);
    }
}
