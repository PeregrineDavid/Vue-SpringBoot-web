package com.example.cms.common.web;

import com.example.cms.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端连通性探测：验证「有 token 且权限足够 -> 200；权限不足 -> 403」。
 */
@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "管理接口", description = "需要 JWT 与权限点")
public class AdminPingController {

    @GetMapping("/ping")
    @PreAuthorize("hasAuthority('admin:access')")
    @Operation(summary = "管理端健康探测")
    public Result<String> ping() {
        return Result.ok("admin-ok");
    }
}
