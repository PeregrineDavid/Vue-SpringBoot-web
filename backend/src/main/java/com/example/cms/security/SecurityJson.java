package com.example.cms.security;

import com.example.cms.common.ErrorCode;
import org.slf4j.MDC;

/**
 * 过滤器层返回统一响应体时用的最小 JSON 拼装。
 * 只用于固定错误码 + 纯文本消息，不含用户输入，避免转义问题。
 */
final class SecurityJson {

    private SecurityJson() {
    }

    static String body(ErrorCode code) {
        String requestId = MDC.get("requestId");
        return "{\"code\":" + code.code()
                + ",\"message\":\"" + code.message() + "\""
                + ",\"data\":null"
                + ",\"requestId\":" + (requestId == null ? "null" : "\"" + requestId + "\"")
                + "}";
    }
}
