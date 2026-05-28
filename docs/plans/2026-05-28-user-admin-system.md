# 用户系统与后台管理页实施计划

## Summary

- 在现有 Vue 3 + Element Plus + Spring Boot/MyBatis Plus 项目中加入用户系统、JWT 双 Token 登录、公开注册、后台管理页、角色管理、动态菜单/路由权限、项目运行配置和关键操作审计。
- `/home` 题目列表保持公开访问；登录后默认仍进入题目列表。管理员通过前端菜单进入 `/admin` 后台。
- 后台接口采用后端强校验：只有拥有后台访问角色的用户可访问；前端动态菜单只负责体验和页面可见性，不作为唯一安全边界。
- 实施时从 `dev` 新建 `codex/user-admin-system` 分支，保留当前未提交的 `.gitignore` 改动，不混入本功能提交；完成后按项目规范合并回 `dev`。

## Key Changes

### 后端鉴权与数据模型

- 新增 Spring Security 6 配置，使用 `SecurityFilterChain`：
  - 放行：`GET /problem`、`GET /problem/random`、`GET /problem/getUrl/{id}`、`POST /auth/login`、`POST /auth/register`、`POST /auth/refresh`
  - 登录用户：`GET /auth/me`、`POST /auth/logout`
  - 后台接口：`/admin/**` 需要至少一个启用角色具备 `admin_access=1`
- 使用 JWT 双 Token：
  - Access Token：15 分钟，前端通过 `Authorization: Bearer <token>` 携带
  - Refresh Token：7 天，数据库保存哈希，支持刷新和登出失效
- 密码规则：8-64 位，至少包含字母和数字；后端使用 BCrypt 存储。
- `init.sql` 新增初始化数据：
  - 默认账号：`admin / ChangeMe123`
  - 初次登录返回 `forcePasswordChange=true`
  - 默认角色：`SUPER_ADMIN`、`USER`
- 新增表：
  - `sys_user`：用户名、密码哈希、昵称、邮箱、状态、是否强制改密、创建/更新时间
  - `sys_role`：角色编码、名称、描述、`admin_access`、是否系统角色、状态
  - `sys_user_role`：用户角色关系
  - `sys_route`：后台菜单/路由配置，包含路径、组件 key、图标、排序、可见状态
  - `sys_role_route`：角色可访问路由关系
  - `sys_refresh_token`：刷新 token 哈希、用户、过期时间、撤销状态
  - `sys_config`：安全白名单项目配置
  - `sys_audit_log`：登录、用户删除/启停、角色变更、配置修改等关键操作

### 后端接口

- 认证接口：
  - `POST /auth/register`
  - `POST /auth/login`
  - `POST /auth/refresh`
  - `POST /auth/logout`
  - `GET /auth/me`
  - `PUT /auth/password`
- 后台用户管理：
  - 用户分页搜索、启停、删除、重置密码、分配角色
  - 删除保护：禁止删除自己，禁止删除最后一个启用的 `SUPER_ADMIN` 用户，删除前端二次确认，后端强校验
- 后台角色管理：
  - 可新增自定义角色
  - 可修改名称、描述、后台访问权限、路由授权
  - 禁止删除或破坏核心系统角色 `SUPER_ADMIN`、`USER`
- 后台路由管理：
  - 菜单与权限动态化
  - 后台可配置菜单名、路径、图标、排序、角色授权
  - 前端组件只能从内置组件白名单选择，避免任意组件路径配置
- 项目配置：
  - 立即生效，存数据库，不改 yml/env
  - v1 白名单：是否开放注册、默认注册角色、站点标题、站点公告、默认分页大小、缓存预热开关

### 前端页面与路由

- 新增页面：
  - `/login` 登录
  - `/register` 注册
  - `/403` 无权限
  - `/admin` 后台布局
  - 后台首页、用户管理、角色管理、路由管理、项目配置、审计日志
- 路由策略：
  - 保持 `createWebHashHistory()`
  - 公开路由：`/home`、`/login`、`/register`
  - 后台路由从 `/admin/routes` 获取并动态生成菜单
  - Vue Router 使用 `meta.requiresAuth` 和角色/路由权限守卫
- 请求封装：
  - Axios 自动携带 Access Token
  - 401 时尝试刷新 token；刷新失败则清理登录态并跳转登录页
  - 403 跳转 `/403`
- UI 方向：
  - 继续使用 Element Plus
  - 后台采用安静、密集、运维型布局：左侧菜单、顶部用户区、主工作区表格/表单
  - 避免营销式首页和装饰性布局，优先扫描、批量操作和确认反馈

## Test Plan

- 后端：
  - 注册成功、重复用户名、弱密码、关闭注册配置
  - 登录成功、错误密码、禁用用户、初次登录强制改密
  - Access Token 过期后 Refresh Token 刷新成功/失败
  - 普通用户访问 `/admin/**` 返回 403
  - 自定义管理员角色可访问已授权后台路由
  - 禁止删除自己、禁止删除最后一个启用 `SUPER_ADMIN`
  - 配置修改立即影响注册开关、默认角色、分页默认值
  - 审计日志记录关键操作
- 前端：
  - 未登录可访问 `/home`，访问 `/admin` 跳转登录
  - 登录后默认进入 `/home`
  - 普通用户不显示后台菜单，强行访问后台显示 403
  - 管理员菜单由后端路由配置渲染
  - Token 自动刷新成功时用户无感，刷新失败时回登录页
- 验证命令：
  - 后端使用 JDK 21 执行 `mvnw.cmd test`
  - 前端执行 `pnpm run build`
  - 额外执行关键字扫描确认无未预期外部云平台残留

## Assumptions

- 初始管理员用户名固定为 `admin`，初始密码固定为 `ChangeMe123`，首次登录必须修改密码。
- Access Token 默认 15 分钟，Refresh Token 默认 7 天。
- 自定义角色通过 `admin_access` 决定是否能进入后台接口；`SUPER_ADMIN` 拥有所有后台路由和管理权限。
- 动态路由只动态菜单、路径、图标、排序和角色授权；实际页面组件必须来自前端内置组件白名单。
- 用户删除采用物理删除用户及其关联数据，并在审计日志保存目标用户快照；核心保护规则由后端强制执行。
