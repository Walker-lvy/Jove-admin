package com.jove.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.constants.SecurityConstants;
import com.jove.common.constants.UserConstants;
import com.jove.common.core.PageResult;
import com.jove.common.exception.ServiceException;
import com.jove.system.domain.dto.SysUserForm;
import com.jove.system.domain.dto.SysUserQuery;
import com.jove.system.domain.entity.SysPost;
import com.jove.system.domain.entity.SysRole;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.domain.vo.SysUserDetailVo;
import com.jove.system.domain.vo.SysUserVo;
import com.jove.system.mapper.SysPostMapper;
import com.jove.system.mapper.SysRoleMapper;
import com.jove.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户管理服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPostMapper sysPostMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     */
    public PageResult<SysUserVo> page(SysUserQuery query) {
        Page<SysUserVo> page = sysUserMapper.selectUserPage(
                new Page<>(query.getPageNum(), query.getPageSize()), query);
        return PageResult.of(page.getRecords(), page.getTotal());
    }

    /**
     * 获取用户详情
     */
    public SysUserDetailVo getDetail(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        SysUserDetailVo detail = new SysUserDetailVo();

        SysUserVo vo = new SysUserVo();
        vo.setId(user.getId());
        vo.setDeptId(user.getDeptId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setGender(user.getGender());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        detail.setUser(vo);

        List<Long> roleIds = sysUserMapper.selectRoleIdsByUserId(id);
        if (!roleIds.isEmpty()) {
            List<SysRole> roles = sysRoleMapper.selectBatchIds(roleIds);
            detail.setRoles(roles.stream().map(r -> {
                SysUserDetailVo.RoleInfo ri = new SysUserDetailVo.RoleInfo();
                ri.setId(r.getId());
                ri.setRoleName(r.getRoleName());
                ri.setRoleKey(r.getRoleKey());
                return ri;
            }).toList());
        }

        List<Long> postIds = sysUserMapper.selectPostIdsByUserId(id);
        if (!postIds.isEmpty()) {
            List<SysPost> posts = sysPostMapper.selectBatchIds(postIds);
            detail.setPosts(posts.stream().map(p -> {
                SysUserDetailVo.PostInfo pi = new SysUserDetailVo.PostInfo();
                pi.setId(p.getId());
                pi.setPostCode(p.getPostCode());
                pi.setPostName(p.getPostName());
                return pi;
            }).toList());
        }

        List<SysRole> allRoles = sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getStatus, 0).orderByAsc(SysRole::getSort));
        detail.setAllRoles(allRoles.stream().map(r -> {
            SysUserDetailVo.RoleInfo ri = new SysUserDetailVo.RoleInfo();
            ri.setId(r.getId());
            ri.setRoleName(r.getRoleName());
            ri.setRoleKey(r.getRoleKey());
            return ri;
        }).toList());

        List<SysPost> allPosts = sysPostMapper.selectList(
                new LambdaQueryWrapper<SysPost>().eq(SysPost::getStatus, 0).orderByAsc(SysPost::getSort));
        detail.setAllPosts(allPosts.stream().map(p -> {
            SysUserDetailVo.PostInfo pi = new SysUserDetailVo.PostInfo();
            pi.setId(p.getId());
            pi.setPostCode(p.getPostCode());
            pi.setPostName(p.getPostName());
            return pi;
        }).toList());

        return detail;
    }

    /**
     * 新增用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(SysUserForm form) {
        checkUsernameUnique(form.getUsername(), null);
        if (form.getPassword() == null || form.getPassword().isEmpty()) {
            form.setPassword(UserConstants.DEFAULT_PASSWORD);
        }
        SysUser user = new SysUser();
        user.setDeptId(form.getDeptId());
        user.setUsername(form.getUsername());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setGender(form.getGender());
        user.setStatus(form.getStatus() != null ? form.getStatus() : 0);
        user.setMustChangePwd(UserConstants.MUST_CHANGE_PWD_YES);
        user.setPwdUpdateTime(LocalDateTime.now());
        user.setRemark(form.getRemark());
        sysUserMapper.insert(user);

        if (form.getRoleIds() != null && !form.getRoleIds().isEmpty()) {
            sysUserMapper.insertUserRoles(user.getId(), form.getRoleIds());
        }
        if (form.getPostIds() != null && !form.getPostIds().isEmpty()) {
            sysUserMapper.insertUserPosts(user.getId(), form.getPostIds());
        }
    }

    /**
     * 编辑用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysUserForm form) {
        if (form.getId() == null) {
            throw new ServiceException("用户ID不能为空");
        }
        SysUser existing = sysUserMapper.selectById(form.getId());
        if (existing == null) {
            throw new ServiceException("用户不存在");
        }
        checkSuperAdmin(existing);
        checkUsernameUnique(form.getUsername(), form.getId());

        SysUser user = new SysUser();
        user.setId(form.getId());
        user.setDeptId(form.getDeptId());
        user.setUsername(form.getUsername());
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        user.setPhone(form.getPhone());
        user.setGender(form.getGender());
        user.setStatus(form.getStatus());
        user.setRemark(form.getRemark());

        if (form.getPassword() != null && !form.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
            user.setPwdUpdateTime(LocalDateTime.now());
        }
        sysUserMapper.updateById(user);

        sysUserMapper.deleteUserRoles(form.getId());
        if (form.getRoleIds() != null && !form.getRoleIds().isEmpty()) {
            sysUserMapper.insertUserRoles(form.getId(), form.getRoleIds());
        }
        sysUserMapper.deleteUserPosts(form.getId());
        if (form.getPostIds() != null && !form.getPostIds().isEmpty()) {
            sysUserMapper.insertUserPosts(form.getId(), form.getPostIds());
        }
    }

    /**
     * 批量删除用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void remove(List<Long> ids) {
        for (Long id : ids) {
            SysUser user = sysUserMapper.selectById(id);
            if (user == null) continue;
            checkSuperAdmin(user);
            sysUserMapper.deleteUserRoles(id);
            sysUserMapper.deleteUserPosts(id);
            sysUserMapper.deleteById(id);
        }
    }

    /**
     * 重置密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPwd(Long userId, String newPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        checkSuperAdmin(user);
        sysUserMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getPassword, passwordEncoder.encode(newPassword))
                .set(SysUser::getPwdUpdateTime, LocalDateTime.now())
                .set(SysUser::getMustChangePwd, UserConstants.MUST_CHANGE_PWD_YES));
    }

    /**
     * 状态切换
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long userId, Integer status) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        checkSuperAdmin(user);
        user.setStatus(status);
        sysUserMapper.updateById(user);
    }
    private void checkSuperAdmin(SysUser user) {
        if (SecurityConstants.SUPER_ADMIN.equals(user.getUsername())) {
            throw new ServiceException("不允许操作超级管理员");
        }
    }

    private void checkUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .ne(excludeId != null, SysUser::getId, excludeId);
        if (sysUserMapper.selectCount(wrapper) > 0) {
            throw new ServiceException("用户名「" + username + "」已存在");
        }
    }
}
