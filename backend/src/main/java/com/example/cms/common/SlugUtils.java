package com.example.cms.common;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

/**
 * slug 生成（手册 §7.2：创建时生成，之后不自动改）。
 * 中文无法可靠转写，因此纯中文标题会退化为带随机后缀的 slug；
 * 需要可读 URL 时，后台可手动指定 slug。
 */
public final class SlugUtils {

    private SlugUtils() {
    }

    public static String fromTitle(String title) {
        String base = Normalizer.normalize(title == null ? "" : title, Normalizer.Form.NFKD)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isEmpty()) {
            base = "item";
        }
        if (base.length() > 80) {
            base = base.substring(0, 80).replaceAll("-$", "");
        }
        return base + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    public static boolean isValid(String slug) {
        return slug != null && slug.matches("[a-z0-9]+(-[a-z0-9]+)*") && slug.length() <= 160;
    }
}
