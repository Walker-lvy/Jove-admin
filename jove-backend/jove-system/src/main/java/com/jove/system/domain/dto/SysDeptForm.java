package com.jove.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 部门表单
 *
 * @author jove
 */
@Data
public class SysDeptForm {

    /** 部门ID（编辑时必填） */
    private Long id;

    /** 父部门ID */
    private Long parentId;

    /** 部门名称 */
    @NotBlank(message = "部门名称不能为空")
    @Size(max = 64, message = "部门名称长度不能超过64个字符")
    private String deptName;

    /** 显示排序 */
    private Integer sort;

    /** 负责人 */
    private String leader;

    /** 负责人用户ID */
    private Long leaderId;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 状态（0-正常, 1-停用） */
    private Integer status;
}
