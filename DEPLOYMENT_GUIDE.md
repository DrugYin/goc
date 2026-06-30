# GoC Problems 项目部署指南

## 📋 项目概述

GoC Problems 是一个题目管理系统，包含：
- **前端**: Vue.js + Element Plus
- **后端**: Spring Boot + MyBatis Plus
- **数据库**: MySQL 8.0
- **缓存**: Redis 7.x
- **部署**: Docker + Docker Compose

## 🧭 当前生产服务器约定

当前生产服务器 `154.9.228.248` 使用单机 Docker Compose 部署：

- **部署目录**: `/opt/goc/current`
- **备份目录**: `/opt/goc-backups`
- **Compose 文件**: `docker-compose.server.yml`
- **公开入口**: 仅开放 HTTP `80`，前端 nginx 提供静态资源并代理 `/api/*`
- **内部服务**: 后端容器监听 `8088`，MySQL/Redis 仅绑定 `127.0.0.1`
- **数据库名**: `goc_db`，`init.sql` 也创建并使用 `goc_db`
- **证书状态**: 当前不部署 SSL 证书，不监听 `443`

生产更新时必须保留服务器现有 `.env` 和 `logs/`。`.env` 内包含服务器真实密钥和数据库密码，不应被本地文件覆盖。

如果以后重新启用 HTTPS，需要同时恢复 nginx `listen 443 ssl`、证书挂载、Compose `443:443` 端口映射和防火墙规则；仅上传证书文件不会自动启用 HTTPS。

## 🛠️ 环境要求

### 服务器要求
- **操作系统**: Ubuntu 20.04 LTS 或更高版本
- **内存**: 至少 2GB RAM
- **存储**: 至少 10GB 可用空间
- **网络**: 可访问互联网

### 软件版本
- **Docker**: 20.10+
- **Docker Compose**: 2.0+
- **Java**: JDK 21
- **Node.js**: 18.x
- **MySQL**: 8.0
- **Redis**: 7.x

## 📥 环境安装步骤

### 1. 系统更新和基础工具安装

```bash
# 更新系统包
sudo apt update && sudo apt upgrade -y

# 安装基础工具
sudo apt install -y curl wget git vim htop net-tools
```

### 2. 安装 Docker

```bash
# 卸载旧版本
sudo apt remove docker docker-engine docker.io containerd runc

# 安装依赖
sudo apt install -y apt-transport-https ca-certificates curl gnupg lsb-release

# 添加Docker官方GPG密钥
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

# 添加Docker仓库
echo "deb [arch=amd64 signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装Docker
sudo apt update
sudo apt install -y docker-ce docker-ce-cli containerd.io

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker

# 将当前用户添加到docker组（避免每次使用sudo）
sudo usermod -aG docker $USER

# 重新登录或执行以下命令生效
newgrp docker

# 验证安装
docker --version
```

### 3. 安装 Docker Compose

```bash
# 下载Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.20.2/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose

# 添加执行权限
sudo chmod +x /usr/local/bin/docker-compose

# 创建符号链接
sudo ln -s /usr/local/bin/docker-compose /usr/bin/docker-compose

# 验证安装
docker-compose --version
```

### 4. 安装 Java 21（可选，用于本地开发）

```bash
# 安装OpenJDK 21
sudo apt install -y openjdk-21-jdk

# 验证安装
java -version
javac -version

# 设置JAVA_HOME环境变量
echo 'export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc
source ~/.bashrc
```

### 5. 安装 Node.js 和 pnpm（可选，用于本地开发）

```bash
# 安装Node.js 18
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt-get install -y nodejs

# 安装pnpm
sudo npm install -g pnpm

# 验证安装
node --version
npm --version
pnpm --version
```

## 📦 项目部署步骤

### 1. 获取项目代码

```bash
# 克隆项目（如果使用Git）
git clone <your-repository-url>
cd goc

# 或者上传项目文件到服务器
# 确保项目结构如下：
# goc/
# ├── backend/
# ├── front/
# ├── docker-compose.yml
# ├── docker-compose.server.yml
# ├── init.sql
# └── DEPLOYMENT_GUIDE.md
```

### 2. 配置环境变量

#### 方法1：使用环境变量文件（推荐）

