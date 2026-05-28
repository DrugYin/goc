package com.creative.backend.controller.admin;

import com.creative.backend.pojo.PageResult;
import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.domain.AuditAction;
import com.creative.backend.domain.SysRefreshToken;
import com.creative.backend.domain.SysRole;
import com.creative.backend.domain.SysUser;
import com.creative.backend.domain.SysUserRole;
import com.creative.backend.mapper.SysRefreshTokenMapper;
import com.creative.backend.mapper.SysRoleMapper;
import com.creative.backend.mapper.SysUserMapper;
import com.creative.backend.mapper.SysUserRoleMapper;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.security.PasswordPolicy;
import com.creative.backend.security.SecurityUtils;
import com.creative.backend.service.AuditLogService;
import com.creative.backend.service.UserRoleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminUserController {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRefreshTokenMapper refreshTokenMapper;
    private final UserRoleService userRoleService;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicy passwordPolicy;

    @GetMapping
    public ResponseResult<PageResult<Map<String, Object>>> listUsers() {
        List<SysUser> allUsers = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>().orderByDesc(SysUser::getId));
        Map<Long, List<String>> rolesByUserId = batchGetRoleCodes(allUsers.stream()
                .map(SysUser::getId).toList());
        List<Map<String, Object>> users = allUsers.stream()
                .map(user -> toUserRow(user, rolesByUserId))
                .toList();
        return ResponseResult.success(new PageResult<>((long) users.size(), users));
    }

    private Map<Long, List<String>> batchGetRoleCodes(List<Long> userIds) {
        if (userIds.isEmpty()) return Map.of();
        List<SysUserRole> links = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, userIds));
        if (links.isEmpty()) return Map.of();
        List<Long> roleIds = links.stream().map(SysUserRole::getRoleId).distinct().toList();
        Map<Long, String> roleCodeMap = roleMapper.selectList(
                        new LambdaQueryWrapper<SysRole>().in(SysRole::getId, roleIds)
                                .eq(SysRole::getStatus, SysUser.ENABLED))
                .stream().collect(Collectors.toMap(SysRole::getId, SysRole::getCode));
        Map<Long, List<String>> result = new HashMap<>();
        for (SysUserRole link : links) {
            String code = roleCodeMap.get(link.getRoleId());
            if (code != null) {
                result.computeIfAbsent(link.getUserId(), k -> new java.util.ArrayList<>()).add(code);
            }
        }
        return result;
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseResult<Void> deleteUser(@PathVariable Long id) {
        CurrentUser currentUser = SecurityUtils.currentUser();
        if (currentUser.id().equals(id)) {
            return ResponseResult.fail("不能删除当前登录用户");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            return ResponseResult.success();
        }
        if (hasRole(id, SysRole.SUPER_ADMIN) && enabledSuperAdminCount() <= 1) {
            return ResponseResult.fail("不能删除最后一个启用的超级管理员");
        }
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, id));
        refreshTokenMapper.delete(new LambdaQueryWrapper<SysRefreshToken>()
                .eq(SysRefreshToken::getUserId, id));
        userMapper.deleteById(id);
        auditLogService.record(currentUser.id(), AuditAction.DELETE_USER, "USER", String.valueOf(id), user.getUsername());
        return ResponseResult.success();
    }

    @PutMapping("/{id}/status")
    public ResponseResult<Void> updateStatus(@PathVariable Long id, @RequestBody UserStatusRequest request) {
        CurrentUser currentUser = SecurityUtils.currentUser();
        if (request.status() == null || (request.status() != 0 && request.status() != 1)) {
            return ResponseResult.fail("状态值必须为 0 或 1");
        }
        if (currentUser.id().equals(id) && request.status() == 0) {
            return ResponseResult.fail("不能禁用当前登录用户");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            return ResponseResult.fail("用户不存在");
        }
        if (request.status() == 0 && hasRole(id, SysRole.SUPER_ADMIN) && enabledSuperAdminCount() <= 1) {
            return ResponseResult.fail("不能禁用最后一个启用的超级管理员");
        }
        user.setStatus(request.status());
        userMapper.updateById(user);
        auditLogService.record(currentUser.id(), AuditAction.UPDATE_USER_STATUS, "USER", String.valueOf(id),
                user.getUsername() + ":" + request.status());
        return ResponseResult.success();
    }

    @PutMapping("/{id}/roles")
    @Transactional
    public ResponseResult<Void> updateRoles(@PathVariable Long id, @RequestBody UserRolesRequest request) {
        CurrentUser currentUser = SecurityUtils.currentUser();
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            return ResponseResult.fail("用户不存在");
        }
        List<Long> roleIds = request.roleIds() == null ? List.of() : request.roleIds().stream().distinct().toList();
        if (roleIds.isEmpty()) {
            return ResponseResult.fail("用户至少需要一个角色");
        }
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>().in(SysRole::getId, roleIds));
        if (roles.size() != roleIds.size()) {
            return ResponseResult.fail("包含不存在的角色");
        }
        boolean removingSuperAdmin = hasRole(id, SysRole.SUPER_ADMIN) && roles.stream()
                .noneMatch(role -> SysRole.SUPER_ADMIN.equals(role.getCode()));
        if (removingSuperAdmin && enabledSuperAdminCount() <= 1) {
            return ResponseResult.fail("不能移除最后一个启用超级管理员的角色");
        }
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id));
        for (Long roleId : roleIds) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(id);
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
        auditLogService.record(currentUser.id(), AuditAction.UPDATE_USER_ROLES, "USER", String.valueOf(id),
                user.getUsername() + ":" + roleIds);
        return ResponseResult.success();
    }

    @PutMapping("/{id}/password")
    public ResponseResult<Void> resetPassword(@PathVariable Long id, @RequestBody ResetPasswordRequest request) {
        CurrentUser currentUser = SecurityUtils.currentUser();
        if (!passwordPolicy.isValid(request.password())) {
            return ResponseResult.fail("密码需为 8-64 位并包含字母和数字");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            return ResponseResult.fail("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setForcePasswordChange(true);
        userMapper.updateById(user);
        refreshTokenMapper.delete(new LambdaQueryWrapper<SysRefreshToken>()
                .eq(SysRefreshToken::getUserId, id));
        auditLogService.record(currentUser.id(), AuditAction.RESET_USER_PASSWORD, "USER", String.valueOf(id), user.getUsername());
        return ResponseResult.success();
    }

    private Map<String, Object> toUserRow(SysUser user, Map<Long, List<String>> rolesByUserId) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", user.getId());
        row.put("username", user.getUsername());
        row.put("nickname", user.getNickname());
        row.put("email", user.getEmail());
        row.put("status", user.getStatus());
        row.put("forcePasswordChange", user.getForcePasswordChange());
        row.put("roles", rolesByUserId.getOrDefault(user.getId(), List.of()));
        return row;
    }

    private boolean hasRole(Long userId, String roleCode) {
        return userRoleService.getEnabledRolesByUserId(userId).stream()
                .map(SysRole::getCode)
                .anyMatch(roleCode::equals);
    }

    private long enabledSuperAdminCount() {
        return userRoleMapper.countEnabledUsersWithRole(SysRole.SUPER_ADMIN);
    }

    public record UserStatusRequest(Integer status) {
    }

    public record UserRolesRequest(List<Long> roleIds) {
    }

    public record ResetPasswordRequest(String password) {
    }
}
