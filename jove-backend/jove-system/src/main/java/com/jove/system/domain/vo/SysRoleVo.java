package com.jove.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色 VO
 *
 * @author jove
 */
@Data
public class SysRoleVo {

    private Long id;
    private String roleName;
    private String roleKey;
    private Integer sort;
    private Integer dataScope;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
