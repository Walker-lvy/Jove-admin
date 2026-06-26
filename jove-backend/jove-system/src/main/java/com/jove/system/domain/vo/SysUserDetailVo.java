package com.jove.system.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 用户详情 VO
 *
 * @author jove
 */
@Data
public class SysUserDetailVo {

    private SysUserVo user;

    /** 角色列表 */
    private List<RoleInfo> roles;

    /** 岗位列表 */
    private List<PostInfo> posts;

    /** 所有角色（用于编辑时选择） */
    private List<RoleInfo> allRoles;

    /** 所有岗位（用于编辑时选择） */
    private List<PostInfo> allPosts;

    @Data
    public static class RoleInfo {
        private Long id;
        private String roleName;
        private String roleKey;
    }

    @Data
    public static class PostInfo {
        private Long id;
        private String postCode;
        private String postName;
    }
}
