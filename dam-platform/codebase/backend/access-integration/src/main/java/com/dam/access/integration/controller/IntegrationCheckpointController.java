package com.dam.access.integration.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/integration")
public class IntegrationCheckpointController {

    private final JdbcTemplate jdbc;

    public IntegrationCheckpointController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/jobs/{jobId}/checkpoint")
    public Result<Map<String, Object>> checkpoint(@PathVariable long jobId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dap.integration_checkpoint WHERE job_id=?", jobId);
        return Result.success(rows.isEmpty() ? Map.of("jobId", jobId, "cursorValue", null) : rows.get(0));
    }

    @PutMapping("/jobs/{jobId}/checkpoint")
    public Result<Void> saveCheckpoint(@PathVariable long jobId, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dap.integration_checkpoint(job_id,source_type,cursor_value,updated_at)
                VALUES(?,?,?,CURRENT_TIMESTAMP)
                ON CONFLICT (job_id) DO UPDATE
                SET source_type=EXCLUDED.source_type,cursor_value=EXCLUDED.cursor_value,updated_at=CURRENT_TIMESTAMP
                """, jobId, text(b, "sourceType"), text(b, "cursorValue"));
        return Result.success();
    }

    @GetMapping("/jobs/{jobId}/validations")
    public Result<List<Map<String, Object>>> validations(@PathVariable long jobId) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dap.integration_validation WHERE job_id=? ORDER BY id DESC LIMIT 500", jobId));
    }

    @PostMapping("/jobs/{jobId}/validations")
    public Result<Void> createValidation(@PathVariable long jobId, @RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dap.integration_validation(job_id,run_id,rule_name,expected_value,actual_value,status,message) VALUES(?,?,?,?,?,?,?)",
                jobId, lng(b, "runId"), text(b, "ruleName"), text(b, "expectedValue"), text(b, "actualValue"),
                textOr(b, "status", "PENDING"), text(b, "message"));
        return Result.success();
    }

    @PostMapping("/validations/{id}/status")
    public Result<Void> updateValidation(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dap.integration_validation SET status=?,actual_value=?,message=? WHERE id=?",
                textOr(b, "status", "PENDING"), text(b, "actualValue"), text(b, "message"), id);
        return Result.success();
    }

    @GetMapping("/checkpoints")
    public Result<List<Map<String, Object>>> checkpoints() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dap.integration_checkpoint ORDER BY updated_at DESC LIMIT 500"));
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
}