```bash
# 复制环境变量模板
cp .env.example .env

# 编辑环境变量文件
vim .env

# 或者创建自定义环境变量文件
cat > .env << EOF
# Spring环境配置
SPRING_PROFILES_ACTIVE=prod

# 数据库配置
MYSQL_HOST=mysql
MYSQL_PORT=3306
MYSQL_DATABASE=goc_db
MYSQL_ROOT_PASSWORD=replace-with-a-strong-root-password
MYSQL_USERNAME=goc_user
MYSQL_PASSWORD=goc123456

# Redis配置
REDIS_HOST=redis
REDIS_PORT=6379
REDIS_DATABASE=1
REDIS_PASSWORD=
CACHE_ENABLED=true
CACHE_WARMUP_ENABLED=true

# 应用配置
SERVER_PORT=8088
BACKEND_PORT=8088
FRONTEND_PORT=80
LOG_LEVEL=INFO
WEB_LOG_LEVEL=WARN
TZ=Asia/Shanghai
JAVA_OPTS=-Xmx512m -Xms256m -Duser.timezone=Asia/Shanghai
CORS_ALLOWED_ORIGINS=http://your-server-ip,https://your-domain.com
JWT_SECRET=replace-with-a-random-secret-at-least-32-chars
JWT_ACCESS_TOKEN_TTL=PT15M
JWT_REFRESH_TOKEN_TTL=P7D
EOF

# 创建前端环境配置文件
cat > front/.env.production << EOF
# 生产环境配置
NODE_ENV=production
VUE_APP_API_BASE_URL=/api
VUE_APP_TITLE=GoC Problems
VUE_APP_MOCK=false
VUE_APP_LOG_LEVEL=error
EOF

# 前端环境变量说明
# 开发环境：front/.env.development
# 测试环境：front/.env.test  
# 生产环境：front/.env.production
# 本地覆盖：front/.env.local（不提交到版本控制）

# 注意：Docker部署时，前端环境变量通过 docker-compose*.yml 传递
# 无需手动创建front/.env.production文件。生产推荐保持 VUE_APP_API_BASE_URL=/api，
# 由前端 nginx 将 /api/* 代理到后端容器 8088 端口。
```

#### 方法2：连接外部数据库

```bash
# 如果使用外部MySQL和Redis，修改.env文件
cat > .env << EOF
SPRING_PROFILES_ACTIVE=prod

# 外部MySQL配置
MYSQL_HOST=your-mysql-server-ip
MYSQL_PORT=3306
MYSQL_DATABASE=your_database
MYSQL_ROOT_PASSWORD=your_root_password_if_managed_by_compose
MYSQL_USERNAME=your_username
MYSQL_PASSWORD=your_password

# 外部Redis配置
REDIS_HOST=your-redis-server-ip
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# 应用配置
SERVER_PORT=8088
BACKEND_PORT=8088
FRONTEND_PORT=80
TZ=Asia/Shanghai
JAVA_OPTS=-Xmx512m -Xms256m -Duser.timezone=Asia/Shanghai
EOF
```

### 3. 启动服务

```bash
# 本地默认部署：启动所有服务（会自动构建前端镜像）
docker-compose up -d --build

# 当前生产服务器：使用专用 Compose 文件
sudo docker compose -f docker-compose.server.yml up -d --build

# 查看服务状态
sudo docker compose -f docker-compose.server.yml ps

# 查看日志
sudo docker compose -f docker-compose.server.yml logs -f

# 查看特定服务日志
sudo docker compose -f docker-compose.server.yml logs -f backend
sudo docker compose -f docker-compose.server.yml logs -f frontend

# 重新构建前端（如果修改了环境变量）
sudo docker compose -f docker-compose.server.yml up -d --build frontend
```

### 3.1 更新当前生产服务器

从本地工作区更新 `154.9.228.248` 时，推荐流程如下。示例假设 SSH 别名为 `goc-server`，远端部署目录为 `/opt/goc/current`。

```bash
# 1. 部署前先在本地跑必要验证
cd backend && ./mvnw test
cd ../front && pnpm run build:prod

# 2. 备份服务器当前版本
ssh goc-server "sudo mkdir -p /opt/goc-backups && sudo tar -czf /opt/goc-backups/goc-current-$(date +%Y%m%d-%H%M%S).tar.gz -C /opt/goc current"

# 3. 打包上传当前代码，排除本地构建产物、依赖和日志
tar --exclude='.git' --exclude='backend/target' --exclude='backend/logs' --exclude='front/node_modules' --exclude='front/dist' --exclude='logs' -czf /tmp/goc-deploy.tar.gz .
scp /tmp/goc-deploy.tar.gz goc-server:/tmp/goc-deploy.tar.gz

# 4. 远端解包并覆盖代码，但保留 .env 和 logs/
ssh goc-server "rm -rf /tmp/goc-new && mkdir -p /tmp/goc-new && tar -xzf /tmp/goc-deploy.tar.gz -C /tmp/goc-new && sudo rsync -a --delete --exclude='.env' --exclude='logs' /tmp/goc-new/ /opt/goc/current/ && rm -rf /tmp/goc-new /tmp/goc-deploy.tar.gz"

# 5. 重新构建并启动
ssh goc-server "cd /opt/goc/current && sudo docker compose -f docker-compose.server.yml up -d --build"
```

