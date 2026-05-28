package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.domain.SysRole;
import com.creative.backend.domain.SysUserRole;
import com.creative.backend.mapper.SysRoleMapper;
import com.creative.backend.mapper.SysUserRoleMapper;
import com.creative.backend.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private static final int ENABLED_STATUS = 1;

    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    public List<SysRole> getEnabledRolesByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream()
                .map(SysUserRole::getRoleId)
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }

        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .in(SysRole::getId, roleIds)
                .eq(SysRole::getStatus, ENABLED_STATUS));
    }

    @Override
    public List<String> getEnabledRoleCodesByUserId(Long userId) {
        return getEnabledRolesByUserId(userId).stream()
                .map(SysRole::getCode)
                .toList();
    }

    @Override
    public boolean hasAdminAccess(Long userId) {
        return getEnabledRolesByUserId(userId).stream()
                .anyMatch(role -> Boolean.TRUE.equals(role.getAdminAccess()));
    }
}
