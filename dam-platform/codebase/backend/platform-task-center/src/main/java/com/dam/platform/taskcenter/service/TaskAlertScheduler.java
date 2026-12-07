package com.dam.platform.taskcenter.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TaskAlertScheduler {

    private final JdbcTemplate jdbc;

    public TaskAlertScheduler(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(initialDelayString = "${dam.task.alert-initial-delay-ms:60000}",
            fixedDelayString = "${dam.task.alert-interval-ms:60000}")
    public void scheduled() {
        try { scan(); } catch (Exception e) { log.warn("任务告警扫描失败: {}", e.getMessage()); }
    }

    public int scan() {
        List<Map<String, Object>> failed = jdbc.queryForList("""
                SELECT i.* FROM dam_dpm.task_instance i
                WHERE i.status='FAILED'
                  AND NOT EXISTS (SELECT 1 FROM dam_dpm.task_alert a WHERE a.task_instance_id=i.id)
                ORDER BY i.id LIMIT 100
                """);
        for (Map<String, Object> row : failed) {
            String name = row.get("title") == null ? String.valueOf(row.get("task_code")) : String.valueOf(row.get("title"));
            jdbc.update("INSERT INTO dam_dpm.task_alert(task_instance_id,task_name,severity,status,message) VALUES(?,?,?,?,?)",
                    row.get("id"), name, "HIGH", "OPEN",
                    row.get("error_message") == null ? "任务执行失败" : String.valueOf(row.get("error_message")));
        }
        return failed.size();
    }
}
