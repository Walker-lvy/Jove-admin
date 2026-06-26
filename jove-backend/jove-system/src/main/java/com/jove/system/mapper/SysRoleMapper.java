package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.common.constants.RoleDataScope;
import com.jove.system.domain.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * 角色 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    @Select("""
            SELECT r.role_key
            FROM sys_role r
            INNER JOIN sys_user_role ur ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND r.status = 0
              AND r.deleted = 0
            """)
    Set<String> selectRoleKeysByUserId(@Param("userId") Long userId);

    /**
     * 查询角色关联的用户数量
     */
    @Select("SELECT COUNT(*) FROM sys_user_role WHERE role_id = #{roleId}")
    int countUserByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询角色的菜单ID列表
     */
    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId}")
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量插入角色-菜单关联
     */
    void insertRoleMenu(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /**
     * 删除角色的所有菜单关联
     */
    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    void deleteRoleMenuByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询角色的数据权限部门ID列表
     */
    @Select("SELECT dept_id FROM sys_role_dept WHERE role_id = #{roleId}")
    List<Long> selectDeptIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量插入角色-部门关联
     */
    void insertRoleDept(@Param("roleId") Long roleId, @Param("deptIds") List<Long> deptIds);

    /**
     * 删除角色的所有部门关联
     */
    @Delete("DELETE FROM sys_role_dept WHERE role_id = #{roleId}")
    void deleteRoleDeptByRoleId(@Param("roleId") Long roleId);

    /**
     * 查询用户所有角色的数据权限信息
     */
    @Select("""
            SELECT r.id AS roleId, r.data_scope AS dataScope
            FROM sys_role r
            INNER JOIN sys_user_role ur ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND r.status = 0
              AND r.deleted = 0
            """)
    List<RoleDataScope> selectRoleDataScopesByUserId(@Param("userId") Long userId);
}
