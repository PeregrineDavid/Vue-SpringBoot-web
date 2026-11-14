package com.example.cms.visit.service;

import com.example.cms.visit.mapper.VisitEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * 明细保留 90 天（手册 §8）：每天 03:30 分批删除，避免一次删除锁表。
 */
@Service
public class VisitRetentionJob {

    private static final Logger log = LoggerFactory.getLogger(VisitRetentionJob.class);
    private static final int BATCHES = 10;

    private final VisitEventMapper eventMapper;

    public VisitRetentionJob(VisitEventMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    @Scheduled(cron = "0 30 3 * * ?")
    public void purge() {
        LocalDateTime threshold = LocalDateTime.now(ZoneOffset.UTC).minusDays(90);
        long remaining = eventMapper.countBefore(threshold);
        int deleted = 0;
        for (int i = 0; i < BATCHES && remaining > 0; i++) {
            deleted += eventMapper.deleteBefore(threshold);
            remaining = eventMapper.countBefore(threshold);
        }
        if (deleted > 0) {
            log.info("清理 90 天前访问明细 {} 条，剩余待删 {}", deleted, remaining);
        }
    }
}
