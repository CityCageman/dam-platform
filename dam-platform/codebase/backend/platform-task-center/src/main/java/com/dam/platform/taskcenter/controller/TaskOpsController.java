package com.dam.platform.taskcenter.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/task-center")
public class TaskOpsController {

    private final JdbcTemplate jdbc;

    public TaskOpsController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/calendars")
    public Result<List<Map<String, Object>>> calendars() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.task_calendar ORDER BY id DESC"));
    }

    @PostMapping("/calendars")
    public Result<Void> createCalendar(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.task_calendar(calendar_code,name,timezone,workdays,status) VALUES(?,?,?,?,?)",
                text(b, "calendarCode"), text(b, "name"), textOr(b, "timezone", "Asia/Shanghai"), text(b, "workdays"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @GetMapping("/alerts")
    public Result<List<Map<String, Object>>> alerts(@RequestParam(required = false) String status) {
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.task_alert ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.task_alert WHERE status=? ORDER BY id DESC LIMIT 500", status));
    }

    @GetMapping("/dependencies")
    public Result<List<Map<String, Object>>> dependencies(@RequestParam(required = false) Long taskId) {
        if (taskId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.task_dependency ORDER BY id DESC"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.task_dependency WHERE task_id=?", taskId));
    }

    @PostMapping("/dependencies")
    public Result<Void> addDependency(@RequestBody Map<String, Object> b) {
        Long taskId = b.get("taskId") == null ? null : ((Number) b.get("taskId")).longValue();
        Long dependsOn = b.get("dependsOnTaskId") == null ? null : ((Number) b.get("dependsOnTaskId")).longValue();
        if (taskId == null || dependsOn == null || taskId.equals(dependsOn)) throw new com.dam.platform.common.exception.BusinessException(400, "任务依赖不合法");
        if (jdbc.queryForObject("SELECT COUNT(*) FROM dam_dpm.task_dependency WHERE task_id=? AND depends_on_task_id=?", Integer.class, dependsOn, taskId) > 0) {
            throw new com.dam.platform.common.exception.BusinessException(400, "依赖成环");
        }
        jdbc.update("INSERT INTO dam_dpm.task_dependency(task_id,depends_on_task_id) VALUES(?,?) ON CONFLICT DO NOTHING", taskId, dependsOn);
        return Result.success();
    }

    @DeleteMapping("/dependencies/{id}")
    public Result<Void> deleteDependency(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dpm.task_dependency WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/slas")
    public Result<List<Map<String, Object>>> slas() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.task_sla ORDER BY id DESC"));
    }

    @PostMapping("/slas")
    public Result<Void> saveSla(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.task_sla(task_name,priority,expected_minutes,alert_channel,enabled) VALUES(?,?,?,?,?)",
                b.get("taskName"), b.getOrDefault("priority", "NORMAL"), b.getOrDefault("expectedMinutes", 60),
                b.get("alertChannel"), b.getOrDefault("enabled", true));
        return Result.success();
    }

    @DeleteMapping("/slas/{id}")
    public Result<Void> deleteSla(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dpm.task_sla WHERE id=?", id);
        return Result.success();
    }

    @PostMapping("/alerts")
    public Result<Void> createAlert(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.task_alert(task_instance_id,task_name,severity,status,message) VALUES(?,?,?,?,?)",
                lng(b, "taskInstanceId"), text(b, "taskName"), textOr(b, "severity", "WARNING"), textOr(b, "status", "OPEN"), text(b, "message"));
        return Result.success();
    }

    @PostMapping("/alerts/{id}/resolve")
    public Result<Void> resolve(@PathVariable long id) {
        jdbc.update("UPDATE dam_dpm.task_alert SET status='RESOLVED',resolved_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
}
