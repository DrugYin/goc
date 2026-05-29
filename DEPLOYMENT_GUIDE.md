# GoC Problems 项目部署指南

## 📋 项目概述

GoC Problems 是一个题目管理系统，包含：
- **前端**: Vue.js + Element Plus
- **后端**: Spring Boot + MyBatis Plus
- **数据库**: MySQL 8.0
- **缓存**: Redis 7.x
- **部署**: Docker + Docker Compose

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
MYSQL_USERNAME=goc_user
MYSQL_PASSWORD=goc123456

# Redis配置
REDIS_HOST=redis
REDIS_PORT=6379
REDIS_DATABASE=1
REDIS_PASSWORD=

# 应用配置
SERVER_PORT=8088
BACKEND_PORT=8088
FRONTEND_PORT=80
LOG_LEVEL=INFO
WEB_LOG_LEVEL=WARN
JWT_SECRET=replace-with-a-random-secret-at-least-32-chars
JWT_ACCESS_TOKEN_TTL=PT15M
JWT_REFRESH_TOKEN_TTL=P7D
EOF

# 创建前端环境配置文件
cat > front/.env.production << EOF
# 生产环境配置
NODE_ENV=production
VUE_APP_API_BASE_URL=http://your-server-ip:8088
VUE_APP_TITLE=GoC Problems
VUE_APP_MOCK=false
VUE_APP_LOG_LEVEL=error
EOF

# 前端环境变量说明
# 开发环境：front/.env.development
# 测试环境：front/.env.test  
# 生产环境：front/.env.production
# 本地覆盖：front/.env.local（不提交到版本控制）

# 注意：Docker部署时，前端环境变量通过docker-compose.yml传递
# 无需手动创建front/.env.production文件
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
EOF
```

### 3. 启动服务

```bash
# 启动所有服务（会自动构建前端镜像）
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f backend
docker-compose logs -f frontend

# 重新构建前端（如果修改了环境变量）
docker-compose up -d --build frontend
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
curl http://localhost:8088/api/problem

# 测试前端访问（在浏览器中访问）
# http://your-server-ip
```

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
- **前端应用**: 80 端口（可通过 `FRONTEND_PORT` 修改）
- **后端API**: 8088 端口（可通过 `BACKEND_PORT` 修改）
- **MySQL数据库**: 3306 端口
- **Redis缓存**: 6379 端口

### 默认账号密码
- **MySQL root用户**: root / root123456
- **MySQL应用用户**: goc_user / goc123456
- **Redis**: 无密码

### 访问地址
- **前端界面**: http://your-server-ip
- **后端API**: http://your-server-ip:8088/api
- **API文档**: http://your-server-ip:8088/swagger-ui.html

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
sudo ufw allow 8088   # 后端API

# 启用防火墙
sudo ufw enable

# 查看防火墙状态
sudo ufw status
```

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

# 测试数据库连接
sudo docker-compose exec backend curl -X GET http://localhost:8088/api/problem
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

**文档版本**: 2.0  
**最后更新**: 2025-11-14  
**维护者**: GoC Problems Team
