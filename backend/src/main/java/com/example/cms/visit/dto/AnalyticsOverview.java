package com.example.cms.visit.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * 看板数据，全部来自 visit_daily 聚合表（手册 §8：看板绝不扫明细）。
 */
public record AnalyticsOverview(long totalPv, long totalUv, List<DayPoint> days, List<PageStat> topPages) {

    public record DayPoint(LocalDate date, long pv, long uv) {
    }

    public record PageStat(String pagePath, long pv, long uv) {
    }
}
