package com.dam.governance.quality.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/quality")
public class QualityClosureController {

    private final JdbcTemplate jdbc;

    public QualityClosureController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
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

    @PostMapping("/issues")
    public Result<Void> createIssue(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dgp.quality_issue(alert_id,title,assignee,status,ticket_id) VALUES(?,?,?,?,?)",
                lng(b, "alertId"), text(b, "title"), text(b, "assignee"), textOr(b, "status", "OPEN"), text(b, "ticketId"));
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
