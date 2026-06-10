# GoC 项目代理文档

## 1. 文档目的

本文档给进入仓库的代理或协作者做快速上手用，内容基于当前工作区源码、配置文件和数据库初始化脚本整理。开始修改前，仍要以真实源码和 `git status` 为准，不要只依赖本文档。

## 2. 项目概览

- 项目是一个前后端分离的题目练习、竞赛和管理系统。
- 前端位于 `front/`，技术栈是 Vue 3 + Vue Router + Element Plus + Axios。
- 后端位于 `backend/`，技术栈是 Spring Boot 3.5.7 + Spring Security + JWT + MyBatis Plus + Redis + MySQL。
- 根目录提供 `docker-compose.yml`、`docker-compose.server.yml`、`.env.example`、`init.sql`、配置说明和部署说明。
- 数据库初始化脚本 `init.sql` 当前包含题目、成绩、竞赛、用户、角色、路由、配置和审计日志相关表。

## 3. 目录速览

- `backend/src/main/java/com/creative/backend/BackendApplication.java`：Spring Boot 启动入口。
- `backend/src/main/java/com/creative/backend/config/`：缓存、跨域、线程池、参数校验、MyBatis Plus、Spring Security 配置。
- `backend/src/main/java/com/creative/backend/controller/`：后端接口入口，包含缓存、认证、题目、竞赛和后台管理控制器。
- `backend/src/main/java/com/creative/backend/domain/`：MyBatis Plus 实体，覆盖 `sys_*` 业务表。
- `backend/src/main/java/com/creative/backend/mapper/`：MyBatis Plus Mapper，题目模块另有 XML Mapper。
- `backend/src/main/java/com/creative/backend/service/` 与 `service/impl/`：业务服务接口与实现。
- `backend/src/main/java/com/creative/backend/security/`：JWT、认证过滤器、当前用户模型、密码策略和安全工具。
- `backend/src/main/java/com/creative/backend/pojo/`：统一响应和分页模型。
- `backend/src/main/resources/`：多环境 Spring 配置、日志配置和 Mapper XML。
- `backend/src/test/`：认证、竞赛、题目代理、题目成绩、JWT、密码策略等测试。
- `front/src/router/index.js`：前端路由入口，使用 `createWebHashHistory()`。
- `front/src/api/`：认证、题目、竞赛和后台管理接口封装。
- `front/src/views/`：首页、题库、练习、竞赛、排名、登录注册、个人资料、后台管理和错误页。
- `front/src/utils/`：请求封装、认证状态、竞赛会话、题目列表状态、首页和排名数据处理、分数解析等工具。
- `front/src/composables/useScorePolling.js`：练习页分数轮询与保存逻辑。

## 4. 当前真实功能状态

- 前端当前包含：
- 首页 `HomeIndex.vue`，展示题目和竞赛入口。
- 题库列表 `ProblemList.vue`，支持查询、筛选和跳转练习。
- 练习页 `ProblemPractice.vue`，通过题目代理地址加载题目并保存练习成绩。
- 排名页 `RankingPage.vue`，展示题目成绩排行。
- 竞赛列表、竞赛详情和竞赛练习页。
- 登录、注册、个人资料页。
- 后台管理页，覆盖仪表盘、用户、角色、路由、配置、审计日志和竞赛管理。
- 后端当前包含：
- 认证模块：注册、登录、刷新令牌、退出、当前用户和资料更新。
- 题目模块：题目分页、题目 URL、随机题、排名、代理查看、远程代理、成绩保存和最近成绩。
- 竞赛模块：竞赛列表、详情、题目、报名/加入、竞赛账号登录、提交、提交记录和竞赛排名。
- 后台管理模块：用户、角色、路由、系统配置、审计日志、竞赛和竞赛账号管理。
- 缓存模块：缓存统计、查询、写入、删除、过期时间、预热和健康检查。

## 5. 主要后端接口

