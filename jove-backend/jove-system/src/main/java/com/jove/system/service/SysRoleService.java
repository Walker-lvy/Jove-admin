package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.constants.SecurityConstants;
import com.jove.common.core.PageResult;
import com.jove.common.exception.ServiceException;
import com.jove.system.domain.dto.SysRoleForm;
import com.jove.system.domain.dto.SysRoleQuery;
import com.jove.system.domain.entity.SysRole;
import com.jove.system.domain.vo.SysRoleVo;
import com.jove.system.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色管理服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final SysRoleMapper sysRoleMapper;

    public PageResult<SysRoleVo> page(SysRoleQuery query) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .like(StrUtil.isNotBlank(query.getRoleName()), SysRole::getRoleName, query.getRoleName())
                .like(StrUtil.isNotBlank(query.getRoleKey()), SysRole::getRoleKey, query.getRoleKey())
                .eq(query.getStatus() != null, SysRole::getStatus, query.getStatus())
                .orderByAsc(SysRole::getSort);
        Page<SysRole> page = sysRoleMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<SysRoleVo> list = page.getRecords().stream().map(this::toVo).toList();
        return PageResult.of(list, page.getTotal());
    }

    public SysRoleVo getById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        return toVo(role);
    }

    /**
     * 获取角色关联的菜单ID列表
     */
    public List<Long> getMenuIds(Long roleId) {
        return sysRoleMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 分配菜单权限
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        checkSuperAdmin(role);
        sysRoleMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMapper.insertRoleMenu(roleId, menuIds);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysRoleForm form) {
        checkRoleKeyUnique(form.getRoleKey(), null);
        SysRole role = new SysRole();
        BeanUtils.copyProperties(form, role);
        if (role.getDataScope() == null) {
            role.setDataScope(1);
        }
        sysRoleMapper.insert(role);
        if (form.getMenuIds() != null && !form.getMenuIds().isEmpty()) {
            sysRoleMapper.insertRoleMenu(role.getId(), form.getMenuIds());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysRoleForm form) {
        if (form.getId() == null) {
            throw new ServiceException("角色ID不能为空");
        }
        SysRole existing = sysRoleMapper.selectById(form.getId());
        if (existing == null) {
            throw new ServiceException("角色不存在");
        }
        checkSuperAdmin(existing);
        checkRoleKeyUnique(form.getRoleKey(), form.getId());
        SysRole role = new SysRole();
        BeanUtils.copyProperties(form, role);
        sysRoleMapper.updateById(role);
        sysRoleMapper.deleteRoleMenuByRoleId(form.getId());
        if (form.getMenuIds() != null && !form.getMenuIds().isEmpty()) {
            sysRoleMapper.insertRoleMenu(form.getId(), form.getMenuIds());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(List<Long> ids) {
        for (Long id : ids) {
            SysRole role = sysRoleMapper.selectById(id);
            if (role == null) continue;
            checkSuperAdmin(role);
            int userCount = sysRoleMapper.countUserByRoleId(id);
            if (userCount > 0) {
                throw new ServiceException("角色「" + role.getRoleName() + "」已分配给用户，不允许删除");
            }
            sysRoleMapper.deleteRoleMenuByRoleId(id);
            sysRoleMapper.deleteRoleDeptByRoleId(id);
            sysRoleMapper.deleteById(id);
        }
    }

    /**
     * 分配数据权限
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignDataScope(Long roleId, Integer dataScope, List<Long> deptIds) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        checkSuperAdmin(role);
        role.setDataScope(dataScope);
        sysRoleMapper.updateById(role);
        sysRoleMapper.deleteRoleDeptByRoleId(roleId);
        if (dataScope != null && dataScope == 2 && deptIds != null && !deptIds.isEmpty()) {
            sysRoleMapper.insertRoleDept(roleId, deptIds);
        }
    }

    /**
     * 状态切换
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        checkSuperAdmin(role);
        role.setStatus(status);
        sysRoleMapper.updateById(role);
    }
    private void checkSuperAdmin(SysRole role) {
        if (SecurityConstants.SUPER_ADMIN.equals(role.getRoleKey())) {
            throw new ServiceException("不允许操作超级管理员角色");
        }
    }

    private void checkRoleKeyUnique(String roleKey, Long excludeId) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleKey, roleKey)
                .ne(excludeId != null, SysRole::getId, excludeId);
        if (sysRoleMapper.selectCount(wrapper) > 0) {
            throw new ServiceException("角色标识「" + roleKey + "」已存在");
        }
    }

    private SysRoleVo toVo(SysRole entity) {
        SysRoleVo vo = new SysRoleVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    /**
     * 批量更新排序
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(List<com.jove.common.core.SortItem> items) {
        for (com.jove.common.core.SortItem item : items) {
            SysRole role = sysRoleMapper.selectById(item.getId());
            if (role == null) continue;
            role.setSort(item.getSort());
            sysRoleMapper.updateById(role);
        }
    }
}
