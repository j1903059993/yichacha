# 多阶段构建：编译前端 PC + 手机 H5 并注入 Nginx 镜像
FROM node:22-alpine AS pc-builder
ARG NPM_REGISTRY=https://registry.npmmirror.com
RUN npm config set registry ${NPM_REGISTRY} && npm install -g pnpm@12
WORKDIR /app/frontend-pc
COPY frontend-pc/package.json frontend-pc/pnpm-workspace.yaml ./
RUN pnpm config set registry ${NPM_REGISTRY} && pnpm install
COPY frontend-pc/ ./
RUN pnpm build

FROM node:22-alpine AS mobile-builder
ARG NPM_REGISTRY=https://registry.npmmirror.com
RUN npm config set registry ${NPM_REGISTRY} && npm install -g pnpm@12
WORKDIR /app/frontend-mobile
COPY frontend-mobile/package.json frontend-mobile/pnpm-workspace.yaml ./
RUN pnpm config set registry ${NPM_REGISTRY} && pnpm install
COPY frontend-mobile/ ./
RUN pnpm build:h5

FROM nginx:1.27-alpine
COPY --from=pc-builder /app/frontend-pc/dist /usr/share/nginx/html/pc
COPY --from=mobile-builder /app/frontend-mobile/dist/build/h5 /usr/share/nginx/html/mobile
EXPOSE 80
