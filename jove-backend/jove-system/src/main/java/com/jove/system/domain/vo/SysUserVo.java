package com.jove.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户列表 VO
 *
 * @author jove
 */
@Data
public class SysUserVo {

    private Long id;
    private Long deptId;
    private String deptName;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Integer gender;
    private String avatar;
    private Integer status;
    private LocalDateTime createTime;
}