更新后至少验证：

```bash
ssh goc-server "cd /opt/goc/current && sudo docker compose -f docker-compose.server.yml ps"
curl -I http://154.9.228.248/
curl "http://154.9.228.248/api/problem?page=1&pageSize=10"
curl http://154.9.228.248/api/contests

# 当前生产环境不应监听 HTTPS/443
curl -k --connect-timeout 5 https://154.9.228.248/
```

### 4. 构建项目（可选，用于本地开发）

#### 构建后端
```bash
cd backend

# 使用Maven构建
mvn clean package -DskipTests

# 验证构建
ls -la target/GoC-Problems-backend-0.1.0.jar
cd ..
```

#### 构建前端
```bash
cd front

# 安装依赖
pnpm install

# 构建生产版本
pnpm run build

# 验证构建
ls -la dist/
cd ..
```

### 4. 使用 Docker Compose 部署

#### 方法1：使用默认配置

```bash
# 启动所有服务（使用docker-compose.yml中的默认配置）
sudo docker-compose up -d

# 查看服务状态
sudo docker-compose ps

# 查看服务日志
sudo docker-compose logs -f

# 或者查看单个服务日志
sudo docker-compose logs backend
sudo docker-compose logs frontend
sudo docker-compose logs mysql
sudo docker-compose logs redis
```

#### 方法2：使用环境变量文件

```bash
# 使用.env文件启动
sudo docker-compose --env-file .env up -d

# 查看环境变量加载情况
sudo docker-compose exec backend env | grep -E "(MYSQL|REDIS|SPRING)"
```

#### 方法3：命令行指定环境变量

```bash
# 启动时指定环境变量
MYSQL_HOST=your-mysql-server \
MYSQL_PASSWORD=your-password \
REDIS_HOST=your-redis-server \
sudo docker-compose up -d
```

#### 方法4：仅启动特定服务（使用外部数据库）

```bash
# 如果使用外部数据库，只启动Redis和应用
sudo docker-compose up -d redis backend

# 或者只启动应用（所有服务都使用外部）
sudo docker-compose up -d backend frontend
```

### 5. 验证部署

```bash
# 检查容器运行状态
sudo docker ps

# 检查网络连接
sudo docker network ls

# 测试后端API
curl http://localhost:8088/problem

# 测试前端 nginx API 代理
curl http://localhost/api/problem

# 测试缓存健康状态（若 CACHE_ENABLED=false，返回 DISABLED 也属于预期）
curl http://localhost/api/cache/health

# 测试前端访问（在浏览器中访问）
# http://your-server-ip
```

当前生产服务器使用 HTTP-only，浏览器访问地址为 `http://154.9.228.248/`。如果浏览器缓存了旧的 `https://154.9.228.248/`，需要手动改回 `http://` 或清理该站点缓存。

## 🔧 服务管理命令

### 常用 Docker Compose 命令

```bash
# 启动服务
sudo docker-compose up -d

# 停止服务
sudo docker-compose down

# 重启服务
sudo docker-compose restart

# 查看服务状态
sudo docker-compose ps

# 查看服务日志
sudo docker-compose logs -f

# 重新构建并启动
sudo docker-compose up -d --build

# 停止并删除所有数据（谨慎使用）
sudo docker-compose down -v
```

### 单个服务管理

```bash
# 重启特定服务
sudo docker-compose restart backend

# 查看特定服务日志
sudo docker-compose logs backend

# 进入容器内部
sudo docker-compose exec backend bash
sudo docker-compose exec mysql mysql -u root -p
sudo docker-compose exec redis redis-cli
```

## 📊 服务访问信息

### 默认端口配置
- **前端应用**: 80 端口，生产公网入口
- **后端API**: 8088 端口，生产环境经前端 nginx `/api` 代理访问，不直接暴露公网
- **MySQL数据库**: 3306 端口，`docker-compose.server.yml` 中仅绑定 `127.0.0.1`
- **Redis缓存**: 6379 端口，`docker-compose.server.yml` 中仅绑定 `127.0.0.1`

