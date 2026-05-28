package com.creative.backend.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.domain.SysRole;
import com.creative.backend.domain.SysRoleRoute;
import com.creative.backend.domain.SysRoute;
import com.creative.backend.mapper.SysRoleRouteMapper;
import com.creative.backend.mapper.SysRouteMapper;
import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/routes")
public class AdminRouteController {

    private static final int ENABLED_STATUS = 1;
    private static final Map<String, String> COMPONENT_WHITELIST = Map.of(
            "AdminDashboard", "后台首页",
            "AdminUsers", "用户管理",
            "AdminRoles", "角色管理",
            "AdminRoutes", "路由管理",
            "AdminConfig", "项目配置",
            "AdminAuditLogs", "审计日志"
    );

    private final SysRouteMapper routeMapper;
    private final SysRoleRouteMapper roleRouteMapper;
    private final UserRoleService userRoleService;

    @GetMapping
    public ResponseResult<List<SysRoute>> listAccessibleRoutes() {
        CurrentUser currentUser = (CurrentUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<SysRole> roles = userRoleService.getEnabledRolesByUserId(currentUser.id());
        if (roles.stream().anyMatch(role -> "SUPER_ADMIN".equals(role.getCode()))) {
            return ResponseResult.success(allEnabledRoutes());
        }

        List<Long> roleIds = roles.stream().map(SysRole::getId).toList();
        if (roleIds.isEmpty()) {
            return ResponseResult.success(List.of());
        }
        List<Long> routeIds = roleRouteMapper.selectList(new LambdaQueryWrapper<SysRoleRoute>()
                        .in(SysRoleRoute::getRoleId, roleIds))
                .stream()
                .map(SysRoleRoute::getRouteId)
                .distinct()
                .toList();
        if (routeIds.isEmpty()) {
            return ResponseResult.success(List.of());
        }
        return ResponseResult.success(routeMapper.selectList(new LambdaQueryWrapper<SysRoute>()
                .in(SysRoute::getId, routeIds)
                .eq(SysRoute::getStatus, ENABLED_STATUS)
                .orderByAsc(SysRoute::getSortOrder)));
    }

    @GetMapping("/components")
    public ResponseResult<Map<String, String>> listComponentWhitelist() {
        return ResponseResult.success(COMPONENT_WHITELIST);
    }

    @PostMapping
    public ResponseResult<Void> createRoute(@RequestBody SysRoute route) {
        String validationMessage = validateRoute(route);
        if (validationMessage != null) {
            return ResponseResult.fail(validationMessage);
        }
        route.setId(null);
        applyRouteDefaults(route);
        routeMapper.insert(route);
        return ResponseResult.success();
    }

    @PutMapping
    public ResponseResult<Void> updateRoute(@RequestBody SysRoute route) {
        if (route.getId() == null || routeMapper.selectById(route.getId()) == null) {
            return ResponseResult.fail("路由不存在");
        }
        String validationMessage = validateRoute(route);
        if (validationMessage != null) {
            return ResponseResult.fail(validationMessage);
        }
        applyRouteDefaults(route);
        routeMapper.updateById(route);
        return ResponseResult.success();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseResult<Void> deleteRoute(@PathVariable Long id) {
        roleRouteMapper.delete(new LambdaQueryWrapper<SysRoleRoute>().eq(SysRoleRoute::getRouteId, id));
        routeMapper.deleteById(id);
        return ResponseResult.success();
    }

    private List<SysRoute> allEnabledRoutes() {
        return routeMapper.selectList(new LambdaQueryWrapper<SysRoute>()
                .eq(SysRoute::getStatus, ENABLED_STATUS)
                .orderByAsc(SysRoute::getSortOrder));
    }

    private String validateRoute(SysRoute route) {
        if (route.getPath() == null || route.getPath().isBlank()) {
            return "路由路径不能为空";
        }
        if (route.getName() == null || route.getName().isBlank()) {
            return "路由名称不能为空";
        }
        if (route.getTitle() == null || route.getTitle().isBlank()) {
            return "菜单标题不能为空";
        }
        if (!COMPONENT_WHITELIST.containsKey(route.getComponent())) {
            return "组件不在前端白名单中";
        }
        return null;
    }

    private void applyRouteDefaults(SysRoute route) {
        if (route.getParentId() == null) {
            route.setParentId(0L);
        }
        if (route.getSortOrder() == null) {
            route.setSortOrder(100);
        }
        if (route.getVisible() == null) {
            route.setVisible(true);
        }
        if (route.getStatus() == null) {
            route.setStatus(ENABLED_STATUS);
        }
    }
}
