package com.dam.governance.lineage.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/lineage/versions")
public class LineageVersionController {
    private final JdbcTemplate jdbc;
    public LineageVersionController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT id,version_name,created_by,created_at FROM dam_dgp.lineage_version ORDER BY id DESC LIMIT 200"));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        Integer present = jdbc.queryForObject("SELECT CASE WHEN to_regclass('dam_dgp.metadata_lineage') IS NULL THEN 0 ELSE 1 END", Integer.class);
        String snapshot = present != null && present == 1
                ? jdbc.queryForObject("SELECT COALESCE(json_agg(row_to_json(t)), '[]'::json)::text FROM dam_dgp.metadata_lineage t", String.class)
                : "[]";
        jdbc.update("INSERT INTO dam_dgp.lineage_version(version_name,snapshot_json,created_by) VALUES(?,?,?)",
                b.get("versionName"), snapshot, b.get("createdBy"));
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable long id) {
        return Result.success(jdbc.queryForMap("SELECT * FROM dam_dgp.lineage_version WHERE id=?", id));
    }
}
