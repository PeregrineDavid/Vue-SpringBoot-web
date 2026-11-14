package com.example.cms.common.web;

import com.example.cms.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

/**
 * 健康探测，手册 §7.3 中的 /api/v1/public/ping，供 T4 前后端联调自检。
 */
@RestController
@RequestMapping("/api/v1/public")
@Tag(name = "公共接口", description = "无需认证的公开接口")
public class PingController {

    @GetMapping("/ping")
    @Operation(summary = "健康探测")
    public Result<PingResponse> ping() {
        return Result.ok(new PingResponse("ok", OffsetDateTime.now().toString()));
    }

    public record PingResponse(String status, String time) {
    }
}
