package com.jove.common.constants;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 角色数据权限信息
 * <p>
 * 存储单个角色的数据权限范围和自定义部门ID列表，
 * 登录时加载到 LoginUser 中，供 DataScopeAspect 使用。
 * </p>
 *
 * @author jove
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleDataScope implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 角色ID */
    private Long roleId;

    /** 数据权限范围：1-全部, 2-自定义, 3-本部门, 4-本部门及下级, 5-仅本人 */
    private Integer dataScope;

    /** 自定义数据权限时的部门ID列表（dataScope=2 时有值） */
    private List<Long> deptIds;
}