### 默认账号密码
- **MySQL root用户**: root / root123456
- **MySQL应用用户**: goc_user / goc123456
- **Redis**: 无密码

### 访问地址
- **前端界面**: http://your-server-ip
- **前端同源API**: http://your-server-ip/api（推荐，nginx 会转发到后端）
- **后端直连API**: http://your-server-ip:8088（仅在明确暴露后端端口时使用）
- **常用验证接口**: `/api/problem`、`/api/cache/health`
- **当前生产环境**: http://154.9.228.248，未启用 HTTPS

### 时区要求

后端竞赛状态判断、提交时间和排行榜时间都基于 `LocalDateTime`。生产环境必须同时设置：

```bash
TZ=Asia/Shanghai
JAVA_OPTS=-Xmx512m -Xms256m -Duser.timezone=Asia/Shanghai
```

如果后端容器按 UTC 运行，会出现页面按北京时间显示竞赛“进行中”，但提交接口按 UTC 判断为“比赛尚未开始”的问题；排行榜提交时间也会比实际时间少 8 小时。修复时区后，已有错误提交记录需要按实际情况一次性加 8 小时校正。

### 环境配置说明
- **开发环境**: 使用 `application-dev.yml`，连接本地MySQL/Redis
- **测试环境**: 使用 `application-test.yml`，支持环境变量覆盖
- **生产环境**: 使用 `application-prod.yml`，完全依赖环境变量配置

### 配置文件优先级
1. **系统环境变量** (最高优先级)
2. **Docker环境变量**
3. **.env文件**
4. **配置文件默认值** (最低优先级)

## 🔒 安全配置

### 1. 修改默认密码

```bash
# 进入MySQL容器
sudo docker-compose exec mysql mysql -u root -p

# 修改root密码
ALTER USER 'root'@'%' IDENTIFIED BY 'YourNewStrongPassword123!';

# 修改应用用户密码
ALTER USER 'goc_user'@'%' IDENTIFIED BY 'YourNewAppPassword456!';

# 退出
EXIT;
```

### 2. 配置 Redis 密码

#### 方法1：修改docker-compose.yml

```yaml
redis:
  image: redis:7-alpine
  container_name: goc-redis
  command: redis-server --requirepass YourRedisPassword789!
  ports:
    - "6379:6379"
  volumes:
    - redis_data:/data
  networks:
    - goc-network
```

#### 方法2：使用环境变量（推荐）

```bash
# 在.env文件中配置
REDIS_PASSWORD=YourRedisPassword789!

# 修改docker-compose.yml中的Redis服务
redis:
  image: redis:7-alpine
  container_name: goc-redis
  command: redis-server --requirepass ${REDIS_PASSWORD:}
  ports:
    - "6379:6379"
  volumes:
    - redis_data:/data
  networks:
    - goc-network
```

### 3. 防火墙配置

```bash
# 安装ufw防火墙
sudo apt install ufw

# 配置防火墙规则
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow ssh
sudo ufw allow 80    # 前端
# 当前生产环境不开放 443；后端 8088、MySQL、Redis 仅供容器网络或本机访问，不建议放行公网

# 启用防火墙
sudo ufw enable

# 查看防火墙状态
sudo ufw status
```

### 4. JWT 与账号安全

```bash
# 生产环境必须设置强随机 JWT_SECRET，至少 32 个字符
JWT_SECRET=$(openssl rand -base64 48)

# Access Token 默认 15 分钟，Refresh Token 默认 7 天
JWT_ACCESS_TOKEN_TTL=PT15M
JWT_REFRESH_TOKEN_TTL=P7D
```

- `JWT_SECRET` 变更后，已有访问令牌和刷新令牌都会失效，用户需要重新登录。
- 账号安全页的自助修改密码接口为 `PUT /api/auth/password`，需要有效 Access Token 和当前 Refresh Token。
- 用户修改密码成功后，当前 Refresh Token 保留，其它未撤销 Refresh Token 会失效；请确保生产环境 `JWT_REFRESH_TOKEN_TTL` 满足实际登录保持需求。
- 若前端与后端分域部署，必须在 `CORS_ALLOWED_ORIGINS` 中加入前端域名；同源 `/api` 部署通常不需要额外跨域配置。

## 📈 监控和维护

### 1. 查看资源使用情况

