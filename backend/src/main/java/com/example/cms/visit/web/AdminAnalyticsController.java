package com.example.cms.visit.web;

import com.example.cms.common.Result;
import com.example.cms.visit.dto.AnalyticsOverview;
import com.example.cms.visit.service.VisitAggregationService;
import com.example.cms.visit.service.VisitQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin/analytics")
@Tag(name = "管理接口", description = "需要 JWT 与权限点")
public class AdminAnalyticsController {

    private final VisitQueryService queryService;
    private final VisitAggregationService aggregationService;

    public AdminAnalyticsController(VisitQueryService queryService, VisitAggregationService aggregationService) {
        this.queryService = queryService;
        this.aggregationService = aggregationService;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('analytics:read')")
    @Operation(summary = "看板汇总（只读聚合表）")
    public Result<AnalyticsOverview> overview(@RequestParam(defaultValue = "7") int days) {
        int window = Math.min(Math.max(days, 1), 30);
        return Result.ok(queryService.overview(window));
    }

    /**
     * 手动补聚合。定时任务每天 00:10 跑；这里便于演示与故障后重算，可重复执行（幂等）。
     */
    @PostMapping("/aggregate")
    @PreAuthorize("hasAuthority('analytics:read')")
    @Operation(summary = "手动聚合指定日期")
    public Result<Void> aggregate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        aggregationService.aggregate(date == null ? LocalDate.now().minusDays(1) : date);
        return Result.ok();
    }
}
