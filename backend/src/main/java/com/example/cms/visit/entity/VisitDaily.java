package com.example.cms.visit.entity;

import java.time.LocalDate;

/**
 * 日聚合结果。page_path = "__total__" 的那一行存全站 UV（按 visitor_key 去重），
 * 因为各页面 UV 无法相加。
 */
public class VisitDaily {

    private LocalDate statDate;
    private String pagePath;
    private Long pv;
    private Long uv;

    public LocalDate getStatDate() { return statDate; }
    public void setStatDate(LocalDate statDate) { this.statDate = statDate; }
    public String getPagePath() { return pagePath; }
    public void setPagePath(String pagePath) { this.pagePath = pagePath; }
    public Long getPv() { return pv; }
    public void setPv(Long pv) { this.pv = pv; }
    public Long getUv() { return uv; }
    public void setUv(Long uv) { this.uv = uv; }
}