```bash
# 查看容器资源使用
sudo docker stats

# 查看系统资源
htop

# 查看磁盘使用
df -h

# 查看内存使用
free -h
```

### 2. 日志管理

```bash
# 查看最近日志
sudo docker-compose logs --tail=100

# 实时查看日志
sudo docker-compose logs -f

# 清理旧日志
sudo docker-compose logs --tail=0
```

### 3. 数据备份

#### MySQL 数据备份
```bash
# 创建备份目录
mkdir -p /backup/mysql

# 备份数据库
sudo docker-compose exec mysql mysqldump -u root -p goc_db > /backup/mysql/goc_db_$(date +%Y%m%d).sql

# 恢复数据库
sudo docker-compose exec -T mysql mysql -u root -p goc_db < /backup/mysql/goc_db_20231114.sql
```

#### Redis 数据备份
```bash
# 创建备份目录
mkdir -p /backup/redis

# 备份Redis数据
sudo docker-compose exec redis redis-cli SAVE
sudo docker cp goc-redis:/data/dump.rdb /backup/redis/dump_$(date +%Y%m%d).rdb
```

## 🚨 故障排除

### 常见问题及解决方案

#### 1. 端口冲突
```bash
# 检查端口占用
sudo netstat -tulpn | grep :80
sudo netstat -tulpn | grep :8088

# 停止占用端口的进程
sudo kill -9 <PID>

# 或者修改.env文件中的端口配置
BACKEND_PORT=8089
FRONTEND_PORT=8080
```

#### 2. 容器启动失败
```bash
# 查看详细错误信息
sudo docker-compose logs

# 重新构建镜像
sudo docker-compose build --no-cache

# 强制重启
sudo docker-compose down
sudo docker-compose up -d
```

#### 3. 数据库连接问题
```bash
# 检查MySQL服务
sudo docker-compose exec mysql mysql -u root -p -e "SHOW DATABASES;"

# 检查网络连接
sudo docker-compose exec backend ping mysql

# 检查环境变量配置
sudo docker-compose exec backend env | grep MYSQL

# 测试数据库连接（后端容器内直连后端根路径）
sudo docker-compose exec backend curl -X GET http://localhost:8088/problem
```

#### 4. Redis连接问题
```bash
# 检查Redis服务
sudo docker-compose exec redis redis-cli ping

# 检查网络连接
sudo docker-compose exec backend ping redis

# 检查Redis环境变量
sudo docker-compose exec backend env | grep REDIS

# 测试Redis连接
sudo docker-compose exec redis redis-cli -h redis -p 6379 ping
```

#### 5. 配置文件未生效
```bash
# 检查Spring环境
sudo docker-compose exec backend env | grep SPRING_PROFILES_ACTIVE

# 查看配置文件加载日志
sudo docker-compose logs backend | grep -i "active profiles"

# 检查环境变量加载
sudo docker-compose exec backend env | grep -E "(MYSQL|REDIS|SPRING)"
```

#### 6. 内存不足
```bash
# 查看内存使用
free -h

# 清理Docker缓存
sudo docker system prune -a

# 重启Docker服务
sudo systemctl restart docker
```

#### 7. 外部服务连接失败
```bash
# 检查外部服务连通性
ping your-mysql-server-ip
telnet your-mysql-server-ip 3306

# 检查防火墙设置
sudo ufw status

# 查看网络路由
sudo docker network ls
sudo docker network inspect goc_goc-network
```

## 📞 技术支持

### 配置相关文档
- **配置指南**: 查看 `CONFIGURATION_GUIDE.md` 了解详细的配置说明
- **环境变量模板**: 参考 `.env.example` 文件
- **多环境配置**: 了解 dev/test/prod 环境配置差异

### 故障排查步骤
1. **查看服务日志**: `sudo docker-compose logs`
2. **检查网络连接**: `ping your-server-ip`
3. **验证端口开放**: `telnet your-server-ip 80`
4. **查看系统资源**: `htop`、`df -h`
5. **检查环境变量**: `sudo docker-compose exec backend env`
6. **验证配置加载**: `sudo docker-compose logs backend | grep -i "active profiles"`

### 常用调试命令
```bash
# 查看所有环境变量
sudo docker-compose exec backend env

# 进入容器调试
sudo docker-compose exec backend bash

# 查看网络配置
sudo docker network ls
sudo docker network inspect goc_goc-network

# 查看容器状态
sudo docker ps -a
```

---

**文档版本**: 2.1
**最后更新**: 2026-06-11
**维护者**: GoC Problems Team
