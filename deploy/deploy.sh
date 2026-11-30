#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEPLOY_DIR="${ROOT_DIR}/deploy"
ENV_FILE="${DEPLOY_DIR}/.env"

if ! command -v docker >/dev/null 2>&1; then
  echo "[错误] 未检测到 docker，请先安装 Docker 与 Docker Compose 插件。"
  exit 1
fi

if [ ! -f "${ENV_FILE}" ]; then
  cp "${DEPLOY_DIR}/.env.example" "${ENV_FILE}"
  # 若 80 端口已被现有网站/宝塔占用，自动切换默认预览端口为 8088
  if ss -tln 2>/dev/null | grep -q ':80 '; then
    sed -i 's/^HTTP_PORT=.*/HTTP_PORT=8088/' "${ENV_FILE}"
    echo "[提示] 检测到 80 端口已被占用，已自动将 HTTP_PORT 设为 8088（可随时修改 deploy/.env）。"
  fi
  echo "[提示] 已生成 ${ENV_FILE}，上线正式使用前请修改里面的数据库密码与 JWT_SECRET。"
fi

PORT=$(grep -E '^HTTP_PORT=' "${ENV_FILE}" | cut -d'=' -f2 | tr -d '\r')
PORT=${PORT:-80}

echo ">>> 开始构建并启动衣查查全套服务（MySQL + Redis + Backend + Nginx）..."
cd "${ROOT_DIR}"
docker compose --env-file "${ENV_FILE}" -f "${DEPLOY_DIR}/docker-compose.prod.yml" up -d --build

echo ""
echo "=================================================="
echo " 衣查查部署完成！请确认云服务器安全组已放行端口：${PORT}"
echo " 手机 H5 查价端：  http://<你的服务器IP>:${PORT}/"
echo " 总后台 / 商户PC： http://<你的服务器IP>:${PORT}/pc/"
echo " 演示账号："
echo "   平台超管：admin / admin123"
echo "   商户老板：demo_boss / 123456"
echo "   商户店员：demo_staff / 123456"
echo "=================================================="
