package com.jove.system.domain.vo;

import lombok.Data;

import java.util.Set;

/**
 * 当前登录用户信息
 *
 * @author jove
 */
@Data
public class UserInfoVo {

    private UserVo user;

    private Set<String> roles;

    private Set<String> permissions;

    @Data
    public static class UserVo {

        private Long userId;

        private String username;

        private String nickname;

        private String avatar;

        private Long deptId;

        /** 是否须修改密码 */
        private boolean needChangePassword;
    }
}
