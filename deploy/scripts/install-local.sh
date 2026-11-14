#!/usr/bin/env bash
# 本地 Ubuntu 侧：安装并启动 Spring Boot systemd 服务
# 用法：sudo bash deploy/scripts/install-local.sh
set -euo pipefail

if [ "$(id -u)" -ne 0 ]; then
  echo "请用 sudo 运行：sudo bash deploy/scripts/install-local.sh"
  exit 1
fi

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
APP_HOME=/opt/app
APP_USER=app
ENV_SRC=/home/user/.local/state/cms-app.env

echo "==> 准备运行用户与目录"
id -u "$APP_USER" >/dev/null 2>&1 || useradd -r -s /usr/sbin/nologin "$APP_USER"
install -d -o "$APP_USER" -g "$APP_USER" -m 755 "$APP_HOME"

echo "==> 安装 jar"
JAR="$(ls -1t "$ROOT_DIR"/backend/target/*.jar | head -1)"
install -m 644 "$JAR" "$APP_HOME/app.jar"

echo "==> 部署前端静态文件到 $APP_HOME/site"
rm -rf "$APP_HOME/site"
install -d -o "$APP_USER" -g "$APP_USER" -m 755 "$APP_HOME/site"
cp -r "$ROOT_DIR"/frontend/dist/. "$APP_HOME/site/"
chown -R "$APP_USER:$APP_USER" "$APP_HOME/site"

echo "==> 写入环境变量"
if [ ! -f "$ROOT_DIR/deploy/deploy.env" ]; then :; fi
if [ -f "$ENV_SRC" ]; then
  install -m 600 -o root -g root "$ENV_SRC" "$APP_HOME/app.env"
else
  echo "缺少 $ENV_SRC，请先生成"; exit 1
fi
# SPA 入口改到 /opt/app/site，避免 app 用户读不到 /home/user
sed -i "s#^CMS_SPA_INDEX=.*#CMS_SPA_INDEX=$APP_HOME/site/index.html#" "$APP_HOME/app.env"

echo "==> 安装 systemd 单元"
# 本机 JDK 在用户目录、/home/user 又是 750，所以服务以调用者身份运行，
# 并把 ExecStart 的 java 换成实际路径（普通服务器上可直接用模板原值）
JAVA_BIN="$(command -v java || true)"
[ -z "$JAVA_BIN" ] && JAVA_BIN=/home/user/tool/java/bin/java
RUN_USER="${SUDO_USER:-user}"
sed -e "s#^User=.*#User=$RUN_USER#" -e "s#/usr/bin/java#$JAVA_BIN#" \
  "$ROOT_DIR/deploy/systemd/app.service" > /etc/systemd/system/app.service
chmod 644 /etc/systemd/system/app.service
grep -E '^(User|ExecStart)=' /etc/systemd/system/app.service
systemctl daemon-reload
systemctl enable app

echo "==> 停掉手工启动的实例（如果有）"
pkill -f 'cms-backend-0.1.0.jar' 2>/dev/null || true
sleep 2

echo "==> 启动服务"
systemctl restart app
for i in $(seq 1 20); do
  if curl -fsS --max-time 3 http://127.0.0.1:8080/api/v1/public/ping >/dev/null 2>&1; then
    echo "服务已就绪（第 ${i} 次探测）"
    systemctl --no-pager status app | head -6
    exit 0
  fi
  sleep 1
done

echo "启动失败，最近日志："
journalctl -u app -n 40 --no-pager
exit 1
