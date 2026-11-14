package com.example.cms.visit.service;

import com.example.cms.visit.dto.AnalyticsOverview;
import com.example.cms.visit.entity.VisitDaily;
import com.example.cms.visit.entity.VisitEvent;
import com.example.cms.visit.mapper.VisitDailyMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VisitQueryService {

    private static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");

    private final VisitDailyMapper dailyMapper;

    public VisitQueryService(VisitDailyMapper dailyMapper) {
        this.dailyMapper = dailyMapper;
    }

    public AnalyticsOverview overview(int days) {
        LocalDate today = LocalDate.now(SHANGHAI);
        LocalDate from = today.minusDays(days - 1L);
        List<VisitDaily> rows = dailyMapper.range(from, today);

        Map<LocalDate, long[]> byDay = new LinkedHashMap<>();
        Map<String, long[]> byPage = new LinkedHashMap<>();
        for (LocalDate d = from; !d.isAfter(today); d = d.plusDays(1)) {
            byDay.put(d, new long[]{0L, 0L});
        }
        long totalPv = 0;
        long totalUv = 0;
        for (VisitDaily row : rows) {
            long pv = row.getPv() == null ? 0 : row.getPv();
            long uv = row.getUv() == null ? 0 : row.getUv();
            if (VisitEvent.TOTAL_PATH.equals(row.getPagePath())) {
                long[] day = byDay.get(row.getStatDate());
                if (day != null) {
                    day[0] = pv;
                    day[1] = uv;
                }
                totalPv += pv;
                totalUv += uv;
            } else {
                long[] page = byPage.computeIfAbsent(row.getPagePath(), key -> new long[]{0L, 0L});
                page[0] += pv;
                page[1] += uv;
            }
        }

        List<AnalyticsOverview.DayPoint> dayPoints = new ArrayList<>();
        byDay.forEach((date, values) -> dayPoints.add(new AnalyticsOverview.DayPoint(date, values[0], values[1])));

        List<AnalyticsOverview.PageStat> topPages = byPage.entrySet().stream()
                .map(e -> new AnalyticsOverview.PageStat(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingLong(AnalyticsOverview.PageStat::pv).reversed())
                .limit(5)
                .toList();

        return new AnalyticsOverview(totalPv, totalUv, dayPoints, topPages);
    }
}
