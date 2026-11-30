# 多阶段构建：编译前端 PC + 手机 H5 并注入 Nginx 镜像
FROM node:22-alpine AS pc-builder
RUN corepack enable && corepack prepare pnpm@12 --activate
WORKDIR /app/frontend-pc
COPY frontend-pc/package.json frontend-pc/pnpm-workspace.yaml ./
RUN pnpm install
COPY frontend-pc/ ./
RUN pnpm build

FROM node:22-alpine AS mobile-builder
RUN corepack enable && corepack prepare pnpm@12 --activate
WORKDIR /app/frontend-mobile
COPY frontend-mobile/package.json frontend-mobile/pnpm-workspace.yaml ./
RUN pnpm install
COPY frontend-mobile/ ./
RUN pnpm build:h5

FROM nginx:1.27-alpine
COPY --from=pc-builder /app/frontend-pc/dist /usr/share/nginx/html/pc
COPY --from=mobile-builder /app/frontend-mobile/dist/build/h5 /usr/share/nginx/html/mobile
EXPOSE 80
