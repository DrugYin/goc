# GoC Problems 配置指南

## 📋 配置概述

GoC Problems 项目支持通过配置文件和环境变量灵活配置 MySQL、Redis、JWT、CORS、缓存和前端 API 代理等信息。

## 🗂️ 配置文件结构

```
backend/src/main/resources/
├── application.yml              # 主配置文件
├── application-dev.yml          # 开发环境配置
├── application-test.yml         # 测试环境配置
└── application-prod.yml         # 生产环境配置
```

## 🔧 环境配置说明

### 1. 开发环境 (dev)

**配置文件**: `application-dev.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/goc_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      database: 1
```

**使用场景**: 本地开发环境，连接本地MySQL和Redis

### 2. 测试环境 (test)

**配置文件**: `application-test.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://${MYSQL_HOST:localhost}:${MYSQL_PORT:3306}/${MYSQL_DATABASE:goc_test}?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: ${MYSQL_USERNAME:test_user}
    password: ${MYSQL_PASSWORD:test123456}
  data:
    redis:
      host: ${REDIS_HOST:127.0.0.1}
      port: ${REDIS_PORT:6379}
      database: ${REDIS_DATABASE:2}
```

**使用场景**: 测试环境，支持环境变量覆盖

### 3. 生产环境 (prod)

**配置文件**: `application-prod.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://${MYSQL_HOST:mysql}:${MYSQL_PORT:3306}/${MYSQL_DATABASE:goc_db}?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: ${MYSQL_USERNAME:goc_user}
    password: ${MYSQL_PASSWORD:goc123456}
  data:
    redis:
      host: ${REDIS_HOST:redis}
      port: ${REDIS_PORT:6379}
      database: ${REDIS_DATABASE:1}
```

**使用场景**: 生产环境，完全依赖环境变量配置

## 🌍 环境变量配置

### 环境变量优先级

1. **系统环境变量** (最高优先级)
2. **Docker环境变量**
3. **.env文件**
4. **配置文件默认值** (最低优先级)

### 支持的环境变量

#### 数据库配置
```bash
# MySQL连接配置
MYSQL_HOST=mysql              # MySQL主机地址
MYSQL_PORT=3306              # MySQL端口
MYSQL_DATABASE=goc_db         # 数据库名
MYSQL_ROOT_PASSWORD=          # MySQL root密码，使用 compose 管理 MySQL 时必填
MYSQL_USERNAME=goc_user       # 用户名
MYSQL_PASSWORD=goc123456      # 密码
```

#### Redis配置
```bash
# Redis连接配置
REDIS_HOST=redis             # Redis主机地址
REDIS_PORT=6379              # Redis端口
REDIS_DATABASE=1             # Redis数据库编号
REDIS_PASSWORD=              # Redis密码（如果有）
```

#### 应用、安全与缓存配置
```bash
# Spring与端口
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8088
BACKEND_PORT=8088
FRONTEND_PORT=80
TZ=Asia/Shanghai
JAVA_OPTS=-Xmx512m -Xms256m -Duser.timezone=Asia/Shanghai

# JWT：生产环境必须替换 JWT_SECRET
JWT_SECRET=replace-with-a-random-secret-at-least-32-chars
JWT_ACCESS_TOKEN_TTL=PT15M
JWT_REFRESH_TOKEN_TTL=P7D

# CORS：前后端分域部署时填写前端来源，多个来源用英文逗号分隔
CORS_ALLOWED_ORIGINS=http://localhost:8080,http://127.0.0.1:8080

# 缓存：不使用 Redis 时可关闭缓存并禁用 Redis 自动配置
CACHE_ENABLED=true
CACHE_WARMUP_ENABLED=true
SPRING_AUTOCONFIGURE_EXCLUDE=
```

### 当前生产服务器配置摘要

`154.9.228.248` 的生产部署使用 `/opt/goc/current/docker-compose.server.yml` 和同目录 `.env`：

