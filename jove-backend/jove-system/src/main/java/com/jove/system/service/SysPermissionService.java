package com.jove.system.service;

import com.jove.common.constants.SecurityConstants;
import com.jove.system.mapper.SysMenuMapper;
import com.jove.system.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Set;

/**
 * 用户权限查询服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysPermissionService {

    private final SysMenuMapper sysMenuMapper;
    private final SysRoleMapper sysRoleMapper;

    /**
     * 查询用户权限标识
     */
    public Set<String> getPermissions(Long userId, String username) {
        if (SecurityConstants.SUPER_ADMIN.equals(username)) {
            Set<String> permissions = sysMenuMapper.selectAllPermissions();
            return permissions != null ? permissions : Collections.emptySet();
        }
        Set<String> permissions = sysMenuMapper.selectPermissionsByUserId(userId);
        return permissions != null ? permissions : Collections.emptySet();
    }

    /**
     * 查询用户角色标识
     */
    public Set<String> getRoleKeys(Long userId) {
        Set<String> roles = sysRoleMapper.selectRoleKeysByUserId(userId);
        return roles != null ? roles : Collections.emptySet();
    }
}
