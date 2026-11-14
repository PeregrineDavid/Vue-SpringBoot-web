package com.example.cms.visit.service;

import com.example.cms.visit.entity.VisitEvent;
import com.example.cms.visit.mapper.VisitEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * 埋点写入：内存队列 + 每 5 秒或满 200 条批量入库（手册 §8）。
 * 队列满时丢弃并记 warn —— 宁可丢统计，不能拖垮业务。
 */
@Service
public class VisitIngestService {

    private static final Logger log = LoggerFactory.getLogger(VisitIngestService.class);
    private static final int CAPACITY = 2000;
    private static final int BATCH = 200;

    private final BlockingQueue<VisitEvent> queue = new ArrayBlockingQueue<>(CAPACITY);
    private final VisitEventMapper eventMapper;

    public VisitIngestService(VisitEventMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    public void enqueue(String pagePath, String visitorKey, String deviceType, String userAgent, String referer) {
        if (VisitorClassifier.shouldDrop(userAgent, referer)) {
            return;
        }
        VisitEvent event = new VisitEvent();
        event.setEventType("page_view");
        event.setPagePath(truncate(pagePath));
        event.setVisitorKey(visitorKey);
        event.setDeviceType(deviceType == null ? null : truncate(deviceType));
        event.setRefererHost(VisitorClassifier.refererHost(referer));
        event.setIsBot(VisitorClassifier.isBot(userAgent));
        event.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));
        if (!queue.offer(event)) {
            log.warn("访问事件队列已满（{}），丢弃一条埋点：{}", CAPACITY, pagePath);
        }
    }

    @Scheduled(fixedDelay = 5000L)
    public void flush() {
        List<VisitEvent> batch = new ArrayList<>(BATCH);
        queue.drainTo(batch, BATCH);
        if (batch.isEmpty()) {
            return;
        }
        try {
            eventMapper.insertBatch(batch);
        } catch (RuntimeException ex) {
            log.error("批量写入访问事件失败，丢失 {} 条", batch.size(), ex);
        }
    }

    /** 仅供测试与关停时调用。 */
    public void flushNow() {
        flush();
    }

    public int queueSize() {
        return queue.size();
    }

    private String truncate(String value) {
        return value.length() <= 255 ? value : value.substring(0, 255);
    }
}
