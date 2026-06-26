package com.jove.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.jove.common.core.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户实体
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BasePO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long deptId;

    private String username;

    private String password;

    private String nickname;

    private String email;

    private String phone;

    private Integer gender;

    private String avatar;

    /** 状态（0-正常, 1-停用） */
    private Integer status;

    /** 是否必须修改密码（0-否, 1-是） */
    private Integer mustChangePwd;

    /** 密码最后更新时间 */
    private LocalDateTime pwdUpdateTime;

    /** 账号锁定截止时间 */
    private LocalDateTime lockTime;

    private String loginIp;

    private LocalDateTime loginDate;

    private String remark;
}
