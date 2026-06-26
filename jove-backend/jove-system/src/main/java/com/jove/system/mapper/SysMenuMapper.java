package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jove.system.domain.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * 菜单权限 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    @Select("""
            SELECT DISTINCT m.permission
            FROM sys_menu m
            INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
            INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND m.permission IS NOT NULL
              AND m.permission != ''
              AND m.status = 0
            """)
    Set<String> selectPermissionsByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT DISTINCT permission
            FROM sys_menu
            WHERE permission IS NOT NULL
              AND permission != ''
              AND status = 0
            """)
    Set<String> selectAllPermissions();

    /**
     * 查询菜单是否被角色关联
     */
    @Select("SELECT COUNT(*) FROM sys_role_menu WHERE menu_id = #{menuId}")
    int countRoleByMenuId(@Param("menuId") Long menuId);

    @Select("""
            SELECT DISTINCT m.*
            FROM sys_menu m
            INNER JOIN sys_role_menu rm ON m.id = rm.menu_id
            INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND m.status = 0
            ORDER BY m.parent_id ASC, m.sort ASC, m.id ASC
            """)
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);
}
