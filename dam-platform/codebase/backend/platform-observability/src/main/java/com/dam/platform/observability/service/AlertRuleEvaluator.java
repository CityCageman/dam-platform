package com.dam.platform.observability.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class AlertRuleEvaluator {

    private final JdbcTemplate jdbc;

    public AlertRuleEvaluator(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(initialDelayString = "${dam.observability.alert-initial-delay-ms:45000}",
            fixedDelayString = "${dam.observability.alert-interval-ms:60000}")
    public void scheduled() {
        try { run(); } catch (Exception e) { log.warn("告警规则评估失败: {}", e.getMessage()); }
    }

    public int run() {
        List<Map<String, Object>> rules = jdbc.queryForList("SELECT * FROM dam_obs.obs_alert_rule WHERE enabled=TRUE");
        int created = 0;
        for (Map<String, Object> rule : rules) {
            String metricName = String.valueOf(rule.get("metric_name"));
            List<Map<String, Object>> values = jdbc.queryForList(
                    "SELECT metric_value FROM dam_obs.obs_metric WHERE metric_name=? ORDER BY id DESC LIMIT 1", metricName);
            if (values.isEmpty()) continue;
            BigDecimal value = new BigDecimal(String.valueOf(values.get(0).get("metric_value")));
            BigDecimal threshold = new BigDecimal(String.valueOf(rule.get("threshold")));
            String operator = String.valueOf(rule.get("operator"));
            boolean hit = switch (operator) {
                case ">" -> value.compareTo(threshold) > 0;
                case ">=" -> value.compareTo(threshold) >= 0;
                case "<" -> value.compareTo(threshold) < 0;
                case "<=" -> value.compareTo(threshold) <= 0;
                case "=" -> value.compareTo(threshold) == 0;
                default -> false;
            };
            if (!hit) continue;
            Long existing = jdbc.queryForObject("SELECT COUNT(*) FROM dam_obs.obs_alert WHERE title=? AND status='OPEN'",
                    Long.class, "规则触发: " + rule.get("name"));
            if (existing != null && existing > 0) continue;
            String title = "规则触发: " + rule.get("name");
            jdbc.update("INSERT INTO dam_obs.obs_alert(title,severity,status,source) VALUES(?,?, 'OPEN', ?)",
                    title, rule.get("severity"), "alert-rule:" + metricName);
            try {
                jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?,?, 'UNREAD')",
                        title, "指标 " + metricName + " 当前值 " + value + " 触发阈值 " + operator + " " + threshold,
                        "CRITICAL".equals(String.valueOf(rule.get("severity"))) ? "ERROR" : "WARNING");
            } catch (Exception ignored) { }
            created++;
        }
        return created;
    }
}
