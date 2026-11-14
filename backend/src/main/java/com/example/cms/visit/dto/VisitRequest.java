package com.example.cms.visit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 埋点上报。visitorKey 是浏览器生成的随机 UUID（去横线），不是 IP 指纹。
 */
public record VisitRequest(
        @Size(max = 32, message = "eventType 过长")
        String eventType,

        @NotBlank(message = "pagePath 不能为空")
        @Size(max = 255, message = "pagePath 过长")
        String pagePath,

        @NotBlank(message = "visitorKey 不能为空")
        @Pattern(regexp = "[0-9a-fA-F-]{16,32}", message = "visitorKey 格式不正确")
        String visitorKey,

        @Size(max = 16, message = "deviceType 过长")
        String deviceType) {
}
