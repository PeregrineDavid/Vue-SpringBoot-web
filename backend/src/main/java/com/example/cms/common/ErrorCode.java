package com.example.cms.common;

import org.springframework.http.HttpStatus;

/**
 * 业务错误码。手册 §7.1 要求 HTTP 状态码真用起来，不能全返 200。
 */
public enum ErrorCode {

    SUCCESS(0, "OK", HttpStatus.OK),
    BAD_REQUEST(400, "请求参数不合法", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(401, "未认证或登录已过期", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(403, "没有权限", HttpStatus.FORBIDDEN),
    NOT_FOUND(404, "资源不存在", HttpStatus.NOT_FOUND),
    CONFLICT(409, "资源冲突", HttpStatus.CONFLICT),
    TOO_MANY_REQUESTS(429, "请求过于频繁", HttpStatus.TOO_MANY_REQUESTS),
    INTERNAL_ERROR(500, "服务器内部错误", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus status;

    ErrorCode(int code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public int code() {
        return code;
    }

    public String message() {
        return message;
    }

    public HttpStatus status() {
        return status;
    }
}
