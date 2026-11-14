package com.example.cms.common.query;

import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;

import java.util.Locale;
import java.util.Map;

/**
 * 排序字段白名单（手册 §7.1：白名单外一律 400）。
 * 直接把用户输入拼进 ORDER BY 是经典注入点，这里只允许映射表里的列。
 */
public final class SortWhitelist {

    private static final Map<String, String> COLUMNS = Map.of(
            "id", "id",
            "createdAt", "created_at",
            "updatedAt", "updated_at",
            "publishedAt", "published_at",
            "title", "title",
            "name", "name",
            "sortOrder", "sort_order",
            "viewCount", "view_count",
            "status", "status"
    );

    private SortWhitelist() {
    }

    /**
     * @param sort 形如 created_At,desc —— 字段必须在白名单，方向只能是 asc/desc
     * @return 可直接拼接的 ORDER BY 子句（列名与方向均来自白名单/枚举）
     */
    public static String toOrderBy(String sort, String defaultSort) {
        String raw = (sort == null || sort.isBlank()) ? defaultSort : sort;
        if (raw == null || raw.isBlank()) {
            return "id DESC";
        }
        String[] parts = raw.split(",", -1);
        if (parts.length != 2) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "排序格式应为 field,asc|desc");
        }
        String column = COLUMNS.get(parts[0].trim());
        if (column == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "不支持的排序字段：" + parts[0].trim());
        }
        String direction = parts[1].trim().toLowerCase(Locale.ROOT);
        if (!direction.equals("asc") && !direction.equals("desc")) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "排序方向只能是 asc 或 desc");
        }
        return column + " " + direction.toUpperCase(Locale.ROOT);
    }
}
