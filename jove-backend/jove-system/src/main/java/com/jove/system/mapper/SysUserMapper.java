package com.jove.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.system.domain.dto.SysUserQuery;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.domain.vo.SysUserVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户 Mapper
 *
 * @author jove
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 分页查询用户列表（关联部门）
     */
    Page<SysUserVo> selectUserPage(Page<?> page, @Param("query") SysUserQuery query);

    /**
     * 批量插入用户-角色关联
     */
    @Insert({
            "<script>",
            "INSERT INTO sys_user_role (user_id, role_id) VALUES",
            "<foreach collection='roleIds' item='roleId' separator=','>",
            "(#{userId}, #{roleId})",
            "</foreach>",
            "</script>"
    })
    void insertUserRoles(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    /**
     * 删除用户的所有角色关联
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    void deleteUserRoles(@Param("userId") Long userId);

    /**
     * 批量插入用户-岗位关联
     */
    @Insert({
            "<script>",
            "INSERT INTO sys_user_post (user_id, post_id) VALUES",
            "<foreach collection='postIds' item='postId' separator=','>",
            "(#{userId}, #{postId})",
            "</foreach>",
            "</script>"
    })
    void insertUserPosts(@Param("userId") Long userId, @Param("postIds") List<Long> postIds);

    /**
     * 删除用户的所有岗位关联
     */
    @Delete("DELETE FROM sys_user_post WHERE user_id = #{userId}")
    void deleteUserPosts(@Param("userId") Long userId);

    /**
     * 查询用户关联的角色ID列表
     */
    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户关联的岗位ID列表
     */
    @Select("SELECT post_id FROM sys_user_post WHERE user_id = #{userId}")
    List<Long> selectPostIdsByUserId(@Param("userId") Long userId);
}
