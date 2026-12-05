# 企业官网与内容管理平台

课程项目：一个前后端分离的企业官网 + 后台内容管理系统。前台 8 个页面、后台文章/产品/分类/留言/统计五个模块，全部走真实 API。

![首页截图](docs/reports/home-1440.png)

## 技术栈

| 层 | 选型 |
|---|---|
| 前端 | Vue 3.5.45 · TypeScript 6.0.3 · Vite 8.3.7 · Vue Router 4 · Pinia 3 · Element Plus 2.14.8（仅后台）· ECharts 6.1.0 |
| 后端 | Java 21 · Spring Boot 4.1.2 · Spring Security 7 + JJWT · MyBatis-Plus 3.5.18（Boot4 Starter） |
| 数据 | MySQL 8.4 · Flyway |
| 测试 | JUnit 5 · MockMvc · Vitest · Playwright |
| 部署 | Nginx 1.26+（ECS 入口）· systemd（本地应用）· WireGuard 回源 |

版本全部精确锁定，详见 `docs/` 与 `pom.xml` / `package.json`。

## 目录

```text
SpringBoot-web/
├─ frontend/            前端（Vue 3 + TS + Vite）
├─ backend/             后端（Spring Boot 4.1.2）
├─ deploy/              部署产物（Nginx / systemd / 发布与备份脚本）
├─ docs/                ER 图、质量门禁报告、测试报告、截图
├─ AI-work/WorkBuddy/   AI 协作交接记录（每轮改动的原因与验证结果）
└─ handbook/            开发手册、AI 协作规则、路线图
```

## 本地启动

前置：JDK 21、Maven 3.9+、Node 24、MySQL 8.4（本机开发库在 `127.0.0.1:3307`）。

```bash
# 1) 数据库（首次）
cd backend && mvn flyway:migrate -Dflyway.password=<口令>

# 2) 后端（需要三个环境变量）
export CMS_DB_PASSWORD=<口令>
export CMS_JWT_SECRET=<至少32字节>
export CMS_ADMIN_PASSWORD=<首次初始化管理员用>
java -jar target/cms-backend-0.1.0.jar --spring.profiles.active=dev --cms.bootstrap.admin.enabled=true

# 3) 前端
cd frontend && npm ci && npm run dev     # http://localhost:5173
```

后台入口：`/admin/login`。管理员账号由 `cms.bootstrap.admin.enabled=true` 时的 `CMS_ADMIN_USERNAME` / `CMS_ADMIN_PASSWORD` 创建，**SQL 里没有默认账号密码**。

## 测试

```bash
cd backend  && mvn test            # 35 个用例
cd frontend && npm run test:unit   # 10 个用例
cd frontend && npm run test:e2e    # 8 条 E2E（需先启动前后端并设置 E2E_ADMIN_PASSWORD）
```

质量门禁实测：Lighthouse **Performance 93 / Accessibility 100 / SEO 100**，核心接口 P95 120ms（20 并发）。完整数据见 `docs/质量门禁报告.md`。

## 部署

见 `deploy/README.md`。当前采用**混合拓扑**：ECS 只跑 Nginx 与前端静态文件，Spring Boot 与 MySQL 在本地，经 WireGuard 回源。

## 当前限制（务必先读）

- **当前只提供 HTTP + 公网 IP**，没有域名与 HTTPS。前台数据全部虚构；后台入口必须经 WireGuard 或来源 IP 白名单访问，不能对公网开放（`deploy/nginx/site.conf` 为演示态，后台临时放开，生产部署前请恢复 `allow 10.77.77.0/24; deny all;`）
- 留言功能虽然实现了同意留痕与限流，但**不要用于收集真实个人信息**
- 图片未上传，页面用几何占位块；媒体上传属 P1
- 访问统计只按天聚合，跨天 UV 不去重

## 文档

| 文档 | 位置 |
|---|---|
| 项目开发手册 | `handbook/01_项目开发手册_v1.4_混合拓扑.md` |
| AI 协作规则 | `handbook/02_AI协作规则.md` |
| 未来路线图 | `handbook/03_未来路线图.md` |
| 数据库设计 / ER 图 | `docs/README.md`、`docs/er-diagram.png` |
| 质量门禁报告 | `docs/质量门禁报告.md` |
| 各轮交接记录 | `AI-work/WorkBuddy/` |