- 认证接口：
- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh`
- `POST /auth/logout`
- `GET /auth/me`
- `PUT /auth/profile`
- 题目接口：
- `GET /problem`
- `GET /problem/getUrl/{id}`
- `GET /problem/random`
- `GET /problem/ranking`
- `GET /problem/proxy/view/{id}`
- `GET /problem/proxy/remote/**`
- `POST /problem/score`
- `GET /problem/score/latest/{id}`
- 竞赛接口：
- `GET /contests`
- `GET /contests/{id}`
- `GET /contests/{id}/problems`
- `POST /contests/{id}/join`
- `POST /contests/{id}/account-login`
- `POST /contests/{id}/submissions`
- `GET /contests/{id}/submissions/latest/{problemId}`
- `GET /contests/{id}/submissions`
- `GET /contests/{id}/ranking`
- 后台接口：
- `/admin/users`
- `/admin/roles`
- `/admin/routes`
- `/admin/configs`
- `/admin/audit-logs`
- `/admin/contests`
- 缓存接口：
- `/cache/stats`
- `/cache/keys`
- `/cache/key/{key}`
- `/cache/exists/{key}`
- `/cache/expire/{key}`
- `/cache/health`
- `/cache/warmup`
- `/cache/pattern`
- `/cache/all`

## 6. 数据与响应约定

- 后端统一响应模型是 `ResponseResult<T>`，字段为：
- `code`
- `message`
- `data`
- 成功码来自 `GlobalErrorCodeEnum.SUCCESS`，前端 Axios 封装会在 `code === 200` 或 `success` 为真时返回响应体。
- 分页结果使用 `PageResult<T>`，字段为：
- `total`
- `data`
- 分页入参继承 `PageQuery`，字段为：
- `page`，默认 `1`，最小 `1`。
- `pageSize`，默认 `10`，范围 `1` 到 `100`。
- 前端请求封装 `front/src/utils/request.js` 会直接返回后端最外层 `ResponseResult`，页面通常读取 `res.data` 或分页场景的 `res.data.data`、`res.data.total`。

## 7. 数据库表

- `sys_problem`：题目基础信息。
- `sys_problem_score`：用户题目练习成绩。
- `sys_contest`：竞赛基础信息。
- `sys_contest_problem`：竞赛题目关联。
- `sys_contest_account`：竞赛专用账号。
- `sys_contest_participant`：竞赛参与记录。
- `sys_contest_submission`：竞赛提交与成绩。
- `sys_user`：系统用户。
- `sys_role`：角色。
- `sys_user_role`：用户角色关联。
- `sys_route`：后台路由/菜单。
- `sys_role_route`：角色路由权限。
- `sys_refresh_token`：刷新令牌。
- `sys_config`：系统配置。
- `sys_audit_log`：审计日志。

## 8. 认证与权限

- 后端使用 Spring Security + JWT，访问令牌默认 TTL 是 `PT15M`，刷新令牌默认 TTL 是 `P7D`。
- `POST /auth/login`、`POST /auth/register`、`POST /auth/refresh`、`POST /auth/logout` 放行。
- `GET /problem` 和 `/problem/**` 的 GET 题目访问放行。
- `POST /problem/score` 和 `GET /problem/score/latest/**` 需要登录。
- `/auth/**` 除放行接口外需要登录。
- `/admin/**` 需要 `ADMIN_ACCESS` 权限。
- 前端登录态由 `front/src/utils/auth.js` 维护，访问令牌、刷新令牌和当前用户保存在 `localStorage`。
- 前端请求拦截器会自动添加 `Authorization: Bearer <token>`，401 时尝试用刷新令牌续期。

## 9. 后端开发约定

- 新增接口时，优先沿用 `ResponseResult`、`PageQuery`、`PageResult`。
- 需要分页时，优先沿用 MyBatis Plus 的 `Page` 与现有分页风格。
- 参数校验优先用 Jakarta Validation，项目已启用 `MethodValidationPostProcessor`。
- 业务异常优先使用现有 `BusinessException`、`ServerException`、`GlobalExceptionHandler` 和错误码枚举。
- 涉及登录用户时，优先复用 `JwtAuthenticationFilter`、`SecurityUtils` 和 `CurrentUser`。
- 涉及审计时，优先复用 `AuditLogService` 和 `AuditAction`。
- 涉及缓存时，优先复用：
- `@Cache`
- `@CacheEvict`
- `CacheService`
- `RedisUtil`
- 缓存可通过 `cache.enabled=false` 关闭，关闭后使用 `NoOpCacheServiceImpl` 和 `NoOpCacheWarmupServiceImpl`，避免 Redis 未配置导致启动失败。
- 当前 `CacheWarmupServiceImpl` 的预热方法仍为空实现，如需真实预热能力，需要先补业务数据来源。
- `CacheAspect` 的 key 由 `类名:方法名:SpEL结果或参数` 构成；`CacheEvict.value()` 在清空所有条目时会作为模式前缀使用。

## 10. 前端开发约定

- API 调用优先放在 `front/src/api/`，不要把请求直接散落到页面里。
- HTTP 能力统一走 `front/src/utils/request.js`。
- 登录态和角色判断优先复用 `front/src/utils/auth.js`。
- 竞赛账号会话优先复用 `front/src/utils/contestAuth.js`，竞赛提交接口需要时传 `X-GoC-Contest-Token`。
- UI 组件优先复用 Element Plus 和 `@element-plus/icons-vue`。
- 页面路由统一维护在 `front/src/router/index.js`。
- 路由当前使用 `createWebHashHistory()`，优先适配静态网站托管。
- 需要新增后台页面时，优先接入 `AdminLayout.vue` 的子路由和现有后台接口风格。
- 练习页分数解析优先复用 `scoreParser.js` 和 `useScorePolling.js`。

## 11. 运行与构建

- 后端开发启动：
- `cd backend`
- `mvn spring-boot:run`
- 后端测试：
- `cd backend`
- `mvn test`
- 前端依赖安装：
- `cd front`
- `pnpm install`
- 前端开发启动：
- `cd front`
- `pnpm run serve`
- 或：
- `pnpm run dev`
- 前端生产构建：
- `cd front`
- `pnpm run build`
- 生产模式构建：
- `pnpm run build:prod`
- 前端开发服务参数测试：
- `pnpm run test:dev-server`
- 容器化部署：
- 根目录执行 `docker-compose up -d --build`

## 12. 配置与环境

- 后端默认端口是 `8088`，可通过 `SERVER_PORT` 覆盖。
- 后端默认激活 `dev` profile，可通过 `SPRING_PROFILES_ACTIVE` 覆盖。
- 开发环境默认 MySQL 地址是 `localhost:3306/goc`，用户名 `root`，密码 `123456`。
- 生产环境 MySQL、Redis、JWT 和缓存配置优先通过环境变量覆盖，参考 `.env.example`、`application-prod.yml` 和部署文档。
- 前端默认 API 基础路径是 `/api`。
- 前端开发代理目标默认是 `http://localhost:8088`，可通过 `VUE_APP_DEV_PROXY_TARGET` 覆盖。

## 13. 当前风险与注意事项

- `init.sql` 中题目初始化数据仍是注释示例；空库启动后可能没有题目数据，需要按业务导入。
- `CacheWarmupServiceImpl` 目前为空实现，缓存预热接口已暴露但不会真正加载业务数据。
- `POST /problem/score` 与最近成绩接口需要登录；调试练习页保存成绩时要确认前端已携带有效 JWT。
- 竞赛提交、提交记录和排名在部分场景依赖 `X-GoC-Contest-Token`，前后端联调时要确认竞赛会话状态。
- 后台接口依赖 `ADMIN_ACCESS` 权限，普通登录用户访问会返回 403。
- 代理题目相关逻辑集中在 `ProblemProxyService`、`ProblemProxyTargetResolver` 和 `ProblemProxyUrlRewriter`，修改时要同步跑对应测试。

## 14. 进入任务前建议检查

- 先看 `git status`，确认是否已有用户改动。
- 若改后端接口，同步检查前端 `front/src/api/` 与对应页面是否需要调整。
- 若改认证或权限，同时检查 `SecurityConfig`、`JwtAuthenticationFilter`、`AuthServiceImpl`、`front/src/utils/request.js` 和 `front/src/router/index.js`。
- 若改题目练习链路，同时检查 `ProblemController`、`SysProblemServiceImpl`、`ProblemScoreServiceImpl`、题目代理服务、`ProblemPractice.vue`、`scoreParser.js` 和 `useScorePolling.js`。
- 若改竞赛链路，同时检查 `ContestController`、`ContestServiceImpl`、`contestApis` 和 `contestAuth.js`。
- 若改后台管理，同时检查 `controller/admin/`、`adminApis`、`AdminLayout.vue` 和相关子页面。
- 若改缓存逻辑，同时检查 `CacheController`、`CacheServiceImpl`、`NoOpCacheServiceImpl`、`CacheAspect` 与 `RedisUtil`。
- 若改部署或环境变量，同时检查根目录 `.env.example`、`docker-compose*.yml`、`backend/src/main/resources/*.yml` 与前端环境配置。

## 15. 推荐的修改策略

- 小改动优先在现有结构内完成，不要无故引入新的分层。
- 新增后端业务时，优先遵循 `controller -> service -> mapper/domain` 的现有分层。
- 新增前端页面时，优先放到 `views`，接口放 `api`，公共逻辑放 `utils` 或 `composables`。
- 新增数据库表或字段时，同步更新 `init.sql`、`backend/src/test/resources/schema-test.sql`、实体、Mapper、测试和本文档。
- 涉及用户态、权限、成绩或竞赛提交的变更，优先补或更新对应后端测试。
