package com.jove.system.service;

import com.jove.common.constants.RoleDataScope;
import com.jove.common.constants.UserConstants;
import com.jove.framework.security.LoginUser;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.mapper.SysRoleMapper;
import com.jove.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * Spring Security 用户加载服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionService sysPermissionService;
    private final LoginRiskService loginRiskService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new DisabledException("账号已停用");
        }
        if (loginRiskService.isLocked(user)) {
            throw new LockedException("账号已锁定，请于 " + user.getLockTime() + " 后再试");
        }

        Set<String> permissions = sysPermissionService.getPermissions(user.getId(), user.getUsername());
        Set<String> roles = sysPermissionService.getRoleKeys(user.getId());

        LoginUser loginUser = new LoginUser(
                user.getId(),
                user.getDeptId(),
                user.getUsername(),
                user.getPassword(),
                permissions,
                roles
        );
        loginUser.setNickname(user.getNickname());
        loginUser.setMustChangePwd(user.getMustChangePwd() != null
                && user.getMustChangePwd() == UserConstants.MUST_CHANGE_PWD_YES);

        List<RoleDataScope> dataScopes = sysRoleMapper.selectRoleDataScopesByUserId(user.getId());
        if (dataScopes != null) {
            for (RoleDataScope rds : dataScopes) {
                if (rds.getDataScope() != null && rds.getDataScope() == 2) {
                    rds.setDeptIds(sysRoleMapper.selectDeptIdsByRoleId(rds.getRoleId()));
                }
            }
            loginUser.setDataScopes(dataScopes);
        }

        return loginUser;
    }
}
