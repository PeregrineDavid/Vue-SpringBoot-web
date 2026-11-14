package com.example.cms.contact.web;

import com.example.cms.common.BusinessException;
import com.example.cms.common.ErrorCode;
import com.example.cms.common.Result;
import com.example.cms.contact.dto.ContactRequest;
import com.example.cms.contact.service.ContactRateLimiter;
import com.example.cms.contact.service.ContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/public")
@Tag(name = "公开接口", description = "无需认证的公开接口")
public class PublicContactController {

    private final ContactService contactService;
    private final ContactRateLimiter rateLimiter;

    public PublicContactController(ContactService contactService, ContactRateLimiter rateLimiter) {
        this.contactService = contactService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/contact")
    @Operation(summary = "提交留言（限流 + 校验 + 同意留痕）")
    public Result<Map<String, Long>> submit(@Valid @RequestBody ContactRequest request, HttpServletRequest http) {
        // 生产由 Nginx 覆盖写入 X-Real-IP；开发直连时退化为 remoteAddr
        String forwarded = http.getHeader("X-Real-IP");
        String ip = (forwarded == null || forwarded.isBlank()) ? http.getRemoteAddr() : forwarded;
        if (!rateLimiter.tryAcquire(ip)) {
            throw new BusinessException(ErrorCode.TOO_MANY_REQUESTS, "提交过于频繁，请稍后再试");
        }
        Long id = contactService.submit(request);
        return Result.ok(Map.of("id", id));
    }
}
