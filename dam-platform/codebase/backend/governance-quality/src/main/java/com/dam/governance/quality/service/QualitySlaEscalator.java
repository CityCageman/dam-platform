package com.dam.governance.quality.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class QualitySlaEscalator {

    private final JdbcTemplate jdbc;

    public QualitySlaEscalator(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(initialDelayString = "${dam.quality.sla-initial-delay-ms:60000}",
            fixedDelayString = "${dam.quality.sla-interval-ms:60000}")
    public void scheduled() {
        try { int n = run(); if (n > 0) log.info("质量 SLA 升级完成: {}", n); }
        catch (Exception e) { log.warn("质量 SLA 升级失败: {}", e.getMessage()); }
    }

    public int run() {
        List<Map<String, Object>> overdue = jdbc.queryForList("""
                SELECT * FROM dam_dgp.quality_issue
                WHERE status='OPEN' AND escalated_at IS NULL AND due_at < CURRENT_TIMESTAMP
                ORDER BY due_at LIMIT 200
                """);
        int count = 0;
        for (Map<String, Object> issue : overdue) {
            jdbc.update("UPDATE dam_dgp.quality_issue SET escalated_at=CURRENT_TIMESTAMP WHERE id=?", issue.get("id"));
            try {
                jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?, 'ERROR', 'UNREAD')",
                        "质量整改已逾期", "问题 " + issue.get("title") + " 已超过 SLA，负责人 " + issue.get("assignee"));
            } catch (Exception ignored) { }
            count++;
        }
        return count;
    }
}