- 前端只发布 HTTP `80`，不配置 SSL 证书，不监听 `443`。
- `VUE_APP_API_BASE_URL=/api`，前端 nginx 将 `/api/*` 转发到后端容器 `backend:8088`。
- 后端容器内部监听 `8088`，生产公网入口只走前端 nginx。
- 后端 JVM 必须固定 `-Duser.timezone=Asia/Shanghai`，否则 `LocalDateTime.now()` 会按 UTC 判断竞赛状态，导致页面显示进行中但提交提示比赛尚未开始。
- MySQL 和 Redis 在服务器上仅绑定 `127.0.0.1`，容器间通过 `goc-network` 访问。
- `MYSQL_DATABASE=goc_db` 必须与 `init.sql` 中的 `CREATE DATABASE` / `USE` 保持一致。
- `.env` 包含真实 `MYSQL_ROOT_PASSWORD`、`MYSQL_PASSWORD`、`JWT_SECRET` 等敏感配置，更新代码时必须保留，不要用本地模板覆盖。
- `init.sql` 只会在 MySQL 数据卷首次创建时自动执行；已有 `mysql_data` volume 不会因脚本变更自动重放。

当前生产环境如果仍使用同源访问 `http://154.9.228.248`，CORS 通常不会参与浏览器请求；只有前后端分域、跨协议或跨端口访问时，才需要把完整来源加入 `CORS_ALLOWED_ORIGINS`。

## 🎨 前端环境变量配置

### 配置文件结构

```
front/
├── .env.development         # 开发环境配置
├── .env.test               # 测试环境配置
├── .env.production         # 生产环境配置
├── .env.example            # 配置示例文件
└── .env.local             # 本地覆盖配置（不提交版本控制）
```

### 环境配置说明

#### 1. 开发环境 (.env.development)

```bash
# 环境标识
NODE_ENV=development

# 前端统一API基础路径
VUE_APP_API_BASE_URL=/api

# 开发服务器代理目标，/api/* 会转发到该后端并移除 /api 前缀
VUE_APP_DEV_PROXY_TARGET=http://localhost:8088

# 应用标题
VUE_APP_TITLE=GoC Problems - 开发环境

# 是否启用Mock数据
VUE_APP_MOCK=false

# 日志级别
VUE_APP_LOG_LEVEL=debug
```

**使用场景**: 本地开发环境，连接本地后端服务

#### 2. 测试环境 (.env.test)

```bash
# 环境标识
NODE_ENV=production

# 后端API基础路径。测试环境若同源部署，保持 /api
VUE_APP_API_BASE_URL=/api

# 应用标题
VUE_APP_TITLE=GoC Problems

# 是否启用Mock数据
VUE_APP_MOCK=false

# 日志级别
VUE_APP_LOG_LEVEL=warn
```

**使用场景**: 测试环境，连接测试服务器

#### 3. 生产环境 (.env.production)

```bash
# 环境标识
NODE_ENV=production

# 后端API基础路径。生产 Docker/nginx 推荐使用同源 /api
VUE_APP_API_BASE_URL=/api

# 应用标题
VUE_APP_TITLE=GoC Problems

# 是否启用Mock数据
VUE_APP_MOCK=false

# 日志级别
VUE_APP_LOG_LEVEL=error
```

**使用场景**: 生产环境，连接生产服务器

### 前端环境变量详解

#### 必需变量

| 变量名 | 说明 | 示例值 |
|--------|------|--------|
| `VUE_APP_API_BASE_URL` | 前端请求的API基础路径 | `/api` |
| `VUE_APP_TITLE` | 应用标题 | `GoC Problems` |

#### 可选变量

| 变量名 | 说明 | 默认值 | 可选值 |
|--------|------|--------|--------|
| `NODE_ENV` | 环境标识 | `development` | `development`, `production` |
| `VUE_APP_DEV_PROXY_TARGET` | 开发服务器代理目标 | `http://localhost:8088` | 任意后端地址 |
| `VUE_APP_MOCK` | 是否启用Mock数据 | `false` | `true`, `false` |
| `VUE_APP_LOG_LEVEL` | 日志级别 | `info` | `debug`, `info`, `warn`, `error` |

### 构建命令

```bash
# 开发环境启动
pnpm run dev
# 或
pnpm run serve

# 生产环境构建
pnpm run build:prod

# 分析构建包大小
pnpm run analyze

# 代码检查
pnpm run lint
```

### 环境变量优先级

1. **.env.local** (最高优先级，不提交版本控制)
2. **环境特定文件** (.env.development, .env.test, .env.production)
3. **.env** (通用配置)
4. **默认值** (最低优先级)

## 🐳 Docker环境变量配置

### Docker Compose配置

在 `docker-compose.yml` 和 `docker-compose.server.yml` 中，前端构建参数通过 `build.args` 传递：

