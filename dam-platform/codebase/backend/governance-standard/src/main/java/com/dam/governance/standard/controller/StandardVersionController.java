package com.dam.governance.standard.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/standard")
public class StandardVersionController {

    private final JdbcTemplate jdbc;

    public StandardVersionController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/{standardId}/versions")
    public Result<List<Map<String, Object>>> versions(@PathVariable long standardId) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.standard_version WHERE standard_id=? ORDER BY version DESC", standardId));
    }

    @PostMapping("/{standardId}/versions")
    public Result<Map<String, Object>> snapshot(@PathVariable long standardId) {
        Integer max = jdbc.queryForObject("SELECT COALESCE(MAX(version),0) FROM dam_dgp.standard_version WHERE standard_id=?", Integer.class, standardId);
        int next = max == null ? 1 : max + 1;
        String snapshot = jdbc.queryForObject("""
                SELECT COALESCE(json_agg(row_to_json(t)), '[]'::json)::text
                FROM dam_dgp.standard_code_value t WHERE code_table_id=?
                """, String.class, standardId);
        Long id = jdbc.queryForObject("INSERT INTO dam_dgp.standard_version(standard_id,version,snapshot_json,status) VALUES(?,?,?,'DRAFT') RETURNING id",
                Long.class, standardId, next, snapshot);
        return Result.success(Map.of("id", id, "version", next));
    }

    @PostMapping("/{standardId}/versions/{versionId}/publish")
    public Result<Void> publish(@PathVariable long standardId, @PathVariable long versionId) {
        jdbc.update("UPDATE dam_dgp.standard_version SET status='PUBLISHED',published_at=CURRENT_TIMESTAMP WHERE id=? AND standard_id=?", versionId, standardId);
        return Result.success();
    }
}
