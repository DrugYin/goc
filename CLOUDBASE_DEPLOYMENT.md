# CloudBase 部署说明

## 推荐架构

- `front/` 部署到 CloudBase 静态网站托管
- `backend/` 部署到 CloudBase 云托管
- 通过 HTTP 访问服务把后端挂到 `/api`
- 前端默认以 `/api` 作为生产环境接口前缀

## 已完成的仓库适配

- 前端请求统一改为通过 `baseURL + /problem` 访问，生产环境默认 `baseURL=/api`
- 前端路由改为 `createWebHashHistory()`，避免静态托管额外配置 history 回退
- 后端 CloudBase 凭据改为读取运行环境变量或 `backend/.env`
- 后端 `Dockerfile` 改成多阶段构建，可直接从源码构建镜像
- 补充 `cloudbaserc.json`，支持用 CloudBase Framework 同时部署前后端

## 部署前准备

1. 复制根目录 `.env.example` 为 `.env`
2. 按实际环境填写以下变量：
- `CLOUDBASE_ENV_ID`
- `MYSQL_HOST`
- `MYSQL_PORT`
- `MYSQL_DATABASE`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `REDIS_HOST`
- `REDIS_PORT`
- `REDIS_DATABASE`
- `REDIS_PASSWORD`
3. 如果后端运行时要主动调用 CloudBase 网关，再补：
- `CLOUDBASE_ACCESS_TOKEN`
- `CLOUDBASE_BASE_URL`（可选）

## 一键部署

安装 CloudBase CLI 后，在项目根目录执行：

```bash
cloudbase framework deploy
```

## 部署结果

- 静态站点会部署到 `CLOUDBASE_FRONTEND_CLOUD_PATH`，默认 `/`
- 后端云托管服务会部署到 `CLOUDBASE_BACKEND_SERVICE_PATH`，默认 `/api`
- 浏览器访问站点时，前端会请求同域名下的 `/api/problem` 等接口

## 本地调试

### 前端

```bash
cd front
pnpm install
pnpm run serve
```

开发环境默认会把 `/api/*` 代理到 `VUE_APP_DEV_PROXY_TARGET`

### 后端

```bash
cd backend
mvn spring-boot:run
```

若需要本地调试 `CloudBaseClient`，可复制 `backend/.env.example` 为 `backend/.env`
