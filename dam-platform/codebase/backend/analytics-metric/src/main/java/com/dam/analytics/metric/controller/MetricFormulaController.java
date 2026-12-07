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

    @PostMapping("/{id}/evaluate")
    public Result<Map<String, Object>> evaluate(@PathVariable long id, @RequestBody Map<String, Object> variables) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dan.metric_formula WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "公式不存在");
        String expression = String.valueOf(rows.get(0).get("expression"));
        if (!expression.matches("[A-Za-z0-9_+\\-*/(). ]+")) throw new com.dam.platform.common.exception.BusinessException(400, "公式包含非法字符");
        org.springframework.expression.spel.support.StandardEvaluationContext ctx = new org.springframework.expression.spel.support.StandardEvaluationContext();
        for (Map.Entry<String, Object> e : variables.entrySet()) ctx.setVariable(e.getKey(), e.getValue());
        try {
            String spel = expression.replaceAll("\\b([A-Za-z_][A-Za-z0-9_]*)\\b", "#$1");
            Object value = new org.springframework.expression.spel.standard.SpelExpressionParser().parseExpression(spel).getValue(ctx);
            return Result.success(Map.of("formulaId", id, "expression", expression, "value", value));
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "公式计算失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dan.metric_formula WHERE id=?", id);
        return Result.success();
    }
}
