# GoC 项目代理文档

## 1. 文档目的

本文档给进入仓库的代理或协作者做快速上手用，内容基于当前工作区代码、配置文件和已暂存变更整理而成。开始修改前，优先以真实源码为准，不要只依赖历史文档。

## 2. 项目概览

- 项目是一个前后端分离的题目管理系统。
- 前端位于 `front/`，技术栈是 Vue 3 + Vue Router + Element Plus + Axios。
- 后端位于 `backend/`，技术栈是 Spring Boot 3.5 + MyBatis Plus + Redis + MySQL。
- 根目录提供 `docker-compose.yml`、`init.sql`、环境变量模板和部署说明。
- 数据核心表是 `sys_problem`，初始化脚本在 `init.sql`。

## 3. 目录速览

- `backend/src/main/java/com/creative/backend/BackendApplication.java`：Spring Boot 启动入口。
- `backend/src/main/java/com/creative/backend/config/`：缓存、跨域、线程池、参数校验、MyBatis Plus 配置。
- `backend/src/main/java/com/creative/backend/controller/CacheController.java`：当前工作树中唯一仍存在的控制器，提供缓存管理接口。
- `backend/src/main/java/com/creative/backend/service/`：缓存服务接口与实现。
- `backend/src/main/java/com/creative/backend/utils/RedisUtil.java`：Redis 常用操作封装。
- `backend/src/main/java/com/creative/backend/client/CloudBaseClient.java`：腾讯云开发 HTTP 客户端，当前为新引入代码。
- `backend/src/main/resources/`：Spring 多环境配置和日志配置。
- `front/src/views/home/HomeIndex.vue`：当前唯一业务页面，题目列表与随机跳题入口。
- `front/src/api/problem.js`：题目相关接口封装。
- `front/src/utils/request.js`：Axios 请求封装，统一错误提示与响应处理。
- `front/src/router/index.js`：当前只有 `/home` 路由。

## 4. 当前真实功能状态

- 前端当前只实现了一个题目列表页，支持：
- 按关键字搜索。
- 按难度多选筛选。
- 分页查看。
- 随机跳题。
- 前端依赖以下后端接口：
- `GET /api/problem`
- `GET /api/problem/getUrl/{id}`
- `GET /api/problem/random`
- 当前工作树中的后端题目模块已被暂存删除，包含：
- `controller/problem/*`
- `domain/SysProblem.java`
- `mapper/SysProblemMapper.java`
- `service/SysProblemService.java`
- `service/impl/SysProblemServiceImpl.java`
- `resources/mapper/SysProblemMapper.xml`
- 这意味着当前仓库处于“前端仍依赖题目接口，但后端题目实现正在被移除或重构”的中间态。
- 当前后端仍可确认存在并可用的接口是缓存管理接口：
- `GET /cache/stats`
- `GET /cache/keys`
- `GET /cache/key/{key}`
- `GET /cache/exists/{key}`
- `GET /cache/expire/{key}`
- `GET /cache/health`
- `POST /cache/key/{key}`
- `POST /cache/warmup`
- `PUT /cache/expire/{key}`
- `DELETE /cache/key/{key}`
- `DELETE /cache/pattern`
- `DELETE /cache/all`

## 5. 数据与响应约定

- 后端统一响应模型是 `ResponseResult<T>`。
- 成功场景一般返回：
- `code`
- `message`
- `data`
- 分页结果使用 `PageResult<T>`，字段为：
- `total`
- `data`
- 前端当前按 `res.data.data` 和 `res.data.total` 读取分页数据，因为 Axios 封装返回的是最外层 `ResponseResult`。
- 题目表 `sys_problem` 关键字段：
- `custom_id`
- `title`
- `url`
- `difficulty`
- `status`

## 6. 后端开发约定

- 新增接口时，优先沿用 `ResponseResult`、`PageQuery`、`PageResult`。
- 需要分页时，优先沿用 MyBatis Plus 的 `Page` 与现有分页风格。
- 需要参数校验时，优先用 Jakarta Validation，项目已启用 `MethodValidationPostProcessor`。
- 涉及缓存时，优先复用：
- `@Cache`
- `@CacheEvict`
- `CacheService`
- `RedisUtil`
- 当前 `CacheWarmupServiceImpl` 仅保留空实现，如需预热能力，需要先补业务数据来源。
- `CacheAspect` 的 key 实际由 `类名:方法名:参数` 构成，注解里的 `value` 目前更多是语义用途，不会直接参与最终 key 组装。

## 7. 前端开发约定

- API 调用优先放在 `front/src/api/`，不要把请求直接散落到页面里。
- HTTP 能力统一走 `front/src/utils/request.js`。
- UI 组件优先复用 Element Plus。
- 页面主入口是 `front/src/views/home/HomeIndex.vue`。
- 路由目前使用 `createMemoryHistory()`，这是当前代码真实状态；如果要做正常浏览器路由，需要评估是否应改为 `createWebHistory()`。
- 当前首页没有独立状态管理，页面状态由 `reactive` 和 `ref` 直接维护。

## 8. 运行与构建

- 后端开发启动：
- `cd backend`
- `mvn spring-boot:run`
- 后端测试：
- `cd backend`
- `mvn test`
- 前端开发启动：
- `cd front`
- `pnpm install`
- `pnpm run serve`
- 前端生产构建：
- `cd front`
- `pnpm run build`
- 容器化部署：
- 根目录执行 `docker-compose up -d --build`

## 9. 当前风险与注意事项

- `backend/src/main/java/com/creative/backend/client/.env` 和 `CloudBaseClient.java` 中存在云开发环境 ID 与访问令牌，属于敏感信息，不应继续硬编码或提交。
- `BackendApplicationTests` 不是纯单元测试，当前会直接请求云函数 `searchStudents`，运行测试依赖真实外部网络与凭据。
- `backend/pom.xml` 中声明 `java.version=21`，但 `maven-compiler-plugin` 的 `source/target` 仍是 `9`，存在构建配置不一致风险。
- `CacheWarmupServiceImpl` 目前为空实现，缓存预热接口已暴露，但业务预热逻辑未完成。
- 当前工作区存在用户未提交改动和已暂存删除，任何进一步开发前都要先确认目标是“继续删除题目模块”还是“恢复并迁移题目模块”。

## 10. 进入任务前建议检查

- 先看 `git status`，确认是否已有用户改动。
- 先确认本次任务是否涉及题目模块，因为它正处于删除/重构中间态。
- 若改后端接口，同步检查前端 `front/src/api/problem.js` 与 `HomeIndex.vue` 是否需要调整。
- 若改缓存逻辑，同时检查 `CacheController`、`CacheServiceImpl`、`CacheAspect` 与 `RedisUtil`。
- 若改部署或环境变量，同时检查根目录 `.env.example`、`docker-compose.yml`、`backend/src/main/resources/*.yml` 与 `front/.env.*`。

## 11. 推荐的修改策略

- 小改动优先在现有结构内完成，不要无故引入新的分层。
- 新增后端业务时，优先遵循 `controller -> service -> mapper/domain` 的现有分层。
- 新增前端页面时，优先放到 `views`，接口放 `api`，公共逻辑放 `utils` 或 `config`。
- 如果要继续推进云开发接入，优先先做凭据外置，再做业务接线。
- 如果要恢复题目业务链路，优先先确认是否需要撤销当前已暂存删除的题目模块。
