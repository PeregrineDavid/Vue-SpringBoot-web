-- ============================================================
-- V1: 初始化表结构（手册 §6 数据库设计）
-- 约定：InnoDB / utf8mb4 / utf8mb4_0900_ai_ci
--       主键 BIGINT UNSIGNED AUTO_INCREMENT
--       时间字段 DATETIME，应用与 JDBC 统一按 UTC 读写，展示层转 Asia/Shanghai
--       业务实体表带 created_at / updated_at / deleted（逻辑删除）
--       关系表用联合主键，不带 deleted / updated_at
--       不建数据库级外键（§6.1），关系一致性由应用层保证
-- ============================================================

-- ---------- 认证与权限 ----------

CREATE TABLE sys_user (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    username      VARCHAR(64)     NOT NULL COMMENT '登录名',
    password_hash VARCHAR(100)    NOT NULL COMMENT 'BCrypt 哈希，绝不存明文',
    nickname      VARCHAR(64)         NULL COMMENT '昵称',
    email         VARCHAR(254)        NULL COMMENT '邮箱',
    status        VARCHAR(16)     NOT NULL DEFAULT 'enabled' COMMENT 'enabled/disabled',
    last_login_at DATETIME            NULL COMMENT '最近登录时间',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '0 正常 1 已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '后台用户';

CREATE TABLE sys_role (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    role_code   VARCHAR(64)     NOT NULL COMMENT '角色编码',
    role_name   VARCHAR(64)     NOT NULL COMMENT '角色名称',
    description VARCHAR(255)        NULL,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色';

CREATE TABLE sys_permission (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    permission_code VARCHAR(64)     NOT NULL COMMENT '权限点，如 article:write',
    permission_name VARCHAR(64)     NOT NULL,
    module          VARCHAR(32)     NOT NULL COMMENT '所属模块',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_permission_code (permission_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限点';

CREATE TABLE sys_user_role (
    user_id BIGINT UNSIGNED NOT NULL,
    role_id BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户-角色';

CREATE TABLE sys_role_permission (
    role_id       BIGINT UNSIGNED NOT NULL,
    permission_id BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (role_id, permission_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色-权限';

-- ---------- 内容：文章 ----------

CREATE TABLE article_category (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name       VARCHAR(64)     NOT NULL,
    slug       VARCHAR(160)    NOT NULL COMMENT 'URL 用，唯一，创建后不自动改',
    sort_order INT             NOT NULL DEFAULT 0,
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted    TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_slug (slug)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章分类';

CREATE TABLE article (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    title        VARCHAR(200)    NOT NULL,
    slug         VARCHAR(160)    NOT NULL COMMENT '详情页路径用',
    summary      VARCHAR(500)        NULL,
    content      MEDIUMTEXT          NULL,
    cover_url    VARCHAR(500)        NULL,
    category_id  BIGINT UNSIGNED     NULL,
    status       VARCHAR(16)     NOT NULL DEFAULT 'draft' COMMENT 'draft/published/offline',
    published_at DATETIME            NULL,
    view_count   BIGINT UNSIGNED NOT NULL DEFAULT 0,
    created_by   BIGINT UNSIGNED     NULL,
    created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_slug (slug),
    KEY idx_status_published (status, published_at DESC),
    KEY idx_category_status (category_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章';

-- ---------- 内容：产品 ----------

CREATE TABLE product_category (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name       VARCHAR(64)     NOT NULL,
    slug       VARCHAR(160)    NOT NULL,
    sort_order INT             NOT NULL DEFAULT 0,
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted    TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_slug (slug)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '产品分类';

CREATE TABLE product (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name          VARCHAR(120)    NOT NULL,
    slug          VARCHAR(160)    NOT NULL,
    summary       VARCHAR(500)        NULL,
    content       MEDIUMTEXT          NULL,
    cover_url     VARCHAR(500)        NULL,
    category_id   BIGINT UNSIGNED     NULL,
    price_display VARCHAR(50)         NULL COMMENT '面议/¥1999 起，仅展示用',
    status        VARCHAR(16)     NOT NULL DEFAULT 'draft' COMMENT 'draft/published/offline',
    published_at  DATETIME            NULL,
    sort_order    INT             NOT NULL DEFAULT 0,
    created_by    BIGINT UNSIGNED     NULL,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_slug (slug),
    KEY idx_status_sort (status, sort_order),
    KEY idx_category_status (category_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '产品';

-- ---------- 留言 ----------

CREATE TABLE contact_message (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50)     NOT NULL,
    email      VARCHAR(254)    NOT NULL,
    phone      VARCHAR(32)         NULL COMMENT '选填；列表展示需脱敏',
    content    VARCHAR(2000)   NOT NULL,
    consent_at DATETIME        NOT NULL COMMENT '同意隐私条款的时间，合规留痕',
    status     VARCHAR(16)     NOT NULL DEFAULT 'new' COMMENT 'new/handled',
    handled_by BIGINT UNSIGNED     NULL,
    handled_at DATETIME            NULL,
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted    TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_status_created (status, created_at DESC)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '留言';

-- ---------- 媒体 ----------

CREATE TABLE media_file (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    original_name VARCHAR(255)    NOT NULL,
    storage_key   VARCHAR(255)    NOT NULL COMMENT '存储键，不暴露真实路径',
    url           VARCHAR(500)    NOT NULL COMMENT '对外访问地址',
    content_type  VARCHAR(100)    NOT NULL,
    size_bytes    BIGINT UNSIGNED NOT NULL,
    uploaded_by   BIGINT UNSIGNED     NULL,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_storage_key (storage_key)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件元数据';

-- ---------- 访问统计（P1） ----------

CREATE TABLE visit_event (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    event_type  VARCHAR(32)     NOT NULL COMMENT 'page_view 等',
    page_path   VARCHAR(255)    NOT NULL,
    visitor_key CHAR(32)        NOT NULL COMMENT '第一方随机标识，去标识化数据',
    device_type VARCHAR(16)         NULL COMMENT 'desktop/mobile/tablet',
    referer_host VARCHAR(255)       NULL COMMENT '仅保留来源主机名',
    is_bot      TINYINT(1)      NOT NULL DEFAULT 0,
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_created (created_at),
    KEY idx_path_created (page_path, created_at),
    KEY idx_visitor_date (visitor_key, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '访问明细（追加写，90 天清理）';

CREATE TABLE visit_daily (
    id        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    stat_date DATE            NOT NULL COMMENT '按 Asia/Shanghai 切日',
    page_path VARCHAR(255)    NOT NULL,
    pv        BIGINT UNSIGNED NOT NULL DEFAULT 0,
    uv        BIGINT UNSIGNED NOT NULL DEFAULT 0,
    updated_at DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_date_path (stat_date, page_path)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '日聚合（看板只读此表）';
