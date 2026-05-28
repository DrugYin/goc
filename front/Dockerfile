# 构建阶段
FROM node:18-alpine as build-stage

# 定义构建参数
ARG VUE_APP_API_BASE_URL
ARG VUE_APP_TITLE
ARG VUE_APP_MOCK
ARG VUE_APP_LOG_LEVEL
ARG NODE_ENV

# 设置工作目录
WORKDIR /app

# 复制package文件
COPY package*.json ./
COPY pnpm-lock.yaml ./

# 安装pnpm
RUN npm install -g pnpm

# 安装依赖
RUN pnpm install

# 复制源代码和环境变量文件
COPY . .

# 创建构建时的环境变量文件
RUN echo "VUE_APP_API_BASE_URL=${VUE_APP_API_BASE_URL}" >> .env.production && \
    echo "VUE_APP_TITLE=${VUE_APP_TITLE}" >> .env.production && \
    echo "VUE_APP_MOCK=${VUE_APP_MOCK}" >> .env.production && \
    echo "VUE_APP_LOG_LEVEL=${VUE_APP_LOG_LEVEL}" >> .env.production && \
    echo "NODE_ENV=${NODE_ENV}" >> .env.production

# 构建应用
RUN pnpm run build

# 生产阶段
FROM nginx:alpine as production-stage

# 复制构建好的文件到nginx目录
COPY --from=build-stage /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/nginx.conf
COPY locations.conf /etc/nginx/conf.d/locations.conf

# 暴露端口
EXPOSE 80

# 启动nginx
CMD ["nginx", "-g", "daemon off;"]