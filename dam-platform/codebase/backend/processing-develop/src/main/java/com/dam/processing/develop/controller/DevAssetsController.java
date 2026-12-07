package com.dam.processing.develop.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/dev")
public class DevAssetsController {

    private final JdbcTemplate jdbc;

    public DevAssetsController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/udfs")
    public Result<List<Map<String, Object>>> udfs() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpp.dev_udf ORDER BY id DESC"));
    }

    @PostMapping("/udfs")
    public Result<Void> createUdf(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpp.dev_udf(name,language,class_name,code,description,status) VALUES(?,?,?,?,?,?)",
                b.get("name"), b.get("language"), b.get("className"), b.get("code"), b.get("description"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/udfs/{id}/execute")
    public Result<Map<String, Object>> executeUdf(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dpp.dev_udf WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "UDF 不存在");
        String language = String.valueOf(rows.get(0).get("language"));
        if (!"SQL".equalsIgnoreCase(language)) throw new com.dam.platform.common.exception.BusinessException(400, "当前只支持 SQL UDF 执行");
        String code = String.valueOf(rows.get(0).get("code"));
        if (!code.trim().toUpperCase().startsWith("SELECT")) throw new com.dam.platform.common.exception.BusinessException(400, "SQL UDF 只允许 SELECT");
        List<Map<String, Object>> result = jdbc.queryForList(code);
        return Result.success(Map.of("udfId", id, "rows", result, "rowCount", result.size()));
    }

    @DeleteMapping("/udfs/{id}")
    public Result<Void> deleteUdf(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dpp.dev_udf WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/resource-groups")
    public Result<List<Map<String, Object>>> groups() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpp.dev_resource_group ORDER BY id DESC"));
    }

    @PostMapping("/resource-groups")
    public Result<Void> createGroup(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpp.dev_resource_group(name,cpu_cores,memory_gb,max_tasks,status) VALUES(?,?,?,?,?)",
                b.get("name"), dec(b.get("cpuCores")), dec(b.get("memoryGb")), b.getOrDefault("maxTasks", 0), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @DeleteMapping("/resource-groups/{id}")
    public Result<Void> deleteGroup(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dpp.dev_resource_group WHERE id=?", id);
        return Result.success();
    }

    private static BigDecimal dec(Object v) { return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v)); }
}
