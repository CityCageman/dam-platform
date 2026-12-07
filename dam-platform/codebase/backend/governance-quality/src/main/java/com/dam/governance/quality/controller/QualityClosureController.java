package com.dam.governance.quality.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.nio.charset.StandardCharsets;

import java.util.*;

@RestController
@RequestMapping("/api/quality")
public class QualityClosureController {

    private final JdbcTemplate jdbc;
    private final com.dam.governance.quality.service.QualitySlaEscalator escalator;

    public QualityClosureController(JdbcTemplate jdbc, com.dam.governance.quality.service.QualitySlaEscalator escalator) {
        this.jdbc = jdbc;
        this.escalator = escalator;
    }

    @GetMapping("/alerts")
    public Result<List<Map<String, Object>>> alerts(@RequestParam(required = false) String status) {
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.quality_alert ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.quality_alert WHERE status=? ORDER BY id DESC LIMIT 500", status));
    }

    @PostMapping("/alerts")
    public Result<Void> createAlert(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dgp.quality_alert(rule_id,rule_name,score,severity,status,message) VALUES(?,?,?,?,?,?)",
                lng(b, "ruleId"), text(b, "ruleName"), dec(b, "score"), textOr(b, "severity", "WARNING"), textOr(b, "status", "OPEN"), text(b, "message"));
        try {
            jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?,?, 'UNREAD')",
                    "质量告警: " + textOr(b, "ruleName", "未知规则"), text(b, "message"),
                    "ERROR".equalsIgnoreCase(String.valueOf(b.getOrDefault("severity", "WARNING"))) ? "ERROR" : "WARNING");
        } catch (Exception ignored) { }
        return Result.success();
    }

    @PostMapping("/alerts/{id}/resolve")
    public Result<Void> resolveAlert(@PathVariable long id) {
        jdbc.update("UPDATE dam_dgp.quality_alert SET status='RESOLVED',resolved_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/issues")
    public Result<List<Map<String, Object>>> issues(@RequestParam(required = false) String status) {
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.quality_issue ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.quality_issue WHERE status=? ORDER BY id DESC LIMIT 500", status));
    }

    @GetMapping("/sla-config")
    public Result<List<Map<String, Object>>> slaConfig() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.quality_sla_config ORDER BY days"));
    }

    @PutMapping("/sla-config/{severity}")
    public Result<Void> saveSlaConfig(@PathVariable String severity, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dgp.quality_sla_config(severity,days,updated_at) VALUES(?,?,CURRENT_TIMESTAMP)
                ON CONFLICT (severity) DO UPDATE SET days=EXCLUDED.days,updated_at=CURRENT_TIMESTAMP
                """, severity, b.getOrDefault("days", 3));
        return Result.success();
    }

    @PostMapping("/sla/run")
    public Result<Map<String, Object>> runSla() {
        return Result.success(Map.of("escalated", escalator.run()));
    }

    @GetMapping("/issues/overdue")
    public Result<List<Map<String, Object>>> overdueIssues() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.quality_issue WHERE status='OPEN' AND due_at < CURRENT_TIMESTAMP ORDER BY due_at"));
    }

    @PostMapping("/issues")
    public Result<Void> createIssue(@RequestBody Map<String, Object> b) {
        String assignee = text(b, "assignee");
        if (assignee == null || assignee.isBlank()) assignee = "data_ops";
        String severity = textOr(b, "severity", "WARNING");
        Integer days = 3;
        try {
            List<Map<String, Object>> cfg = jdbc.queryForList("SELECT days FROM dam_dgp.quality_sla_config WHERE severity=?", severity.toUpperCase());
            if (!cfg.isEmpty() && cfg.get(0).get("days") instanceof Number n) days = n.intValue();
        } catch (Exception ignored) { }
        jdbc.update("INSERT INTO dam_dgp.quality_issue(alert_id,title,assignee,status,ticket_id,due_at) VALUES(?,?,?,?,?,CURRENT_TIMESTAMP + (? || ' days')::interval)",
                lng(b, "alertId"), text(b, "title"), assignee, textOr(b, "status", "OPEN"), text(b, "ticketId"), days);
        try {
            jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?, 'WARNING', 'UNREAD')",
                    "质量整改派单", textOr(b, "title", "质量问题") + " -> " + assignee);
        } catch (Exception ignored) { }
        return Result.success();
    }

    @PostMapping("/issues/{id}/assign")
    public Result<Void> assign(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dgp.quality_issue SET assignee=? WHERE id=?", text(b, "assignee"), id);
        return Result.success();
    }

    @PostMapping("/issues/{id}/close")
    public Result<Void> close(@PathVariable long id) {
        jdbc.update("UPDATE dam_dgp.quality_issue SET status='CLOSED',closed_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/rule-templates")
    public Result<List<Map<String, Object>>> templates() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.quality_rule_template WHERE status='ACTIVE' ORDER BY id"));
    }

    @PostMapping("/rule-templates")
    public Result<Void> createTemplate(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dgp.quality_rule_template(name,rule_type,description,config_json,status) VALUES(?,?,?,?,?)",
                b.get("name"), b.get("ruleType"), b.get("description"), b.get("configJson"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/rule-templates/{id}/instantiate")
    public Result<Map<String, Object>> instantiateTemplate(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dgp.quality_rule_template WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "模板不存在");
        Map<String, Object> tpl = rows.get(0);
        String code = "TPL-" + id + "-" + System.currentTimeMillis();
        String expression = null;
        try {
            com.fasterxml.jackson.databind.JsonNode cfg = new com.fasterxml.jackson.databind.ObjectMapper().readTree(String.valueOf(tpl.get("config_json")));
            expression = cfg.path("expression").asText(null);
        } catch (Exception ignored) { }
        String targetColumn = b == null || b.get("targetColumn") == null ? null : String.valueOf(b.get("targetColumn"));
        if (expression != null && targetColumn != null && targetColumn.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            expression = expression.replace("column", targetColumn);
        }
        jdbc.update("""
                INSERT INTO dam_dgp.metadata_quality_rule(rule_code,rule_type,rule_level,target_table_id,target_column,rule_expression,severity,description,status,created_at,created_by,updated_at,updated_by)
                VALUES(?,?,'NORMAL',?,?,?,?,?,1,CURRENT_TIMESTAMP,'system',CURRENT_TIMESTAMP,'system')
                """, code, tpl.get("rule_type"), b == null ? null : b.get("targetTableId"),
                targetColumn, expression, tpl.get("name"), tpl.get("description"));
        return Result.success(Map.of("ruleCode", code, "templateId", id));
    }

    @GetMapping("/rule-templates/{id}/apply")
    public Result<Map<String, Object>> applyTemplate(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dgp.quality_rule_template WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "模板不存在");
        return Result.success(Map.of("template", rows.get(0), "ruleType", rows.get(0).get("rule_type"),
                "configJson", rows.get(0).get("config_json")));
    }

    @GetMapping("/closure-report/export")
    public ResponseEntity<byte[]> exportReport() {
        List<Map<String, Object>> alerts = jdbc.queryForList("SELECT * FROM dam_dgp.quality_alert ORDER BY id DESC LIMIT 1000");
        List<Map<String, Object>> issues = jdbc.queryForList("SELECT * FROM dam_dgp.quality_issue ORDER BY id DESC LIMIT 1000");
        StringBuilder csv = new StringBuilder();
        csv.append("type,id,title,status,severity,owner,created_at\n");
        for (Map<String, Object> row : alerts) {
            csv.append("ALERT,").append(row.get("id")).append(',')
                    .append(escape(row.get("rule_name"))).append(',')
                    .append(escape(row.get("status"))).append(',')
                    .append(escape(row.get("severity"))).append(",,")
                    .append(escape(row.get("created_at"))).append('\n');
        }
        for (Map<String, Object> row : issues) {
            csv.append("ISSUE,").append(row.get("id")).append(',')
                    .append(escape(row.get("title"))).append(',')
                    .append(escape(row.get("status"))).append(",,")
                    .append(escape(row.get("assignee"))).append(',')
                    .append(escape(row.get("created_at"))).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quality-closure.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String escape(Object value) {
        if (value == null) return "";
        String s = String.valueOf(value);
        return s.contains(",") || s.contains("\"") ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }

    @GetMapping("/closure-report")
    public Result<Map<String, Object>> report() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("openAlerts", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dgp.quality_alert WHERE status='OPEN'", Long.class));
        data.put("resolvedAlerts", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dgp.quality_alert WHERE status='RESOLVED'", Long.class));
        data.put("openIssues", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dgp.quality_issue WHERE status='OPEN'", Long.class));
        data.put("closedIssues", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dgp.quality_issue WHERE status='CLOSED'", Long.class));
        data.put("recentAlerts", jdbc.queryForList("SELECT * FROM dam_dgp.quality_alert ORDER BY id DESC LIMIT 10"));
        data.put("recentIssues", jdbc.queryForList("SELECT * FROM dam_dgp.quality_issue ORDER BY id DESC LIMIT 10"));
        return Result.success(data);
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
    private static java.math.BigDecimal dec(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?java.math.BigDecimal.ZERO:new java.math.BigDecimal(String.valueOf(v)); }
}
