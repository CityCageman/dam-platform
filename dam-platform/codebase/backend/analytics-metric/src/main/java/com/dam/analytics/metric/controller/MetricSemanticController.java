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

    @DeleteMapping("/semantic-models/{id}")
    public Result<Void> deleteModel(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dan.metric_semantic_model WHERE id=?", id);
        return Result.success();
    }
}
