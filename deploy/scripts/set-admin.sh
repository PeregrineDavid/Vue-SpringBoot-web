#!/usr/bin/env bash
# 创建或重置管理员账号（直接写库，BCrypt cost=10，与后端一致）
# 用法：bash deploy/scripts/set-admin.sh [用户名] [密码]
#      不给密码时交互输入
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="${DEPLOY_ENV:-$SCRIPT_DIR/../deploy.env}"
if [ ! -f "$ENV_FILE" ]; then
  echo "缺少 $ENV_FILE"; exit 1
fi
set -a; . "$ENV_FILE"; set +a

: "${CMS_DB_NAME:=enterprise_cms}"
: "${CMS_DB_HOST:=127.0.0.1}"
: "${CMS_DB_PORT:=3307}"
: "${CMS_DB_USERNAME:?deploy.env 里需要 CMS_DB_USERNAME}"
: "${CMS_DB_PASSWORD:?deploy.env 里需要 CMS_DB_PASSWORD}"

USERNAME="${1:-admin}"
PASSWORD="${2:-}"

if ! printf '%s' "$USERNAME" | grep -Eq '^[A-Za-z0-9._-]{3,64}$'; then
  echo "用户名只能包含字母、数字、点、下划线、连字符，长度 3-64"; exit 1
fi

if [ -z "$PASSWORD" ]; then
  read -r -s -p "输入新密码（至少 10 位）: " PASSWORD; echo
fi
if [ "${#PASSWORD}" -lt 10 ]; then
  echo "密码至少 10 位"; exit 1
fi

HASH="$(python3 -c 'import bcrypt,sys; print(bcrypt.hashpw(sys.argv[1].encode(), bcrypt.gensalt(rounds=10)).decode())' "$PASSWORD")"

MYSQL="${MYSQL_BIN:-mysql}"
export MYSQL_PWD="$CMS_DB_PASSWORD"

"$MYSQL" -h "$CMS_DB_HOST" -P "$CMS_DB_PORT" -u "$CMS_DB_USERNAME" "$CMS_DB_NAME" <<SQL
INSERT INTO sys_user (username, password_hash, nickname, status)
VALUES ('$USERNAME', '$HASH', '管理员', 'enabled') AS new
ON DUPLICATE KEY UPDATE password_hash = new.password_hash, status = 'enabled', deleted = 0;

INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT id, (SELECT id FROM sys_role WHERE role_code = 'ADMIN') FROM sys_user WHERE username = '$USERNAME';
SQL

"$MYSQL" -h "$CMS_DB_HOST" -P "$CMS_DB_PORT" -u "$CMS_DB_USERNAME" -N -B "$CMS_DB_NAME" \
  -e "SELECT CONCAT('账号 ', username, ' 已就绪，角色数 ', (SELECT COUNT(*) FROM sys_user_role ur JOIN sys_user u ON u.id=ur.user_id WHERE u.username='$USERNAME')) FROM sys_user WHERE username='$USERNAME';"
