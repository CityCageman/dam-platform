package com.dam.platform.observability.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/observability")
public class ObservabilityController {

    private final JdbcTemplate jdbc;
    private final com.dam.platform.observability.service.ObservabilityCollector collector;
    private final com.dam.platform.observability.service.AlertRuleEvaluator alertRuleEvaluator;
    private final com.dam.platform.observability.service.LogFileCollector logFileCollector;

    public ObservabilityController(JdbcTemplate jdbc,
                                   com.dam.platform.observability.service.ObservabilityCollector collector,
                                   com.dam.platform.observability.service.AlertRuleEvaluator alertRuleEvaluator,
                                   com.dam.platform.observability.service.LogFileCollector logFileCollector) {
        this.jdbc = jdbc;
        this.collector = collector;
        this.alertRuleEvaluator = alertRuleEvaluator;
        this.logFileCollector = logFileCollector;
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(Map.of("service", "platform-observability", "status", "UP", "domain", "DPM/OBS"));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("services", count("dam_obs.obs_service"));
        data.put("taskRuns", count("dam_obs.obs_task_run"));
        data.put("logs", count("dam_obs.obs_log"));
        data.put("traces", count("dam_obs.obs_trace"));
        data.put("metrics", count("dam_obs.obs_metric"));
        data.put("openAlerts", jdbc.queryForObject("SELECT COUNT(*) FROM dam_obs.obs_alert WHERE status='OPEN'", Long.class));
        data.put("serviceDown", jdbc.queryForObject("SELECT COUNT(*) FROM dam_obs.obs_service WHERE status='DOWN'", Long.class));
        data.put("avgLatencyMs", jdbc.queryForObject("SELECT COALESCE(AVG(latency_ms),0) FROM dam_obs.obs_service", BigDecimal.class));
        return Result.success(data);
    }

