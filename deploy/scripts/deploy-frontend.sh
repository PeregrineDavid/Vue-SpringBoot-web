#!/usr/bin/env bash
# 公共前缀：加载 deploy.env，定位仓库根目录
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
ENV_FILE="${DEPLOY_ENV:-$SCRIPT_DIR/../deploy.env}"

if [ ! -f "$ENV_FILE" ]; then
  echo "缺少配置文件：$ENV_FILE"
  echo "请先 cp deploy/deploy.env.example deploy/deploy.env 并按实际填写"
  exit 1
fi

set -a
# shellcheck disable=SC1090
. "$ENV_FILE"
set +a

# 前端：构建 → 带上降级页 → rsync 到 ECS（--delete 防止旧 chunk 残留）
echo "==> 构建前端"
cd "$ROOT_DIR/frontend"
npm ci --no-audit --no-fund
npm run build

cp "$ROOT_DIR/deploy/static/degraded.html" "$ROOT_DIR/frontend/dist/degraded.html"

echo "==> 同步到 ${ECS_USER}@${ECS_HOST}:$ECS_SITE_DIR"
rsync -az --delete -e "ssh -p ${ECS_SSH_PORT:-22}" \
  "$ROOT_DIR/frontend/dist/" \
  "${ECS_USER}@${ECS_HOST}:$ECS_SITE_DIR/"

echo "前端发布完成"
