package com.example.cms.common.web;

import java.util.Set;

/**
 * 判断一个前端路由是否"存在"，用于给 SPA 兜底返回真实 404。
 * 纯函数，便于单测；真正的存在性检查（slug 是否已发布）由控制器查库完成。
 */
public final class SpaRouteResolver {

    public enum Kind { STATIC, ADMIN, ARTICLE, PRODUCT, UNKNOWN }

    public record Route(Kind kind, String slug) {
        public boolean needsLookup() {
            return kind == Kind.ARTICLE || kind == Kind.PRODUCT;
        }
    }

    private static final Set<String> STATIC_PATHS =
            Set.of("/products", "/news", "/about", "/contact", "/privacy");

    private SpaRouteResolver() {
    }

    public static Route resolve(String path) {
        String normalized = path == null || path.isBlank() ? "/" : path;
        int query = normalized.indexOf('?');
        if (query >= 0) {
            normalized = normalized.substring(0, query);
        }
        if (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if ("/".equals(normalized) || STATIC_PATHS.contains(normalized)) {
            return new Route(Kind.STATIC, null);
        }
        if ("/admin".equals(normalized) || normalized.startsWith("/admin/")) {
            return new Route(Kind.ADMIN, null);
        }
        if (normalized.startsWith("/news/")) {
            return new Route(Kind.ARTICLE, normalized.substring("/news/".length()));
        }
        if (normalized.startsWith("/products/")) {
            return new Route(Kind.PRODUCT, normalized.substring("/products/".length()));
        }
        return new Route(Kind.UNKNOWN, null);
    }
}
