package com.jove.system.domain.dto.form;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysUserForm {

    /** 头像URL */
    @jakarta.validation.constraints.NotBlank(message = "头像URL不能为空")
    private String avatar;

    /** 创建者 */
    @jakarta.validation.constraints.NotBlank(message = "创建者不能为空")
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 逻辑删除（0-正常, 1-删除） */
    private Integer deleted;

    /** 部门ID */
    private Long deptId;

    /** 邮箱 */
    @jakarta.validation.constraints.NotBlank(message = "邮箱不能为空")
    private String email;

    /** 性别（0-未知, 1-男, 2-女） */
    private Integer gender;

    /** 账号锁定截止时间（null=未锁定） */
    private LocalDateTime lockTime;

    /** 最后登录时间 */
    private LocalDateTime loginDate;

    /** 最后登录IP */
    @jakarta.validation.constraints.NotBlank(message = "最后登录IP不能为空")
    private String loginIp;

    /** 是否必须修改密码（0-否, 1-是，新用户默认1） */
    private Integer mustChangePwd;

    /** 用户昵称 */
    private String nickname;

    /** 密码（BCrypt加密） */
    private String password;

    /** 手机号 */
    @jakarta.validation.constraints.NotBlank(message = "手机号不能为空")
    private String phone;

    /** 密码最后更新时间 */
    private LocalDateTime pwdUpdateTime;

    /** 备注 */
    @jakarta.validation.constraints.NotBlank(message = "备注不能为空")
    private String remark;

    /** 状态（0-正常, 1-停用） */
    private Integer status;

    /** 更新者 */
    @jakarta.validation.constraints.NotBlank(message = "更新者不能为空")
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 登录账号 */
    private String username;

}
