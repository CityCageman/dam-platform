package com.dam.governance.standard.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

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

    @GetMapping("/{standardId}/versions/{versionId}/diff/{otherVersionId}")
    public Result<Map<String, Object>> diff(@PathVariable long standardId,
                                            @PathVariable long versionId,
                                            @PathVariable long otherVersionId) {
        String a = snapshot(standardId, versionId);
        String b = snapshot(standardId, otherVersionId);
        Map<String, Map<String, Object>> left = index(a);
        Map<String, Map<String, Object>> right = index(b);
        List<Map<String, Object>> added = new ArrayList<>();
        List<Map<String, Object>> removed = new ArrayList<>();
        List<Map<String, Object>> changed = new ArrayList<>();
        for (String key : right.keySet()) {
            if (!left.containsKey(key)) added.add(right.get(key));
            else if (!left.get(key).equals(right.get(key))) {
                changed.add(Map.of("key", key, "before", left.get(key), "after", right.get(key)));
            }
        }
        for (String key : left.keySet()) if (!right.containsKey(key)) removed.add(left.get(key));
        return Result.success(Map.of("added", added, "removed", removed, "changed", changed));
    }

    private String snapshot(long standardId, long versionId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT snapshot_json FROM dam_dgp.standard_version WHERE id=? AND standard_id=?", versionId, standardId);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "版本不存在");
        return rows.get(0).get("snapshot_json") == null ? "[]" : String.valueOf(rows.get(0).get("snapshot_json"));
    }

    private Map<String, Map<String, Object>> index(String json) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<Map<String, Object>> rows = mapper.readValue(json, new com.fasterxml.jackson.core.type.TypeReference<>() {});
            Map<String, Map<String, Object>> result = new java.util.LinkedHashMap<>();
            for (Map<String, Object> row : rows) {
                String key = row.get("id") == null ? String.valueOf(row.get("code_value")) : String.valueOf(row.get("id"));
                result.put(key, row);
            }
            return result;
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "版本快照不是合法 JSON");
        }
    }

    @Transactional
    @PostMapping("/{standardId}/versions/{versionId}/rollback")
    public Result<Map<String, Object>> rollback(@PathVariable long standardId, @PathVariable long versionId) {
        String snapshot = snapshot(standardId, versionId);
        jdbc.update("DELETE FROM dam_dgp.standard_code_value WHERE code_table_id=?", standardId);
        jdbc.update("""
                INSERT INTO dam_dgp.standard_code_value
                SELECT * FROM json_populate_recordset(null::dam_dgp.standard_code_value, ?::json)
                """, snapshot);
        Integer max = jdbc.queryForObject("SELECT COALESCE(MAX(version),0) FROM dam_dgp.standard_version WHERE standard_id=?", Integer.class, standardId);
        int next = (max == null ? 1 : max + 1);
        Long id = jdbc.queryForObject("INSERT INTO dam_dgp.standard_version(standard_id,version,snapshot_json,status) VALUES(?,?,?,'ROLLED_BACK') RETURNING id",
                Long.class, standardId, next, snapshot);
        return Result.success(Map.of("versionId", id, "version", next, "status", "ROLLED_BACK"));
    }

    @PostMapping("/{standardId}/versions/{versionId}/publish")
    public Result<Void> publish(@PathVariable long standardId, @PathVariable long versionId) {
        jdbc.update("UPDATE dam_dgp.standard_version SET status='PUBLISHED',published_at=CURRENT_TIMESTAMP WHERE id=? AND standard_id=?", versionId, standardId);
        return Result.success();
    }
}
