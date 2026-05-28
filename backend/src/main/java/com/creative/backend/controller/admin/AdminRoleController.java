package com.creative.backend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.domain.SysRole;
import com.creative.backend.domain.SysRoleRoute;
import com.creative.backend.domain.SysUserRole;
import com.creative.backend.mapper.SysRoleRouteMapper;
import com.creative.backend.mapper.SysRoleMapper;
import com.creative.backend.mapper.SysUserRoleMapper;
import com.creative.backend.pojo.ResponseResult;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/roles")
public class AdminRoleController {

    private final SysRoleMapper roleMapper;
    private final SysRoleRouteMapper roleRouteMapper;
    private final SysUserRoleMapper userRoleMapper;

    @GetMapping
    public ResponseResult<List<SysRole>> listRoles() {
        return ResponseResult.success(roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .orderByAsc(SysRole::getId)));
    }

    @PostMapping
    public ResponseResult<Void> createRole(@RequestBody SysRole role) {
        if (role.getId() != null) {
            role.setId(null);
        }
        role.setSystemRole(false);
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        if (role.getAdminAccess() == null) {
            role.setAdminAccess(false);
        }
        roleMapper.insert(role);
        return ResponseResult.success();
    }

    @PutMapping
    public ResponseResult<Void> updateRole(@RequestBody SysRole role) {
        SysRole existing = roleMapper.selectById(role.getId());
        if (existing == null) {
            return ResponseResult.fail("角色不存在");
        }
        if (Boolean.TRUE.equals(existing.getSystemRole())) {
            existing.setName(role.getName());
            existing.setDescription(role.getDescription());
            roleMapper.updateById(existing);
            return ResponseResult.success();
        }
        role.setSystemRole(false);
        roleMapper.updateById(role);
        return ResponseResult.success();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseResult<Void> deleteRole(@PathVariable Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            return ResponseResult.success();
        }
        if (Boolean.TRUE.equals(role.getSystemRole())) {
            return ResponseResult.fail("系统角色不能删除");
        }
        roleRouteMapper.delete(new LambdaQueryWrapper<SysRoleRoute>().eq(SysRoleRoute::getRoleId, id));
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, id));
        roleMapper.deleteById(id);
        return ResponseResult.success();
    }

    @GetMapping("/{id}/routes")
    public ResponseResult<List<Long>> listRoleRouteIds(@PathVariable Long id) {
        return ResponseResult.success(roleRouteMapper.selectList(new LambdaQueryWrapper<SysRoleRoute>()
                        .eq(SysRoleRoute::getRoleId, id))
                .stream()
                .map(SysRoleRoute::getRouteId)
                .toList());
    }

    @PutMapping("/{id}/routes")
    @Transactional
    public ResponseResult<Void> updateRoleRoutes(@PathVariable Long id, @RequestBody RoleRoutesRequest request) {
        if (roleMapper.selectById(id) == null) {
            return ResponseResult.fail("角色不存在");
        }
        List<Long> routeIds = request.routeIds() == null ? List.of() : request.routeIds().stream().distinct().toList();
        roleRouteMapper.delete(new LambdaQueryWrapper<SysRoleRoute>().eq(SysRoleRoute::getRoleId, id));
        for (Long routeId : routeIds) {
            SysRoleRoute roleRoute = new SysRoleRoute();
            roleRoute.setRoleId(id);
            roleRoute.setRouteId(routeId);
            roleRouteMapper.insert(roleRoute);
        }
        return ResponseResult.success();
    }

    public record RoleRoutesRequest(List<Long> routeIds) {
    }
}
