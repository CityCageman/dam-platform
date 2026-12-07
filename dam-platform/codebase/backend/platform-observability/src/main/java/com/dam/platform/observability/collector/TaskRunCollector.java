package com.dam.platform.observability.collector;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;

@Slf4j
@Component
public class TaskRunCollector {

    private final JdbcTemplate jdbc;

    @Value("${dam.observability.task-center-url:http://127.0.0.1:8099}")
    private String taskCenterUrl;

    @Value("${dam.observability.task-collect-enabled:true}")
    private boolean enabled;

    public TaskRunCollector(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Scheduled(initialDelayString = "${dam.observability.task-collect-initial-delay-ms:60000}",
            fixedDelayString = "${dam.observability.task-collect-interval-ms:60000}")
    public void scheduled() {
        if (!enabled) return;
        try { collect(); } catch (Exception e) { log.warn("任务运行采集失败: {}", e.getMessage()); }
    }

    public int collect() throws Exception {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder(URI.create(taskCenterUrl + "/api/task-center/tasks?limit=100"))
                        .timeout(Duration.ofSeconds(5)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) return 0;
        JsonNode root = new ObjectMapper().readTree(response.body());
        JsonNode data = root.has("data") ? root.path("data") : root;
        if (!data.isArray()) return 0;
        int count = 0;
        for (JsonNode task : data) {
            String sourceId = task.path("id").asText(null);
            if (sourceId == null) continue;
            String name = task.path("taskName").asText(task.path("name").asText("task-" + sourceId));
            String status = task.path("status").asText("UNKNOWN");
            Integer duration = task.has("durationMs") ? task.path("durationMs").asInt() : null;
            String message = task.path("errorMessage").asText(null);
            int inserted = jdbc.update("""
                    INSERT INTO dam_obs.obs_task_run(task_name,status,duration_ms,message,source_task_id)
                    VALUES(?,?,?,?,?) ON CONFLICT (source_task_id) WHERE source_task_id IS NOT NULL DO NOTHING
                    """, name, status, duration, message, sourceId);
            count += inserted;
        }
        return count;
    }
}
