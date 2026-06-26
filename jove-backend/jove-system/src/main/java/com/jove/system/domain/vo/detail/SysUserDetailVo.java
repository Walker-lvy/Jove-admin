package com.jove.system.domain.vo.detail;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysUserDetailVo {

    /** 用户ID */
    private Long id;

    /** 部门ID */
    private Long deptId;

    /** 登录账号 */
    private String username;

    /** 密码（BCrypt加密） */
    private String password;

    /** 用户昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 性别（0-未知, 1-男, 2-女） */
    private Integer gender;

    /** 头像URL */
    private String avatar;

    /** 状态（0-正常, 1-停用） */
    private Integer status;

    /** 是否必须修改密码（0-否, 1-是，新用户默认1） */
    private Integer mustChangePwd;

    /** 密码最后更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pwdUpdateTime;

    /** 账号锁定截止时间（null=未锁定） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lockTime;

    /** 最后登录IP */
    private String loginIp;

    /** 最后登录时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginDate;

    /** 备注 */
    private String remark;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 逻辑删除（0-正常, 1-删除） */
    private Integer deleted;

}
