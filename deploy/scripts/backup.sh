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

# 备份：mysqldump + 上传目录打包 → 同步到 ECS → 本地保留 KEEP_BACKUPS 天
: "${CMS_DB_NAME:=enterprise_cms}"
: "${CMS_DB_HOST:=127.0.0.1}"
: "${CMS_DB_PORT:=3306}"
: "${CMS_DB_USERNAME:?请在 deploy.env 中配置 CMS_DB_USERNAME}"
: "${CMS_DB_PASSWORD:?请在 deploy.env 中配置 CMS_DB_PASSWORD}"
: "${UPLOAD_DIR:=$ROOT_DIR/backend/uploads}"

STAMP="$(date +%Y%m%d-%H%M%S)"
BACKUP_DIR="${BACKUP_LOCAL_DIR:-$ROOT_DIR/backups}"
mkdir -p "$BACKUP_DIR"

DB_FILE="$BACKUP_DIR/db-$STAMP.sql.gz"
echo "==> 导出数据库"
# 口令走环境变量，不出现在进程列表的 -p 参数里
MYSQL_PWD="$CMS_DB_PASSWORD" mysqldump \
  -h "$CMS_DB_HOST" -P "$CMS_DB_PORT" -u "$CMS_DB_USERNAME" \
  --single-transaction --routines --triggers --no-tablespaces \
  "$CMS_DB_NAME" | gzip > "$DB_FILE"

UPLOAD_FILE=""
if [ -d "$UPLOAD_DIR" ]; then
  UPLOAD_FILE="$BACKUP_DIR/uploads-$STAMP.tar.gz"
  echo "==> 打包上传目录"
  tar czf "$UPLOAD_FILE" -C "$(dirname "$UPLOAD_DIR")" "$(basename "$UPLOAD_DIR")"
fi

echo "==> 同步到 ECS $ECS_BACKUP_DIR"
ssh -p "${ECS_SSH_PORT:-22}" "${ECS_USER}@${ECS_HOST}" "mkdir -p $ECS_BACKUP_DIR"
rsync -az -e "ssh -p ${ECS_SSH_PORT:-22}" \
  "$DB_FILE" ${UPLOAD_FILE:+"$UPLOAD_FILE"} \
  "${ECS_USER}@${ECS_HOST}:$ECS_BACKUP_DIR/"

echo "==> 清理 ${KEEP_BACKUPS:-7} 天前的本地备份"
find "$BACKUP_DIR" -name 'db-*.sql.gz' -mtime +"${KEEP_BACKUPS:-7}" -delete
find "$BACKUP_DIR" -name 'uploads-*.tar.gz' -mtime +"${KEEP_BACKUPS:-7}" -delete

echo "备份完成：$DB_FILE"
