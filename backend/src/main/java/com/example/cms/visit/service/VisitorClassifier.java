package com.example.cms.visit.service;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Bot 过滤（手册 §8）：UA 黑名单 + 「无 Referer 且 UA 为空」直接丢弃。
 * 判定放在服务端，客户端传什么都不影响结果。
 */
public final class VisitorClassifier {

    private static final Pattern BOT_UA = Pattern.compile(
            "bot|spider|crawl|slurp|headless|phantomjs|python-requests|curl|wget",
            Pattern.CASE_INSENSITIVE);

    private VisitorClassifier() {
    }

    public static boolean isBot(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return false;
        }
        return BOT_UA.matcher(userAgent.toLowerCase(Locale.ROOT)).find();
    }

    public static boolean shouldDrop(String userAgent, String referer) {
        return (userAgent == null || userAgent.isBlank())
                && (referer == null || referer.isBlank());
    }

    public static String refererHost(String referer) {
        if (referer == null || referer.isBlank()) {
            return null;
        }
        try {
            String host = java.net.URI.create(referer).getHost();
            return host == null ? null : host.toLowerCase(Locale.ROOT);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
