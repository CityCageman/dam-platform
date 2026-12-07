package com.dam.platform.scheduler.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/scheduler")
public class SchedulerOpsController {

    private final JdbcTemplate jdbc;
    private final com.dam.platform.scheduler.service.SchedulerService schedulerService;

    public SchedulerOpsController(JdbcTemplate jdbc,
                                  com.dam.platform.scheduler.service.SchedulerService schedulerService) {
        this.jdbc = jdbc;
        this.schedulerService = schedulerService;
    }

    @GetMapping("/backfills")
    public Result<List<Map<String, Object>>> backfills() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.schedule_backfill ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/jobs/{jobId}/backfill")
    public Result<Void> createBackfill(@PathVariable long jobId, @RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.schedule_backfill(job_id,start_date,end_date,status,created_by) VALUES(?,?::date,?::date,?,?)",
                jobId, text(b, "startDate"), text(b, "endDate"), textOr(b, "status", "PENDING"), text(b, "createdBy"));
        return Result.success();
    }

    @PostMapping("/backfills/{id}/execute")
    public Result<Map<String, Object>> executeBackfill(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dpm.schedule_backfill WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "补数据记录不存在");
        Long jobId = ((Number) rows.get(0).get("job_id")).longValue();
        jdbc.update("UPDATE dam_dpm.schedule_backfill SET status='RUNNING' WHERE id=?", id);
        Map<String, Object> run = schedulerService.triggerJob(jobId);
        return Result.success(Map.of("backfillId", id, "jobId", jobId, "run", run));
    }

    @GetMapping("/calendar/next")
    public Result<List<String>> nextRuns(@RequestParam String cron,
                                         @RequestParam(defaultValue = "5") int count) {
        int n = Math.min(Math.max(count, 1), 50);
        try {
            org.springframework.scheduling.support.CronExpression expression =
                    org.springframework.scheduling.support.CronExpression.parse(cron);
            java.time.LocalDateTime cursor = java.time.LocalDateTime.now();
            List<String> result = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                cursor = expression.next(cursor);
                if (cursor == null) break;
                result.add(cursor.toString());
            }
            return Result.success(result);
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "Cron 表达式不合法");
        }
    }

    @PostMapping("/backfills/{id}/status")
    public Result<Void> updateBackfill(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dpm.schedule_backfill SET status=?,finished_at=CASE WHEN ? IN ('SUCCESS','FAILED') THEN CURRENT_TIMESTAMP ELSE NULL END WHERE id=?",
                textOr(b, "status", "PENDING"), textOr(b, "status", "PENDING"), id);
        return Result.success();
    }

    @GetMapping("/calendars")
    public Result<List<Map<String, Object>>> calendars() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.schedule_calendar ORDER BY id DESC"));
    }

    @PostMapping("/calendars")
    public Result<Void> createCalendar(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.schedule_calendar(calendar_code,name,timezone,workdays,status) VALUES(?,?,?,?,?)",
                text(b, "calendarCode"), text(b, "name"), textOr(b, "timezone", "Asia/Shanghai"), text(b, "workdays"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @GetMapping("/sla")
    public Result<List<Map<String, Object>>> sla() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.schedule_sla ORDER BY id DESC"));
    }

    @PostMapping("/sla")
    public Result<Void> saveSla(@RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dpm.schedule_sla(job_id,expected_minutes,alert_channel,enabled)
                VALUES(?,?,?,?)
                ON CONFLICT (job_id) DO UPDATE SET expected_minutes=EXCLUDED.expected_minutes,
                  alert_channel=EXCLUDED.alert_channel,enabled=EXCLUDED.enabled
                """, lng(b, "jobId"), integer(b, "expectedMinutes"), text(b, "alertChannel"), bool(b, "enabled"));
        return Result.success();
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
    private static Integer integer(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?60:((Number)v).intValue(); }
    private static boolean bool(Map<String,Object> b, String k) { Object v=b.get(k); return v==null || Boolean.parseBoolean(String.valueOf(v)); }
}
