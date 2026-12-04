package com.dam.service.api.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/data-service")
public class DataApiGovernanceController {

    private final JdbcTemplate jdbc;

    public DataApiGovernanceController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/apis/{apiId}/versions")
    public Result<List<Map<String, Object>>> versions(@PathVariable long apiId) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dsp.data_api_version WHERE api_id=? ORDER BY version DESC", apiId));
    }

    @PostMapping("/apis/{apiId}/versions")
    public Result<Map<String, Object>> createVersion(@PathVariable long apiId, @RequestBody Map<String, Object> b) {
        Integer max = jdbc.queryForObject("SELECT COALESCE(MAX(version),0) FROM dam_dsp.data_api_version WHERE api_id=?", Integer.class, apiId);
        int next = max == null ? 1 : max + 1;
        Long id = jdbc.queryForObject("INSERT INTO dam_dsp.data_api_version(api_id,version,spec_json,status) VALUES(?,?,?,'DRAFT') RETURNING id",
                Long.class, apiId, next, text(b, "specJson"));
        return Result.success(Map.of("id", id, "version", next, "status", "DRAFT"));
    }

    @PostMapping("/apis/{apiId}/versions/{versionId}/publish")
    public Result<Void> publishVersion(@PathVariable long apiId, @PathVariable long versionId) {
        jdbc.update("UPDATE dam_dsp.data_api_version SET status='PUBLISHED',published_at=CURRENT_TIMESTAMP WHERE id=? AND api_id=?", versionId, apiId);
        return Result.success();
    }

    @GetMapping("/apis/{apiId}/quota")
    public Result<Map<String, Object>> quota(@PathVariable long apiId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dsp.data_api_quota WHERE api_id=?", apiId);
        return Result.success(rows.isEmpty() ? Map.of("apiId", apiId, "dailyLimit", 0, "monthlyLimit", 0) : rows.get(0));
    }

    @PutMapping("/apis/{apiId}/quota")
    public Result<Void> saveQuota(@PathVariable long apiId, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dsp.data_api_quota(api_id,daily_limit,monthly_limit,used_today,used_month,status)
                VALUES(?,?,?,?,?,?)
                ON CONFLICT (api_id) DO UPDATE SET daily_limit=EXCLUDED.daily_limit,
                  monthly_limit=EXCLUDED.monthly_limit,status=EXCLUDED.status,updated_at=CURRENT_TIMESTAMP
                """, apiId, lng(b, "dailyLimit"), lng(b, "monthlyLimit"), lng(b, "usedToday"), lng(b, "usedMonth"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @GetMapping("/sdk")
    public Result<Map<String, Object>> sdk() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("language", "JavaScript/Java");
        data.put("auth", "API Key or platform token");
        data.put("basePath", "/open-api/v1");
        data.put("apis", jdbc.queryForList("SELECT api_code,api_name,path,method,status FROM dam_dsp.data_api WHERE deleted_at IS NULL ORDER BY id"));
        return Result.success(data);
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?0L:((Number)v).longValue(); }
}
