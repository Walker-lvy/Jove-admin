package com.jove.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jove.common.core.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门实体
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDept extends BasePO {

    /** 部门ID */
    private Long id;

    /** 父部门ID（0=顶级） */
    private Long parentId;

    /** 祖级列表（如 0,1,100,101） */
    private String ancestors;

    /** 部门名称 */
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
