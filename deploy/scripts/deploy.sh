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

# 一键发布：前端 → 后端，任一失败立即停止
echo "部署目标：${ECS_USER}@${ECS_HOST}:$ECS_SITE_DIR （应用在 $APP_HOME）"

"$SCRIPT_DIR/deploy-frontend.sh"
"$SCRIPT_DIR/deploy-backend.sh"

echo
echo "==> 发布完成，请在外网确认："
echo "    首页 http://$ECS_HOST/"
echo "    API  http://$ECS_HOST/api/v1/public/ping"
