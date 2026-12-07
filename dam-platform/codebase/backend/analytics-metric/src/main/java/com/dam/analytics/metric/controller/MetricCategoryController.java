package com.dam.analytics.metric.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/metrics/categories")
public class MetricCategoryController {

    private final JdbcTemplate jdbc;

    public MetricCategoryController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> tree() {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dan.metric_category WHERE status='ACTIVE' ORDER BY sort_order,id");
        Map<Long, Map<String, Object>> index = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            row.put("children", new ArrayList<>());
            index.put(((Number) row.get("id")).longValue(), row);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Long parent = row.get("parent_id") == null ? null : ((Number) row.get("parent_id")).longValue();
            if (parent != null && index.containsKey(parent)) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) index.get(parent).get("children");
                children.add(row);
            } else roots.add(row);
        }
        return Result.success(roots);
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.metric_category(parent_id,code,name,sort_order,status) VALUES(?,?,?,?,?)",
                b.get("parentId"), b.get("code"), b.get("name"), b.getOrDefault("sortOrder", 0), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("UPDATE dam_dan.metric_category SET status='DELETED' WHERE id=?", id);
        return Result.success();
    }
}
