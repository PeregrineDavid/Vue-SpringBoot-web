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

# 后端：打包 → 备份旧 jar → 替换 → 重启 → 健康检查失败自动回滚
echo "==> 打包后端"
cd "$ROOT_DIR/backend"
mvn -B -q package -DskipTests

JAR="$(ls -1t target/*.jar | head -1)"
if [ -z "$JAR" ]; then
  echo "没有找到构建产物 target/*.jar"
  exit 1
fi

STAMP="$(date +%Y%m%d-%H%M%S)"
if [ -f "$APP_HOME/app.jar" ]; then
  sudo cp "$APP_HOME/app.jar" "$APP_HOME/app.jar.$STAMP.bak"
  echo "已备份旧 jar：app.jar.$STAMP.bak"
fi

sudo install -m 644 "$JAR" "$APP_HOME/app.jar"
sudo systemctl restart "${SERVICE_NAME:-app}"

echo "==> 健康检查"
if ! "$SCRIPT_DIR/healthcheck.sh"; then
  echo "启动失败，自动回滚"
  "$SCRIPT_DIR/rollback.sh"
  exit 1
fi

echo "后端发布完成"
