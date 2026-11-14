package com.example.cms.common;

import java.util.List;

/**
 * 权限点常量。当前只有单一管理员角色，拥有全部权限；
 * 完整 RBAC 管理界面属 P1。
 */
public final class Permissions {

    public static final String ADMIN_ACCESS = "admin:access";
    public static final String ARTICLE_READ = "article:read";
    public static final String ARTICLE_WRITE = "article:write";
    public static final String PRODUCT_READ = "product:read";
    public static final String PRODUCT_WRITE = "product:write";
    public static final String CATEGORY_READ = "category:read";
    public static final String CATEGORY_WRITE = "category:write";
    public static final String MESSAGE_READ = "message:read";
    public static final String MESSAGE_WRITE = "message:write";
    public static final String MEDIA_WRITE = "media:write";
    public static final String ANALYTICS_READ = "analytics:read";

    public static final List<String> ALL = List.of(
            ADMIN_ACCESS, ARTICLE_READ, ARTICLE_WRITE, PRODUCT_READ, PRODUCT_WRITE,
            CATEGORY_READ, CATEGORY_WRITE, MESSAGE_READ, MESSAGE_WRITE, MEDIA_WRITE, ANALYTICS_READ);

    private Permissions() {
    }
}
