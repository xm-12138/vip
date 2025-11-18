# 使用 Node 镜像构建 H5 静态资源（依据 uni-app 构建 H5）
FROM node:18-alpine AS builder
WORKDIR /app
COPY package.json pnpm-lock.yaml ./
RUN npm install -g pnpm && pnpm install --frozen-lockfile
COPY . .
# 假设项目构建 H5 的命令是 npm run build:h5，请根据实际脚本修改
RUN pnpm run build:h5

FROM nginx:stable-alpine
COPY --from=builder /app/dist/build/h5 /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
