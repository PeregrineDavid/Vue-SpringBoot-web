# 数据库设计（T3）

## 文件

| 文件 | 说明 |
|---|---|
| `er-diagram.png` | ER 图，交付用（13 张表） |
| `er-diagram.mmd` | Mermaid 源文件，改结构后重渲染 |
| `../backend/src/main/resources/db/migration/V1__init_schema.sql` | 建表脚本，Flyway 唯一来源 |

## 统一规范（手册 §6.1）

- 引擎 InnoDB、字符集 `utf8mb4`、排序规则 `utf8mb4_0900_ai_ci`
- 主键 `BIGINT UNSIGNED AUTO_INCREMENT`，不使用 UUID 业务主键
- 时间字段用 `DATETIME`；应用与 JDBC 按 UTC 读写，展示层转 `Asia/Shanghai`
- 业务实体表带 `created_at` / `updated_at` / `deleted`；关系表只有联合主键
- 状态字段用 `VARCHAR(16)` 存枚举字符串（`draft`/`published`/`offline`），不用魔法数字
- **不建数据库级外键**，关系由应用层 + 事务 + 索引保证；删除分类、删除用户等边界必须在 Service 层测试
- `slug` 唯一索引；逻辑删除后 slug 不复用

## 表清单

认证：`sys_user` `sys_role` `sys_permission` `sys_user_role` `sys_role_permission`
内容：`article_category` `article` `product_category` `product`
互动：`contact_message` `media_file`
统计（P1）：`visit_event`（追加写，90 天清理）`visit_daily`（日聚合，看板只读此表）

## 执行迁移

    export JAVA_HOME=/home/user/tool/java
    export PATH=/home/user/tool/java/bin:/home/user/tool/maven/bin:$PATH
    cd backend
    mvn flyway:migrate -Dflyway.password=<cms_app 口令>

默认连 `127.0.0.1:3307/enterprise_cms`（开发库）。要迁到别的库：

    mvn flyway:migrate -Dflyway.url=jdbc:mysql://host:3306/db -Dflyway.user=xx -Dflyway.password=yy

应用启动时也会自动执行（`spring.flyway.enabled=true`）。

## 重渲染 ER 图

    mkdir -p /tmp/erm && cd /tmp/erm && npm init -y && npm i mermaid
    # 把 er-diagram.mmd 放进 /tmp/erm/er.html 的 <pre class="mermaid"> 里
    # 用静态服务器跑（file:// 下 ES module 会被 CORS 拦）
    python3 -m http.server 18081 --directory /tmp/erm
    # 再用 Playwright 截图，viewport 1680 宽、deviceScaleFactor=2
