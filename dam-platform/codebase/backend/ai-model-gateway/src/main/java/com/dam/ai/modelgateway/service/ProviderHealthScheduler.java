package com.dam.ai.modelgateway.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ProviderHealthScheduler {

    private final ObjectProvider<JdbcTemplate> jdbcProvider;

    public ProviderHealthScheduler(ObjectProvider<JdbcTemplate> jdbcProvider) {
        this.jdbcProvider = jdbcProvider;
    }

    @Scheduled(initialDelayString = "${dam.ai.health-initial-delay-ms:60000}",
            fixedDelayString = "${dam.ai.health-interval-ms:60000}")
    public void scheduled() {
        try { run(); } catch (Exception e) { log.warn("AI 供应商健康检查失败: {}", e.getMessage()); }
    }

    public int run() {
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc == null) return 0;
        List<Map<String, Object>> providers = jdbc.queryForList("SELECT id,base_url FROM dam_ai.model_provider");
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        int count = 0;
        for (Map<String, Object> p : providers) {
            String status = "DOWN";
            try {
                HttpResponse<Void> response = client.send(
                        HttpRequest.newBuilder(URI.create(String.valueOf(p.get("base_url")))).timeout(Duration.ofSeconds(5)).GET().build(),
                        HttpResponse.BodyHandlers.discarding());
                if (response.statusCode() < 500) status = "UP";
            } catch (Exception ignored) { }
            jdbc.update("UPDATE dam_ai.model_provider SET health_status=? WHERE id=?", status, p.get("id"));
            count++;
        }
        return count;
    }
}
