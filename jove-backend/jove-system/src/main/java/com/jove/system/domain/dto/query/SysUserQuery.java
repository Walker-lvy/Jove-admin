package com.jove.system.domain.dto.query;

import com.jove.common.core.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class SysUserQuery extends PageQuery {

    /** 头像URL */
    private String avatar;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 逻辑删除（0-正常, 1-删除） */
    private Integer deleted;

    /** 部门ID */
    private Long deptId;

    /** 邮箱 */
    private String email;

    /** 性别（0-未知, 1-男, 2-女） */
    private Integer gender;

    /** 账号锁定截止时间（null=未锁定） */
    private LocalDateTime lockTime;

    /** 最后登录时间 */
    private LocalDateTime loginDate;

    /** 最后登录IP */
    private String loginIp;

    /** 是否必须修改密码（0-否, 1-是，新用户默认1） */
    private Integer mustChangePwd;

    /** 用户昵称 */
    private String nickname;

    /** 密码（BCrypt加密） */
    private String password;

    /** 手机号 */
    private String phone;

    /** 密码最后更新时间 */
    private LocalDateTime pwdUpdateTime;

    /** 备注 */
    private String remark;

    /** 状态（0-正常, 1-停用） */
    private Integer status;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 登录账号 */
    private String username;

}
