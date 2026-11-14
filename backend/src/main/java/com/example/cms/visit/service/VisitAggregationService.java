package com.example.cms.visit.service;

import com.example.cms.visit.entity.VisitDaily;
import com.example.cms.visit.entity.VisitEvent;
import com.example.cms.visit.mapper.VisitDailyMapper;
import com.example.cms.visit.mapper.VisitEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

/**
 * 日聚合（手册 §8）：每天 00:10 把前一天明细聚合进 visit_daily。
 * 按 Asia/Shanghai 切日，明细里的 created_at 是 UTC，所以区间要换算。
 */
@Service
public class VisitAggregationService {

    private static final Logger log = LoggerFactory.getLogger(VisitAggregationService.class);
    private static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");

    private final VisitEventMapper eventMapper;
    private final VisitDailyMapper dailyMapper;

    public VisitAggregationService(VisitEventMapper eventMapper, VisitDailyMapper dailyMapper) {
        this.eventMapper = eventMapper;
        this.dailyMapper = dailyMapper;
    }

    @Scheduled(cron = "0 10 0 * * ?")
    public void aggregateYesterday() {
        aggregate(LocalDate.now(SHANGHAI).minusDays(1));
    }

    @Transactional
    public void aggregate(LocalDate statDate) {
        LocalDateTime start = statDate.atStartOfDay(SHANGHAI).toInstant().atZone(ZoneOffset.UTC).toLocalDateTime();
        LocalDateTime end = statDate.plusDays(1).atStartOfDay(SHANGHAI).toInstant().atZone(ZoneOffset.UTC).toLocalDateTime();

        List<VisitDaily> pages = eventMapper.aggregatePages(start, end);
        for (VisitDaily row : pages) {
            row.setStatDate(statDate);
            dailyMapper.upsert(row);
        }

        VisitDaily total = new VisitDaily();
        total.setStatDate(statDate);
        total.setPagePath(VisitEvent.TOTAL_PATH);
        total.setPv(pages.stream().mapToLong(VisitDaily::getPv).sum());
        total.setUv(eventMapper.aggregateUv(start, end));
        dailyMapper.upsert(total);

        log.info("聚合 {} 完成：{} 个页面，PV={}，UV={}", statDate, pages.size(), total.getPv(), total.getUv());
    }
}
