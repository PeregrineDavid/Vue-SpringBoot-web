package com.example.cms.visit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 访问明细，追加写模型（手册 §8）：不存 IP、不存完整 UA、不做跨站追踪。
 */
@TableName("visit_event")
public class VisitEvent {

    public static final String TOTAL_PATH = "__total__";

    @TableId(type = IdType.AUTO)
    private Long id;
    private String eventType;
    private String pagePath;
    private String visitorKey;
    private String deviceType;
    private String refererHost;
    private Boolean isBot;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPagePath() { return pagePath; }
    public void setPagePath(String pagePath) { this.pagePath = pagePath; }
    public String getVisitorKey() { return visitorKey; }
    public void setVisitorKey(String visitorKey) { this.visitorKey = visitorKey; }
    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }
    public String getRefererHost() { return refererHost; }
    public void setRefererHost(String refererHost) { this.refererHost = refererHost; }
    public Boolean getIsBot() { return isBot; }
    public void setIsBot(Boolean isBot) { this.isBot = isBot; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
