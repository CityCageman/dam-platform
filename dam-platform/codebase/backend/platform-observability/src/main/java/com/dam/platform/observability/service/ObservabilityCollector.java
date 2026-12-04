package com.dam.platform.observability.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ObservabilityCollector {

    private final JdbcTemplate jdbc;

    @Value("${dam.observability.targets:}")
    private String targets;

    public ObservabilityCollector(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(initialDelayString = "${dam.observability.initial-delay-ms:30000}",
            fixedDelayString = "${dam.observability.interval-ms:60000}")
    public void scheduled() {
        try { run(); } catch (Exception e) { log.warn("可观测采集失败: {}", e.getMessage()); }
    }

    /** 目标格式：serviceName=http://host:port/path，多个用逗号分隔。 */
    public int run() {
        if (targets == null || targets.isBlank()) return 0;
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        int count = 0;
        for (String item : targets.split(",")) {
            String value = item.trim();
            int split = value.indexOf('=');
            if (split <= 0) continue;
            String name = value.substring(0, split).trim();
            String url = value.substring(split + 1).trim();
            long start = System.currentTimeMillis();
            String status = "DOWN";
            int latency = 0;
            try {
                HttpResponse<Void> response = client.send(
                        HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5)).GET().build(),
                        HttpResponse.BodyHandlers.discarding());
                latency = (int) (System.currentTimeMillis() - start);
                status = response.statusCode() >= 200 && response.statusCode() < 400 ? "UP" : "DOWN";
            } catch (Exception e) {
                latency = (int) (System.currentTimeMillis() - start);
            }
            List<Map<String,Object>> existing = jdbc.queryForList("SELECT id FROM dam_obs.obs_service WHERE service_name=? LIMIT 1", name);
            if (existing.isEmpty()) {
                jdbc.update("INSERT INTO dam_obs.obs_service(service_name,status,latency_ms,error_rate,last_check_at) VALUES(?,?,?,0,CURRENT_TIMESTAMP)", name, status, latency);
            } else {
                jdbc.update("UPDATE dam_obs.obs_service SET status=?,latency_ms=?,last_check_at=CURRENT_TIMESTAMP WHERE service_name=?", status, latency, name);
            }
            jdbc.update("INSERT INTO dam_obs.obs_metric(metric_name,metric_value,unit,labels) VALUES('service.health',?, 'status','service=' || ?)",
                    "UP".equals(status) ? 1 : 0, name);
            count++;
        }
        return count;
    }
}
