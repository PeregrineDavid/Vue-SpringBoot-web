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

# 后端健康检查：最多等 30 秒
URL="${BACKEND_HEALTH_URL:-http://127.0.0.1:8080/api/v1/public/ping}"
for i in $(seq 1 30); do
  if curl -fsS --max-time 3 "$URL" > /dev/null 2>&1; then
    echo "健康检查通过（第 $i 次）"
    exit 0
  fi
  sleep 1
done
echo "健康检查失败：$URL"
exit 1
