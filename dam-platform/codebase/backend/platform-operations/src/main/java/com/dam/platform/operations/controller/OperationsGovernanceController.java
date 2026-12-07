package com.dam.platform.operations.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/operations")
public class OperationsGovernanceController {

    private final JdbcTemplate jdbc;

    public OperationsGovernanceController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/oncall")
    public Result<List<Map<String, Object>>> oncall() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.ops_oncall ORDER BY start_time DESC LIMIT 500"));
    }

    @PostMapping("/oncall")
    public Result<Void> createOncall(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.ops_oncall(team_name,person_name,start_time,end_time,status) VALUES(?,?,?::timestamp,?::timestamp,?)",
                b.get("teamName"), b.get("personName"), b.get("startTime"), b.get("endTime"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @GetMapping("/alerts")
    public Result<List<Map<String, Object>>> alerts(@RequestParam(required = false) String status) {
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.ops_alert ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.ops_alert WHERE status=? ORDER BY id DESC LIMIT 500", status));
    }

    @PostMapping("/alerts")
    public Result<Void> createAlert(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.ops_alert(title,severity,status,source) VALUES(?,?,?,?)",
                b.get("title"), b.getOrDefault("severity", "WARNING"), b.getOrDefault("status", "OPEN"), b.get("source"));
        return Result.success();
    }

    @PostMapping("/alerts/{id}/resolve")
    public Result<Void> resolve(@PathVariable long id) {
        jdbc.update("UPDATE dam_dpm.ops_alert SET status='RESOLVED',resolved_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/costs")
    public Result<List<Map<String, Object>>> costs() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.ops_cost ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/costs")
    public Result<Void> createCost(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.ops_cost(resource_type,amount,period,team,project) VALUES(?,?,?,?,?)",
                b.get("resourceType"), dec(b.get("amount")), b.get("period"), b.get("team"), b.get("project"));
        return Result.success();
    }

    @GetMapping("/cost-summary")
    public Result<Map<String, Object>> costSummary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalCost", jdbc.queryForObject("SELECT COALESCE(SUM(amount),0) FROM dam_dpm.ops_cost", BigDecimal.class));
        data.put("byPeriod", jdbc.queryForList("SELECT period,SUM(amount) AS total FROM dam_dpm.ops_cost GROUP BY period ORDER BY period DESC LIMIT 24"));
        data.put("byTeam", jdbc.queryForList("SELECT COALESCE(team,'未分摊') AS team,SUM(amount) AS total FROM dam_dpm.ops_cost GROUP BY team ORDER BY total DESC"));
        data.put("byProject", jdbc.queryForList("SELECT COALESCE(project,'未分摊') AS project,SUM(amount) AS total FROM dam_dpm.ops_cost GROUP BY project ORDER BY total DESC"));
        return Result.success(data);
    }

    private static BigDecimal dec(Object v) { return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v)); }
}
