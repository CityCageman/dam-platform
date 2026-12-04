package com.dam.analytics.report.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ReportSubscriptionScheduler {

    private final JdbcTemplate jdbc;
    private final ReportMailSender mailSender;

    public ReportSubscriptionScheduler(JdbcTemplate jdbc, ReportMailSender mailSender) {
        this.jdbc = jdbc;
        this.mailSender = mailSender;
    }

    @Scheduled(initialDelayString = "${dam.report.subscription-initial-delay-ms:60000}",
            fixedDelayString = "${dam.report.subscription-interval-ms:60000}")
    public void scan() {
        try {
            int sent = runDue();
            if (sent > 0) log.info("报表订阅扫描完成: sent={}", sent);
        } catch (Exception e) {
            log.warn("报表订阅扫描失败: {}", e.getMessage());
        }
    }

    /** 标记到期的订阅为已发送；真正的邮件/消息通道可在此扩展。 */
    public int runDue() {
        List<Map<String, Object>> due = jdbc.queryForList("""
                SELECT id FROM dam_dan.report_subscription
                WHERE status='ACTIVE' AND (
                  last_sent_at IS NULL OR
                  (frequency='DAILY' AND last_sent_at < CURRENT_TIMESTAMP - INTERVAL '1 day') OR
                  (frequency='WEEKLY' AND last_sent_at < CURRENT_TIMESTAMP - INTERVAL '7 days') OR
                  (frequency='MONTHLY' AND last_sent_at < CURRENT_TIMESTAMP - INTERVAL '30 days')
                ) ORDER BY id LIMIT 100
                """);
        int count = 0;
        for (Map<String, Object> row : due) {
            Long id = ((Number) row.get("id")).longValue();
            Integer reportId = jdbc.queryForObject("SELECT report_id FROM dam_dan.report_subscription WHERE id=?", Integer.class, id);
            jdbc.update("UPDATE dam_dan.report_subscription SET last_sent_at=CURRENT_TIMESTAMP WHERE id=?", id);
            String channel = "SCHEDULED";
            String status = "SKIPPED";
            String message = "未配置 SMTP，跳过邮件投递";
            try {
                java.util.Map<String,Object> sub = jdbc.queryForMap("SELECT * FROM dam_dan.report_subscription WHERE id=?", id);
                String to = sub.get("subscriber") == null ? "" : String.valueOf(sub.get("subscriber"));
                boolean sent = mailSender.send(to, "报表订阅: " + reportId, "报表 " + reportId + " 已到投递时间");
                if (sent) { status = "SENT"; message = "邮件投递成功"; }
            } catch (Exception e) {
                status = "FAILED"; message = "邮件投递失败";
            }
            jdbc.update("INSERT INTO dam_dan.report_delivery_log(subscription_id,report_id,channel,status,message) VALUES(?,?,?,?,?)",
                    id, reportId, channel, status, message);
            count++;
        }
        return count;
    }
}
