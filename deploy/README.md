# 部署产物（混合拓扑）

对应手册 §11：**ECS 只做入口与静态资源，Spring Boot 与 MySQL 跑在本地，经 WireGuard 回源。**

```text
公网访客 → ECS:80 (Nginx)
                ├─ /            → /var/www/site（前端 dist，本地磁盘直出）
                ├─ /api/*       → 10.77.77.2:8080（经 WireGuard 回源）
                └─ 上游不可达    → /degraded.html（降级页）
本地 Ubuntu → Spring Boot 127.0.0.1:8080 + MySQL 127.0.0.1:3306
```

## 目录

| 文件 | 作用 |
|---|---|
| `nginx/site.conf` | ECS 站点配置（静态 + 回源 + 白名单 + 降级） |
| `nginx/00-rate-limit.conf` | 限流 zone，必须放 `http {}` 上下文 |
| `nginx/snippets/home-upstream.conf` | 回源 upstream 定义 |
| `nginx/snippets/home-proxy.conf` | 回源公共头与超时 |
| `static/degraded.html` | 降级页，发布时自动放进站点根目录 |
| `systemd/app.service` | 本地后端服务单元（Restart=always） |
| `systemd/app.env.example` | 环境变量模板（口令、JWT 密钥） |
| `scripts/deploy.sh` | 一键发布（前端 → 后端） |
| `scripts/deploy-frontend.sh` | 构建并 rsync 静态文件到 ECS |
| `scripts/deploy-backend.sh` | 打包、备份旧 jar、替换、重启、健康检查、失败自动回滚 |
| `scripts/rollback.sh` | 手动回滚到上一个 jar |
| `scripts/healthcheck.sh` | 轮询 `/api/v1/public/ping` |
| `scripts/backup.sh` | mysqldump + 上传目录，rsync 到 ECS，本地保留 7 天 |
| `deploy.env.example` | 部署变量模板 |

## 首次初始化（只做一次）

### ECS 侧

1. 系统与安全组：Ubuntu 24.04；只开 22（限源）、80、51820/udp
2. 安装 Nginx 1.26+（Ubuntu 24.04 源内是 1.24，需加 `nginx.org/packages/ubuntu` 官方源）与 wireguard-tools
3. 放置配置：

```bash
sudo mkdir -p /var/www/site /etc/nginx/snippets
sudo cp nginx/00-rate-limit.conf /etc/nginx/conf.d/00-rate-limit.conf
sudo cp nginx/snippets/*.conf /etc/nginx/snippets/
sudo cp nginx/site.conf /etc/nginx/sites-available/site.conf
sudo ln -sf /etc/nginx/sites-available/site.conf /etc/nginx/sites-enabled/site.conf
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx
```

4. WireGuard：ECS 作 server（`10.77.77.1/24`），本地作 client（`10.77.77.2`，`PersistentKeepalive = 25`）
5. 把 `site.conf` 里的 `10.77.77.0/24` 换成**你实际的管理网段**；`home-upstream.conf` 里的 IP 换成实际的本地隧道地址

### 本地侧

```bash
sudo useradd -r -s /usr/sbin/nologin app
sudo mkdir -p /opt/app && sudo chown app:app /opt/app
cp systemd/app.env.example /opt/app/app.env      # 改成真实口令与密钥
sudo chmod 600 /opt/app/app.env
sudo cp systemd/app.service /etc/systemd/system/app.service
sudo systemctl daemon-reload && sudo systemctl enable --now app
```

`app.env` 里的 `CMS_JWT_SECRET` 至少 32 字节：`openssl rand -base64 48`。

### 配置部署变量

```bash
cp deploy/deploy.env.example deploy/deploy.env
# 填 ECS_HOST / ECS_USER / ECS_SSH_PORT / ECS_SITE_DIR
```

`deploy.env` 含主机信息，**不要提交**（已在 .gitignore 中）。

## 日常发布

```bash
./deploy/scripts/deploy.sh
```

顺序：构建前端 → 带上降级页 → `rsync --delete` 到 ECS → 打包后端 → 备份旧 jar → 替换 → 重启 → 健康检查。**健康检查失败会自动回滚。**

单独发布：

```bash
./deploy/scripts/deploy-frontend.sh
./deploy/scripts/deploy-backend.sh
./deploy/scripts/rollback.sh
```

## 备份

```bash
./deploy/scripts/backup.sh
```

需要在 `deploy.env` 里补 `CMS_DB_USERNAME` / `CMS_DB_PASSWORD`。**每月做一次真实恢复演练**，没恢复过的备份不算备份。

建议加进 crontab（每天 03:00）：

```text
0 3 * * * /home/user/projects/SpringBoot-web/deploy/scripts/backup.sh >> /var/log/cms-backup.log 2>&1
```


## 管理员账号

首次初始化由后端 `cms.bootstrap.admin.enabled=true` 创建；之后改密码用：

```bash
bash deploy/scripts/set-admin.sh            # 交互输入密码
bash deploy/scripts/set-admin.sh ops '新密码'  # 指定用户名与密码
```

要求：密码至少 10 位；脚本直接写 `sys_user` 并绑定 ADMIN 角色，可重复执行（幂等）。
注意它需要 `python3` 的 `bcrypt` 和 `mysql` 客户端在 PATH 里。

## 演示环境的公网开放（当前状态）

为了作业演示，`/admin`、`/api/v1/auth/*`、`/api/v1/admin/*` 已经**临时放开到公网**，
只保留 Nginx 限流（登录 burst=5、管理接口 burst=20）+ 后端 BCrypt + 失败锁定，并给后台页面加了 `X-Robots-Tag: noindex`。
风险：HTTP 明文，口令与 token 都会经过公网。

收回方式：在 `site.conf` 对应 location 里加回

    allow 10.77.77.0/24;
    deny all;

再 `nginx -t && systemctl reload nginx`，并把页脚入口撤掉。

## 注意事项

- **当前仍是 HTTP**：公网段明文，后台入口必须依赖 WireGuard 或来源 IP 白名单，不能对公网开放
- **备案**：ECS 在大陆境内时，仅用 IP 访问也可能属于备案范围，按 §16 核实
- **本机没装 Nginx/Docker**：本机只跑应用与数据库；Nginx 配置是给 ECS 用的
- **nginx.org 的包没有 sites-available**：站点配置直接放 `/etc/nginx/conf.d/site.conf`，并删掉自带的 `default.conf`
- **本地一键装服务**：`sudo bash deploy/scripts/install-local.sh`，会自动适配 java 路径与运行用户
- **SPA 兜底由后端判定**：Nginx 的 `@spa` 会把未命中静态文件的请求转到 `/api/v1/public/spa`，由后端决定 200 还是 404；因此后端必须能读到前端 `dist/index.html`（`CMS_SPA_INDEX` 指向它）
- **`/api/v1/admin/*` 的白名单在入口判**：回源后后端看到的来源都是隧道地址 `10.77.77.1`，别指望后端按公网 IP 拒绝
- 发布后从 ECS 上确认一次：`curl -fsS http://10.77.77.2:8080/api/v1/public/ping`