    @GetMapping("/alert-rules")
    public Result<List<Map<String, Object>>> alertRules() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_obs.obs_alert_rule ORDER BY id DESC"));
    }

    @PostMapping("/alert-rules")
    public Result<Void> createAlertRule(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_obs.obs_alert_rule(name,metric_name,operator,threshold,severity,enabled) VALUES(?,?,?,?,?,?)",
                b.get("name"), b.get("metricName"), b.getOrDefault("operator", ">"), b.getOrDefault("threshold", 0),
                b.getOrDefault("severity", "WARNING"), b.getOrDefault("enabled", true));
        return Result.success();
    }

    @PostMapping("/logs/collect/run")
    public Result<Map<String, Object>> collectLogs() {
        return Result.success(Map.of("collected", logFileCollector.run()));
    }

    @PostMapping("/alerts/evaluate")
    public Result<Map<String, Object>> evaluateAlerts() {
        return Result.success(Map.of("created", alertRuleEvaluator.run()));
    }

    @PostMapping("/collect/run")
    public Result<Map<String, Object>> collect() {
        return Result.success(Map.of("collected", collector.run()));
    }

    @GetMapping("/services")
    public Result<List<Map<String, Object>>> services() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_obs.obs_service ORDER BY id DESC"));
    }

    @PostMapping("/services")
    public Result<Void> createService(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_obs.obs_service(service_name,status,latency_ms,error_rate) VALUES(?,?,?,?)",
                text(b, "serviceName"), textOr(b, "status", "UNKNOWN"), integer(b, "latencyMs"), dec(b, "errorRate"));
        return Result.success();
    }

    @PutMapping("/services/{id}")
    public Result<Void> updateService(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_obs.obs_service SET service_name=?,status=?,latency_ms=?,error_rate=?,last_check_at=CURRENT_TIMESTAMP WHERE id=?",
                text(b, "serviceName"), textOr(b, "status", "UNKNOWN"), integer(b, "latencyMs"), dec(b, "errorRate"), id);
        return Result.success();
    }

    @GetMapping("/tasks")
    public Result<List<Map<String, Object>>> tasks() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_obs.obs_task_run ORDER BY id DESC LIMIT 200"));
    }

    @PostMapping("/tasks")
    public Result<Void> createTask(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_obs.obs_task_run(task_name,status,duration_ms,message) VALUES(?,?,?,?)",
                text(b, "taskName"), textOr(b, "status", "UNKNOWN"), integer(b, "durationMs"), text(b, "message"));
        return Result.success();
    }

    @GetMapping("/logs")
    public Result<List<Map<String, Object>>> logs(@RequestParam(defaultValue = "100") int limit,
                                                  @RequestParam(required = false) String serviceName,
                                                  @RequestParam(required = false) String level,
                                                  @RequestParam(required = false) String keyword) {
        int n = Math.max(1, Math.min(limit, 500));
        StringBuilder sql = new StringBuilder("SELECT * FROM dam_obs.obs_log WHERE 1=1");
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (serviceName != null && !serviceName.isBlank()) { sql.append(" AND service_name=?"); args.add(serviceName); }
        if (level != null && !level.isBlank()) { sql.append(" AND log_level=?"); args.add(level); }
        if (keyword != null && !keyword.isBlank()) { sql.append(" AND message ILIKE ?"); args.add("%" + keyword + "%"); }
        sql.append(" ORDER BY id DESC LIMIT ?"); args.add(n);
        return Result.success(jdbc.queryForList(sql.toString(), args.toArray()));
    }

    @DeleteMapping("/logs")
    public Result<Map<String, Object>> cleanupLogs(@RequestParam(defaultValue = "30") int beforeDays) {
        int days = Math.max(1, Math.min(beforeDays, 3650));
        int deleted = jdbc.update("DELETE FROM dam_obs.obs_log WHERE occurred_at < CURRENT_TIMESTAMP - (? || ' days')::interval", days);
        return Result.success(Map.of("deleted", deleted, "beforeDays", days));
    }

    @PostMapping("/logs")
    public Result<Void> createLog(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_obs.obs_log(service_name,log_level,message) VALUES(?,?,?)",
                text(b, "serviceName"), textOr(b, "logLevel", "INFO"), text(b, "message"));
        return Result.success();
    }

    @GetMapping("/traces")
    public Result<List<Map<String, Object>>> traces(@RequestParam(defaultValue = "100") int limit) {
        int n = Math.max(1, Math.min(limit, 500));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_obs.obs_trace ORDER BY id DESC LIMIT ?", n));
    }

    @GetMapping("/traces/{traceId}")
    public Result<List<Map<String, Object>>> trace(@PathVariable String traceId) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_obs.obs_trace WHERE trace_id=? ORDER BY id", traceId));
    }

    @GetMapping("/traces/{traceId}/tree")
    public Result<List<Map<String, Object>>> traceTree(@PathVariable String traceId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_obs.obs_trace WHERE trace_id=? ORDER BY id", traceId);
        Map<String, Map<String, Object>> bySpan = new java.util.LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            row.put("children", new java.util.ArrayList<Map<String, Object>>());
            String spanId = row.get("span_id") == null ? "span-" + row.get("id") : String.valueOf(row.get("span_id"));
            bySpan.put(spanId, row);
        }
        List<Map<String, Object>> roots = new java.util.ArrayList<>();
        for (Map<String, Object> row : rows) {
            String parent = row.get("parent_span_id") == null ? "" : String.valueOf(row.get("parent_span_id"));
            if (parent.isBlank() || !bySpan.containsKey(parent)) roots.add(row);
            else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) bySpan.get(parent).get("children");
                children.add(row);
            }
        }
        return Result.success(roots);
    }

    @PostMapping("/traces")
    public Result<Void> createTrace(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_obs.obs_trace(trace_id,service_name,span_name,status,duration_ms,parent_span_id,span_id) VALUES(?,?,?,?,?,?,?)",
                text(b, "traceId"), text(b, "serviceName"), text(b, "spanName"), textOr(b, "status", "UNKNOWN"), integer(b, "durationMs"), text(b, "parentSpanId"), text(b, "spanId"));
        return Result.success();
    }

    @GetMapping("/metrics")
    public Result<List<Map<String, Object>>> metrics(@RequestParam(defaultValue = "200") int limit) {
        int n = Math.max(1, Math.min(limit, 1000));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_obs.obs_metric ORDER BY id DESC LIMIT ?", n));
    }

    @GetMapping("/metrics/summary")
    public Result<List<Map<String, Object>>> metricSummary() {
        return Result.success(jdbc.queryForList("""
                SELECT metric_name, COUNT(*) AS samples, AVG(metric_value) AS avg_value,
                       MAX(metric_value) AS max_value, MIN(metric_value) AS min_value,
                       (SELECT metric_value FROM dam_obs.obs_metric m2 WHERE m2.metric_name=m.metric_name ORDER BY id DESC LIMIT 1) AS latest_value
                FROM dam_obs.obs_metric m GROUP BY metric_name ORDER BY metric_name
                """));
    }

    @PostMapping("/metrics")
    public Result<Void> createMetric(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_obs.obs_metric(metric_name,metric_value,unit,labels) VALUES(?,?,?,?)",
                text(b, "metricName"), dec(b, "metricValue"), text(b, "unit"), text(b, "labels"));
        return Result.success();
    }

    @GetMapping("/alerts")
    public Result<List<Map<String, Object>>> alerts() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_obs.obs_alert ORDER BY id DESC LIMIT 200"));
    }

    @PostMapping("/alerts")
    public Result<Void> createAlert(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_obs.obs_alert(title,severity,status,source) VALUES(?,?,?,?)",
                text(b, "title"), textOr(b, "severity", "WARNING"), textOr(b, "status", "OPEN"), text(b, "source"));
        return Result.success();
    }

    @PutMapping("/alerts/{id}/resolve")
    public Result<Void> resolveAlert(@PathVariable long id) {
        jdbc.update("UPDATE dam_obs.obs_alert SET status='RESOLVED',resolved_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    private long count(String table) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }
    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Integer integer(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?0:((Number)v).intValue(); }
    private static BigDecimal dec(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?BigDecimal.ZERO:new BigDecimal(String.valueOf(v)); }
}
