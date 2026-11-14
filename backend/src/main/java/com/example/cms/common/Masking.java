package com.example.cms.common;

/**
 * 后台展示用的脱敏（手册 §9）：列表只显示 138****8888 这种形式。
 * 邮箱同样脱敏，避免把个人信息直接铺在管理列表里。
 */
public final class Masking {

    private Masking() {
    }

    public static String phone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        String trimmed = phone.trim();
        if (trimmed.length() < 7) {
            return "***";
        }
        return trimmed.substring(0, 3) + "****" + trimmed.substring(trimmed.length() - 4);
    }

    public static String email(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        String name = email.substring(0, at);
        String domain = email.substring(at);
        return name.substring(0, 1) + "***" + domain;
    }
}
