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

# 回滚：恢复最近一次备份的 jar 并重启
BACKUP="$(ls -1t "$APP_HOME"/app.jar.*.bak 2>/dev/null | head -1 || true)"
if [ -z "$BACKUP" ]; then
  echo "没有可用的备份（$APP_HOME/app.jar.*.bak）"
  exit 1
fi

echo "==> 回滚到 $BACKUP"
sudo install -m 644 "$BACKUP" "$APP_HOME/app.jar"
sudo systemctl restart "${SERVICE_NAME:-app}"

if "$SCRIPT_DIR/healthcheck.sh"; then
  echo "回滚完成"
else
  echo "回滚后仍不健康，请查 journalctl -u ${SERVICE_NAME:-app} -n 200"
  exit 1
fi
