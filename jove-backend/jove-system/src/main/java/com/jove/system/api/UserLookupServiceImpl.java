package com.jove.system.api;

import com.jove.system.domain.entity.SysDept;
import com.jove.system.domain.entity.SysUser;
import com.jove.system.mapper.SysDeptMapper;
import com.jove.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserLookupServiceImpl implements IUserLookup {

    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;

    @Override
    public List<Long> allActiveUserIds() {
        return sysUserMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 0)
                        .select(SysUser::getId)
        ).stream().map(SysUser::getId).toList();
    }

    @Override
    public List<Long> activeUserIdsByDeptIds(List<Long> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) return List.of();
        return sysUserMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 0)
                        .in(SysUser::getDeptId, deptIds)
                        .select(SysUser::getId)
        ).stream().map(SysUser::getId).toList();
    }

    @Override
    public List<UserSimple> batchUserInfo(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) return List.of();
        List<SysUser> users = sysUserMapper.selectByIds(userIds);
        if (users.isEmpty()) return List.of();
        List<Long> deptIds = users.stream().map(SysUser::getDeptId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, String> deptNameMap = deptIds.isEmpty() ? Map.of()
                : sysDeptMapper.selectByIds(deptIds).stream()
                .collect(Collectors.toMap(SysDept::getId, SysDept::getDeptName));
        return users.stream().map(u -> {
            UserSimple s = new UserSimple();
            s.setUserId(u.getId());
            s.setUsername(u.getUsername());
            s.setNickname(u.getNickname());
            s.setDeptId(u.getDeptId());
            s.setDeptName(u.getDeptId() == null ? null : deptNameMap.get(u.getDeptId()));
            return s;
        }).toList();
    }
}
