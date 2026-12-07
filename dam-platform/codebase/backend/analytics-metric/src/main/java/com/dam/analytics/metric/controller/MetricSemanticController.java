package com.dam.analytics.metric.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/metrics")
public class MetricSemanticController {

    private final JdbcTemplate jdbc;

    public MetricSemanticController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/time-grains")
    public Result<List<Map<String, Object>>> grains() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.metric_time_grain ORDER BY id"));
    }

    @PostMapping("/time-grains")
    public Result<Void> createGrain(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.metric_time_grain(code,name,expression,status) VALUES(?,?,?,?)",
                b.get("code"), b.get("name"), b.get("expression"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @DeleteMapping("/time-grains/{id}")
    public Result<Void> deleteGrain(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dan.metric_time_grain WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/semantic-models")
    public Result<List<Map<String, Object>>> models() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.metric_semantic_model ORDER BY id DESC"));
    }

    @PostMapping("/semantic-models")
    public Result<Void> createModel(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.metric_semantic_model(name,description,model_json,status) VALUES(?,?,?,?)",
                b.get("name"), b.get("description"), b.get("modelJson"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/semantic-models/{id}/query")
    public Result<Map<String, Object>> queryModel(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dan.metric_semantic_model WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "语义模型不存在");
        com.fasterxml.jackson.databind.JsonNode model;
        try {
            model = new com.fasterxml.jackson.databind.ObjectMapper().readTree(String.valueOf(rows.get(0).get("model_json")));
        } catch (Exception e) { throw new com.dam.platform.common.exception.BusinessException(400, "模型 JSON 不合法"); }
        String table = model.path("table").asText();
        if (!table.matches("[A-Za-z_][A-Za-z0-9_.]*")) throw new com.dam.platform.common.exception.BusinessException(400, "表名不合法");
        List<String> dims = new ArrayList<>();
        if (b != null && b.get("dimensions") instanceof List<?> list) for (Object o : list) dims.add(String.valueOf(o));
        List<String> select = new ArrayList<>();
        List<String> group = new ArrayList<>();
        for (String dim : dims) {
            String column = model.path("dimensions").path(dim).asText(dim);
            if (!column.matches("[A-Za-z_][A-Za-z0-9_]*")) throw new com.dam.platform.common.exception.BusinessException(400, "维度不合法");
            select.add(column + " AS " + dim); group.add(column);
        }
        if (b != null && b.get("timeGrain") != null) {
            List<Map<String, Object>> grains = jdbc.queryForList("SELECT * FROM dam_dan.metric_time_grain WHERE code=?", String.valueOf(b.get("timeGrain")));
            if (grains.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(400, "时间粒度不存在");
            String expr = String.valueOf(grains.get(0).get("expression"));
            if (expr.contains(";") || expr.contains("--")) throw new com.dam.platform.common.exception.BusinessException(400, "时间粒度表达式不合法");
            select.add(expr + " AS time_grain"); group.add(expr);
        }
        var metrics = model.path("metrics");
        metrics.fieldNames().forEachRemaining(name -> {
            String expr = metrics.path(name).asText();
            if (expr.contains(";") || expr.contains("--")) throw new com.dam.platform.common.exception.BusinessException(400, "时间粒度表达式不合法");
            select.add(expr + " AS " + name);
        });
        if (select.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(400, "模型没有指标");
        String sql = "SELECT " + String.join(",", select) + " FROM " + table
                + (group.isEmpty() ? "" : " GROUP BY " + String.join(",", group)) + " ORDER BY 1";
        return Result.success(Map.of("sql", sql, "rows", jdbc.queryForList(sql), "rowCount", jdbc.queryForList(sql).size()));
    }

    @DeleteMapping("/semantic-models/{id}")
    public Result<Void> deleteModel(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dan.metric_semantic_model WHERE id=?", id);
        return Result.success();
    }
}
