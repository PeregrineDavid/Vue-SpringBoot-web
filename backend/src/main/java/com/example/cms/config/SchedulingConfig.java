package com.example.cms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 打开定时任务：埋点批量落库、日聚合、明细过期清理。
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
