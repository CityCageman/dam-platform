package com.dam.analytics.metric.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/metrics/formulas")
public class MetricFormulaController {

    private final JdbcTemplate jdbc;

    public MetricFormulaController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) String metricCode) {
        if (metricCode == null || metricCode.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.metric_formula ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.metric_formula WHERE metric_code=? ORDER BY id DESC", metricCode));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        String expression = b.get("expression") == null ? null : String.valueOf(b.get("expression"));
        if (expression == null || expression.isBlank()) throw new com.dam.platform.common.exception.BusinessException(400, "expression 不能为空");
        if (expression.contains(";")) throw new com.dam.platform.common.exception.BusinessException(400, "公式不允许包含分号");
        jdbc.update("INSERT INTO dam_dan.metric_formula(metric_code,name,expression,variables_json,status) VALUES(?,?,?,?,?)",
                b.get("metricCode"), b.get("name"), expression, b.get("variablesJson"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dan.metric_formula WHERE id=?", id);
        return Result.success();
    }
}
