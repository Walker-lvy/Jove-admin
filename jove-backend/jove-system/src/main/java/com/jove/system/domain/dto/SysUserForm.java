package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户表单
 *
 * @author jove
 */
@Data
public class SysUserForm {

    private Long id;

    private Long deptId;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 64, message = "用户名长度必须在2到64个字符之间")
    private String username;

    /** 密码（新增必填，编辑可选） */
    @Size(min = 5, max = 20, message = "密码长度必须在5到20个字符之间")
    private String password;

    private String nickname;
    private String email;
    private String phone;
    private Integer gender;
    private Integer status;
    private String remark;

    /** 关联角色ID列表 */
    private List<Long> roleIds;

    /** 关联岗位ID列表 */
    private List<Long> postIds;
}