```yaml
frontend:
  build:
    context: ./front
    dockerfile: Dockerfile
    args:
      VUE_APP_API_BASE_URL: ${VUE_APP_API_BASE_URL:-/api}
      VUE_APP_TITLE: ${VUE_APP_TITLE:-GoC Problems}
      VUE_APP_MOCK: ${VUE_APP_MOCK:-false}
      VUE_APP_LOG_LEVEL: ${VUE_APP_LOG_LEVEL:-error}
      NODE_ENV: ${NODE_ENV:-production}
```

### Docker环境变量文件

创建 `.env` 文件配置所有服务：

```bash
# 后端配置
SPRING_PROFILES_ACTIVE=prod
BACKEND_PORT=8088
MYSQL_HOST=mysql
MYSQL_PORT=3306
MYSQL_DATABASE=goc_db
MYSQL_ROOT_PASSWORD=replace-with-a-strong-root-password
MYSQL_USERNAME=goc_user
MYSQL_PASSWORD=goc123456
REDIS_HOST=redis
REDIS_PORT=6379
REDIS_DATABASE=1
JWT_SECRET=replace-with-a-random-secret-at-least-32-chars
JWT_ACCESS_TOKEN_TTL=PT15M
JWT_REFRESH_TOKEN_TTL=P7D
TZ=Asia/Shanghai
JAVA_OPTS=-Xmx512m -Xms256m -Duser.timezone=Asia/Shanghai
CORS_ALLOWED_ORIGINS=http://your-server-ip,https://your-domain.com
CACHE_ENABLED=true
CACHE_WARMUP_ENABLED=true

# 前端配置
FRONTEND_PORT=80
NODE_ENV=production
VUE_APP_API_BASE_URL=/api
VUE_APP_TITLE=GoC Problems
VUE_APP_MOCK=false
VUE_APP_LOG_LEVEL=error
```

### Docker构建流程

1. **读取环境变量**: Docker Compose读取 `.env` 文件
2. **传递构建参数**: 将环境变量作为构建参数传递给前端Dockerfile
3. **生成配置文件**: Dockerfile在构建时创建 `.env.production` 文件
4. **Vue构建**: Vue CLI使用生成的环境变量进行构建

### 部署命令

```bash
# 本地默认配置部署
docker-compose up -d --build

# 当前生产服务器部署
sudo docker compose -f docker-compose.server.yml up -d --build

# 使用自定义环境变量部署
VUE_APP_API_BASE_URL=/api \
VUE_APP_TITLE="My GoC App" \
docker-compose up -d --build

# 重新构建前端（修改环境变量后）
docker-compose up -d --build frontend
```
生产环境同源部署时，前端容器内 nginx 会将 `/api/*` 转发到后端容器 `backend:8088`，并去掉 `/api` 前缀；后端本身仍暴露根路径接口，例如直连后端是 `/problem`，经前端代理访问是 `/api/problem`。

`docker-compose.server.yml` 当前没有挂载证书目录，也没有 `443:443` 端口映射；如需重新启用 HTTPS，必须同时更新 nginx 配置、Compose 端口和证书挂载。

## 🔐 认证与令牌配置

### JWT 配置

```bash
JWT_SECRET=replace-with-a-random-secret-at-least-32-chars
JWT_ACCESS_TOKEN_TTL=PT15M
JWT_REFRESH_TOKEN_TTL=P7D
```

- `JWT_SECRET` 是生产必填项，建议使用 `openssl rand -base64 48` 生成。
- 修改 `JWT_SECRET` 会使所有现有 Access Token 和 Refresh Token 失效。
- `JWT_ACCESS_TOKEN_TTL` 控制访问令牌有效期，默认 15 分钟。
- `JWT_REFRESH_TOKEN_TTL` 控制刷新令牌有效期，默认 7 天。

### 账号改密接口依赖

账号安全页自助修改密码调用 `PUT /auth/password`；通过前端代理访问时为 `PUT /api/auth/password`。请求需要同时携带：

- `Authorization: Bearer <accessToken>`
- 请求体中的当前 `refreshToken`

改密成功后，当前刷新令牌保留，其它未撤销刷新令牌会失效。因此生产环境不要把 `JWT_REFRESH_TOKEN_TTL` 配得过短，否则用户在账号设置页可能更容易遇到刷新令牌过期。

## 🐳 Docker部署配置

### 1. 使用默认配置

```bash
# 直接启动，使用docker-compose.yml中的默认配置
sudo docker-compose up -d
```

### 2. 使用环境变量文件

