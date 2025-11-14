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

创建环境配置文件：

```bash
# 创建后端环境配置文件
cat > backend/.env << EOF
# 数据库配置
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/goc_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
SPRING_DATASOURCE_USERNAME=goc_user
SPRING_DATASOURCE_PASSWORD=goc123456

# Redis配置
SPRING_REDIS_HOST=redis
SPRING_REDIS_PORT=6379

# 应用配置
SERVER_PORT=8088
SPRING_PROFILES_ACTIVE=prod
EOF

# 创建前端环境配置文件
cat > front/.env.production << EOF
VUE_APP_API_BASE_URL=http://your-server-ip:8088/api
VUE_APP_TITLE=GoC Problems
EOF
```

### 3. 构建项目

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

```bash
# 启动所有服务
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
- **前端应用**: 80 端口
- **后端API**: 8088 端口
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

修改 `docker-compose.yml` 中的 Redis 配置：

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
```

#### 4. 内存不足
```bash
# 查看内存使用
free -h

# 清理Docker缓存
sudo docker system prune -a

# 重启Docker服务
sudo systemctl restart docker
```

## 📞 技术支持

如果遇到问题，请检查：
1. 查看服务日志：`sudo docker-compose logs`
2. 检查网络连接：`ping your-server-ip`
3. 验证端口开放：`telnet your-server-ip 80`
4. 查看系统资源：`htop`、`df -h`

---

**文档版本**: 1.0  
**最后更新**: 2025-11-14  
**维护者**: GoC Problems Team