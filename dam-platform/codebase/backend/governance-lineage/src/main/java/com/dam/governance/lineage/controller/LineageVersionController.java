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

    @GetMapping("/{id}/diff/{otherId}")
    public Result<Map<String, Object>> diff(@PathVariable long id, @PathVariable long otherId) {
        String a = snapshot(id), b = snapshot(otherId);
        Map<String, Map<String, Object>> left = index(a), right = index(b);
        List<Map<String, Object>> added = new ArrayList<>();
        List<Map<String, Object>> removed = new ArrayList<>();
        for (String key : right.keySet()) if (!left.containsKey(key)) added.add(right.get(key));
        for (String key : left.keySet()) if (!right.containsKey(key)) removed.add(left.get(key));
        return Result.success(Map.of("added", added, "removed", removed, "addedCount", added.size(), "removedCount", removed.size()));
    }

    private String snapshot(long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT snapshot_json FROM dam_dgp.lineage_version WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "血缘版本不存在");
        return rows.get(0).get("snapshot_json") == null ? "[]" : String.valueOf(rows.get(0).get("snapshot_json"));
    }

    private Map<String, Map<String, Object>> index(String json) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<Map<String, Object>> rows = mapper.readValue(json, new com.fasterxml.jackson.core.type.TypeReference<>() {});
            Map<String, Map<String, Object>> result = new LinkedHashMap<>();
            for (Map<String, Object> row : rows) {
                String key = String.valueOf(row.getOrDefault("id",
                        String.valueOf(row.getOrDefault("source_id", "")) + "->" + String.valueOf(row.getOrDefault("target_id", ""))));
                result.put(key, row);
            }
            return result;
        } catch (Exception e) { return Map.of(); }
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable long id) {
        return Result.success(jdbc.queryForMap("SELECT * FROM dam_dgp.lineage_version WHERE id=?", id));
    }
}