```bash
# 复制环境变量模板
cp .env.example .env

# 编辑环境变量
vim .env

# 使用环境变量文件启动
sudo docker-compose --env-file .env up -d
```

### 3. 命令行指定环境变量

```bash
# 启动时指定环境变量
MYSQL_HOST=your-mysql-server \
MYSQL_PASSWORD=your-password \
REDIS_HOST=your-redis-server \
sudo docker-compose up -d
```

## 🔗 外部服务连接

### 连接外部MySQL数据库

```bash
# 方法1：修改.env文件
MYSQL_HOST=192.168.1.100
MYSQL_PORT=3306
MYSQL_DATABASE=your_database
MYSQL_USERNAME=your_username
MYSQL_PASSWORD=your_password

# 方法2：命令行指定
MYSQL_HOST=192.168.1.100 MYSQL_PASSWORD=your_password sudo docker-compose up -d
```

### 连接外部Redis

```bash
# 方法1：修改.env文件
REDIS_HOST=192.168.1.101
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# 方法2：命令行指定
REDIS_HOST=192.168.1.101 REDIS_PASSWORD=your_redis_password sudo docker-compose up -d
```

## 📝 配置示例

### 示例1：本地开发环境

```bash
# 设置开发环境
export SPRING_PROFILES_ACTIVE=dev

# 启动应用（使用本地MySQL和Redis）
java -jar target/GoC-Problems-backend-0.1.0.jar
```

### 示例2：Docker生产环境

```bash
# 创建.env文件
cat > .env << EOF
SPRING_PROFILES_ACTIVE=prod
MYSQL_HOST=mysql
MYSQL_PASSWORD=prod_password_123
REDIS_HOST=redis
REDIS_PASSWORD=redis_password_456
EOF

# 启动服务
sudo docker-compose up -d
```

### 示例3：混合部署（外部数据库）

```bash
# 使用外部MySQL，内部Redis
cat > .env << EOF
SPRING_PROFILES_ACTIVE=prod
MYSQL_HOST=external-mysql.company.com
MYSQL_PORT=3306
MYSQL_DATABASE=production_db
MYSQL_USERNAME=app_user
MYSQL_PASSWORD=secure_password_123
REDIS_HOST=redis
EOF

# 启动服务（只启动Redis和应用）
sudo docker-compose up -d redis backend
```

## 🛠️ 配置验证

### 1. 检查配置加载

```bash
# 查看应用启动日志
sudo docker-compose logs backend

# 查看环境变量
sudo docker-compose exec backend env | grep -E "(MYSQL|REDIS|SPRING)"
```

### 2. 测试数据库连接

```bash
# 进入后端容器
sudo docker-compose exec backend bash

# 测试MySQL连接（后端直连）
curl -X GET http://localhost:8088/problem

# 查看Redis连接
curl -X GET http://localhost:8088/cache/health
```

## 🔧 故障排除

### 1. 数据库连接失败

```bash
# 检查网络连接
sudo docker-compose exec backend ping mysql

# 检查MySQL服务状态
sudo docker-compose exec mysql mysql -u root -p -e "SHOW DATABASES;"

# 检查环境变量
sudo docker-compose exec backend env | grep MYSQL
```

### 2. Redis连接失败

```bash
# 检查Redis连接
sudo docker-compose exec backend ping redis

# 测试Redis命令
sudo docker-compose exec redis redis-cli ping

# 检查Redis配置
sudo docker-compose exec backend env | grep REDIS
```

### 3. 配置文件未生效

```bash
# 检查Spring环境
sudo docker-compose exec backend env | grep SPRING_PROFILES_ACTIVE

# 查看配置文件加载日志
sudo docker-compose logs backend | grep -i "active profiles"
```

## 📚 最佳实践

### 1. 安全配置

- **生产环境**：使用强密码，避免使用默认密码
- **环境隔离**：不同环境使用不同的数据库和Redis实例
- **敏感信息**：使用环境变量或密钥管理服务

### 2. 配置管理

- **版本控制**：不要将包含敏感信息的.env文件提交到Git
- **文档记录**：记录各环境的配置差异
- **备份恢复**：定期备份配置文件

### 3. 监控告警

- **连接监控**：监控数据库和Redis连接状态
- **性能监控**：监控连接池使用情况
- **错误告警**：配置连接失败时的告警机制

---

**文档版本**: 1.1
**最后更新**: 2026-06-11
**维护者**: GoC Problems Team
