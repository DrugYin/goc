package com.creative.backend.service;

import com.creative.backend.domain.SysRole;

import java.util.List;

public interface UserRoleService {

    List<SysRole> getEnabledRolesByUserId(Long userId);

    List<String> getEnabledRoleCodesByUserId(Long userId);

    boolean hasAdminAccess(Long userId);
}
