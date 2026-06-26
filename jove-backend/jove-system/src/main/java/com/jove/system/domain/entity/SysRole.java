package com.jove.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jove.common.core.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体
 *
 * @author jove
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BasePO {

    private Long id;
    private String roleName;
    private String roleKey;
    private Integer sort;

    /** 数据权限范围：1-全部, 2-自定义, 3-本部门, 4-本部门及下级, 5-仅本人 */
    private Integer dataScope;

    /** 状态（0-正常, 1-停用） */
    private Integer status;

    private String remark;
}
