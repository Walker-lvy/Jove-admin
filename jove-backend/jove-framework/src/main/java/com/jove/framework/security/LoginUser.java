package com.jove.framework.security;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.jove.common.constants.RoleDataScope;
import com.jove.common.constants.SecurityConstants;
import com.jove.common.core.AuthenticatedUser;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 登录用户信息
 * <p>
 * 实现 Spring Security 的 UserDetails 接口，封装当前登录用户的权限信息。
 * 在 JWT 认证流程中被存储到 SecurityContext 中。
 * </p>
 *
 * @author jove
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(value = {"superAdmin", "hasPermission", "hasRole"}, ignoreUnknown = true)
public class LoginUser implements UserDetails, AuthenticatedUser, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 部门ID */
    private Long deptId;

    /** 用户名 */
    private String username;

    /** 密码（仅认证时使用，序列化时忽略） */
    @JsonIgnore
    private String password;

    /** 昵称 */
    private String nickname;

    /** 用户拥有的权限标识集合 */
    private Set<String> permissions;

    /** 用户拥有的角色标识集合 */
    private Set<String> roles;

    /** Token 唯一标识（用于强制下线等场景） */
    private String tokenKey;

    /** 登录时间 */
    private Long loginTime;

    /** 过期时间 */
    private Long expireTime;

    /** 登录IP */
    private String ip;

    /** 登录地点 */
    private String location;

    /** 浏览器类型 */
    private String browser;

    /** 操作系统 */
    private String os;

    /** 是否须修改密码（首次登录等） */
    private boolean mustChangePwd;

    /** 角色的数据权限信息列表 */
    private List<RoleDataScope> dataScopes;

    /** 权限列表 */
    @JsonIgnore
    private Collection<? extends GrantedAuthority> authorities;

    public LoginUser(Long userId, Long deptId, String username, String password,
                     Set<String> permissions, Set<String> roles) {
        this.userId = userId;
        this.deptId = deptId;
        this.username = username;
        this.password = password;
        this.permissions = permissions;
        this.roles = roles;
        initAuthorities();
        this.loginTime = System.currentTimeMillis();
    }

    /**
     * 根据 permissions 和 roles 构建 Spring Security 权限集合
     */
    public void initAuthorities() {
        Set<GrantedAuthority> authoritySet = new HashSet<>();
        if (permissions != null) {
            permissions.forEach(permission -> authoritySet.add(new SimpleGrantedAuthority(permission)));
        }
        if (roles != null) {
            roles.forEach(role -> authoritySet.add(new SimpleGrantedAuthority("ROLE_" + role)));
        }
        this.authorities = authoritySet;
    }

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return true;
    }

    /**
     * 判断是否为超级管理员
     */
    public boolean isSuperAdmin() {
        return SecurityConstants.SUPER_ADMIN.equals(username);
    }

    /**
     * 判断是否拥有某个权限
     */
    public boolean hasPermission(String permission) {
        if (isSuperAdmin()) {
            return true;
        }
        return permissions != null && permissions.contains(permission);
    }

    /**
     * 判断是否拥有某个角色
     */
    public boolean hasRole(String role) {
        if (isSuperAdmin()) {
            return true;
        }
        return roles != null && roles.contains(role);
    }
}
