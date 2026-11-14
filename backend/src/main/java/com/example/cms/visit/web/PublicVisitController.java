package com.example.cms.visit.web;

import com.example.cms.common.Result;
import com.example.cms.visit.dto.VisitRequest;
import com.example.cms.visit.service.VisitIngestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public")
@Tag(name = "公开接口", description = "无需认证的公开接口")
public class PublicVisitController {

    private final VisitIngestService ingestService;

    public PublicVisitController(VisitIngestService ingestService) {
        this.ingestService = ingestService;
    }

    /**
     * 埋点上报：入内存队列即返回，不阻塞页面（手册 §8）。
     * Bot 判定与 Referer 解析都在服务端完成，客户端传的值不作数。
     */
    @PostMapping("/visit")
    @Operation(summary = "访问埋点上报")
    public Result<Void> visit(@Valid @RequestBody VisitRequest request, HttpServletRequest http) {
        ingestService.enqueue(
                request.pagePath(),
                request.visitorKey(),
                request.deviceType(),
                http.getHeader("User-Agent"),
                http.getHeader("Referer"));
        return Result.ok();
    }
}
