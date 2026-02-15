# 多阶段构建 - 支持 ARM 和 X86
FROM --platform=$BUILDPLATFORM node:18-alpine AS builder

WORKDIR /app

# 复制package.json并安装依赖
COPY package*.json ./

# 设置npm镜像源（解决国内网络问题）并安装依赖
RUN npm config set registry https://registry.npmmirror.com && \
    npm install --legacy-peer-deps

# 复制源代码并构建
COPY . .
RUN npm run build

# 运行阶段 - 使用nginx
FROM nginx:alpine

# 复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 复制nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
