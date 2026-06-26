package com.jove.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jove.common.core.PageResult;
import com.jove.common.core.SortItem;
import com.jove.common.constants.SecurityConstants;
import com.jove.common.exception.ServiceException;
import com.jove.framework.security.LoginUser;
import com.jove.framework.security.SecurityFrameworkUtils;
import com.jove.system.domain.dto.SysMenuForm;
import com.jove.system.domain.dto.SysMenuQuery;
import com.jove.system.domain.dto.SysMenuTreeSortItem;
import com.jove.system.domain.entity.SysMenu;
import com.jove.system.domain.vo.SysMenuTreeSelectVo;
import com.jove.system.domain.vo.SysMenuVo;
import com.jove.system.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单管理服务
 *
 * @author jove
 */
@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final SysMenuMapper sysMenuMapper;

    /**
     * 查询菜单列表（扁平）
     */
    public PageResult<SysMenuVo> list(SysMenuQuery query) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .like(StrUtil.isNotBlank(query.getMenuName()), SysMenu::getMenuName, query.getMenuName())
                .eq(query.getStatus() != null, SysMenu::getStatus, query.getStatus())
                .eq(query.getParentId() != null, SysMenu::getParentId, query.getParentId())
                .orderByAsc(SysMenu::getParentId)
                .orderByAsc(SysMenu::getSort);
        Page<SysMenu> page = sysMenuMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<SysMenuVo> list = page.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        return PageResult.of(list, page.getTotal());
    }

    /**
     * 查询菜单树
     */
    public List<SysMenuVo> tree(SysMenuQuery query) {
        // 拼树必须返回全量菜单，传 parentId 会破坏拼树逻辑
        SysMenuQuery allQuery = new SysMenuQuery();
        allQuery.setMenuName(query.getMenuName());
        allQuery.setStatus(query.getStatus());
        allQuery.setPageSize(9999);
        List<SysMenuVo> all = list(allQuery).getList();
        return buildTree(all);
    }

    public List<SysMenuVo> currentUserTree() {
        LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        List<SysMenu> menus;
        if (loginUser != null && SecurityConstants.SUPER_ADMIN.equals(loginUser.getUsername())) {
            menus = sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .eq(SysMenu::getStatus, 0)
                    .orderByAsc(SysMenu::getParentId)
                    .orderByAsc(SysMenu::getSort)
                    .orderByAsc(SysMenu::getId));
        } else {
            Long userId = loginUser != null ? loginUser.getUserId() : null;
            menus = userId == null ? List.of() : sysMenuMapper.selectMenusByUserId(userId);
        }
        List<SysMenuVo> all = menus.stream().map(this::toVo).collect(Collectors.toList());
        return buildTree(all);
    }

    /**
     * 获取菜单详情
     */
    public SysMenuVo getById(Long id) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new ServiceException("菜单不存在");
        }
        return toVo(menu);
    }

    /**
     * 新增菜单
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(SysMenuForm form) {
        if (form.getParentId() == null) {
            form.setParentId(0L);
        }
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(form, menu);
        sysMenuMapper.insert(menu);
    }

    /**
     * 编辑菜单
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysMenuForm form) {
        if (form.getId() == null) {
            throw new ServiceException("菜单ID不能为空");
        }
        if (sysMenuMapper.selectById(form.getId()) == null) {
            throw new ServiceException("菜单不存在");
        }
        if (form.getId().equals(form.getParentId())) {
            throw new ServiceException("上级菜单不能是自己");
        }
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(form, menu);
        sysMenuMapper.updateById(menu);
    }

    /**
     * 删除菜单（物理删除）
     */
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        long childCount = sysMenuMapper.selectCount(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, id));
        if (childCount > 0) {
            throw new ServiceException("存在子菜单，不允许删除");
        }
        int roleCount = sysMenuMapper.countRoleByMenuId(id);
        if (roleCount > 0) {
            throw new ServiceException("菜单已分配给角色，不允许删除");
        }
        sysMenuMapper.deleteById(id);
    }

    /**
     * 获取菜单树选择数据（简化格式）
     */
    public List<SysMenuTreeSelectVo> treeSelect() {
        List<SysMenu> menus = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getStatus, 0)
                        .orderByAsc(SysMenu::getSort));
        List<SysMenuTreeSelectVo> nodes = menus.stream().map(m -> {
            SysMenuTreeSelectVo node = new SysMenuTreeSelectVo();
            node.setId(m.getId());
            node.setLabel(m.getMenuName());
            return node;
        }).collect(Collectors.toList());

        return buildSelectTree(nodes);
    }
    private List<SysMenuVo> buildTree(List<SysMenuVo> all) {
        Map<Long, List<SysMenuVo>> parentIdMap = all.stream()
                .collect(Collectors.groupingBy(SysMenuVo::getParentId));
        all.forEach(node -> {
            List<SysMenuVo> children = parentIdMap.get(node.getId());
            if (children != null) {
                children.sort(Comparator.comparing(SysMenuVo::getSort));
                node.setChildren(children);
            }
        });
        List<SysMenuVo> roots = parentIdMap.getOrDefault(0L, List.of());
        roots.sort(Comparator.comparing(SysMenuVo::getSort));
        return roots;
    }

    private List<SysMenuTreeSelectVo> buildSelectTree(List<SysMenuTreeSelectVo> all) {
        Map<Long, List<SysMenuTreeSelectVo>> parentIdMap = all.stream()
                .collect(Collectors.groupingBy(SysMenuTreeSelectVo::getId));
        List<SysMenu> menus = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getStatus, 0).orderByAsc(SysMenu::getSort));
        Map<Long, List<SysMenu>> menuParentMap = menus.stream()
                .collect(Collectors.groupingBy(SysMenu::getParentId));

        Map<Long, SysMenuTreeSelectVo> nodeMap = all.stream()
                .collect(Collectors.toMap(SysMenuTreeSelectVo::getId, n -> n));

        menus.forEach(m -> {
            List<SysMenu> children = menuParentMap.get(m.getId());
            if (children != null) {
                SysMenuTreeSelectVo parent = nodeMap.get(m.getId());
                if (parent != null) {
                    parent.setChildren(children.stream()
                            .map(c -> nodeMap.get(c.getId()))
                            .filter(n -> n != null)
                            .collect(Collectors.toList()));
                }
            }
        });

        List<SysMenu> roots = menuParentMap.getOrDefault(0L, List.of());
        return roots.stream()
                .map(m -> nodeMap.get(m.getId()))
                .filter(n -> n != null)
                .collect(Collectors.toList());
    }

    private SysMenuVo toVo(SysMenu entity) {
        SysMenuVo vo = new SysMenuVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new ServiceException("菜单不存在");
        }
        menu.setStatus(status);
        sysMenuMapper.updateById(menu);
    }

    /**
     * 批量更新排序
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSort(List<SortItem> items) {
        for (SortItem item : items) {
            SysMenu menu = sysMenuMapper.selectById(item.getId());
            if (menu == null) continue;
            menu.setSort(item.getSort());
            sysMenuMapper.updateById(menu);
        }
    }

    /**
     * 树形排序（同时更新 parentId 和 sort）
     */
    @Transactional(rollbackFor = Exception.class)
    public void treeSort(List<SysMenuTreeSortItem> items) {
        for (SysMenuTreeSortItem item : items) {
            SysMenu menu = sysMenuMapper.selectById(item.getId());
            if (menu == null) continue;
            menu.setParentId(item.getParentId() != null ? item.getParentId() : 0L);
            menu.setSort(item.getSort());
            sysMenuMapper.updateById(menu);
        }
    }
}
