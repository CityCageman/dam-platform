package com.dam.processing.model.model.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/catalog/models")
public class ModelGovernanceController {

    private final JdbcTemplate jdbc;

    public ModelGovernanceController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/theme-domains")
    public Result<List<Map<String, Object>>> domains() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpp.model_theme_domain ORDER BY id DESC"));
    }

    @PostMapping("/theme-domains")
    public Result<Void> createDomain(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpp.model_theme_domain(code,name,description,status) VALUES(?,?,?,?)",
                b.get("code"), b.get("name"), b.get("description"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @GetMapping("/layers")
    public Result<List<Map<String, Object>>> layers() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpp.model_data_layer ORDER BY layer_level,id"));
    }

    @PostMapping("/layers")
    public Result<Void> createLayer(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpp.model_data_layer(code,name,layer_level,description) VALUES(?,?,?,?)",
                b.get("code"), b.get("name"), b.getOrDefault("layerLevel", 0), b.get("description"));
        return Result.success();
    }

    @GetMapping("/{modelId}/ddl")
    public Result<Map<String, Object>> getDdl(@PathVariable long modelId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dpp.model_ddl WHERE model_id=?", modelId);
        return Result.success(rows.isEmpty() ? Map.of("modelId", modelId, "ddlSql", null) : rows.get(0));
    }

    @PostMapping("/{modelId}/ddl")
    public Result<Void> saveDdl(@PathVariable long modelId, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dpp.model_ddl(model_id,ddl_sql,status) VALUES(?,?,?)
                ON CONFLICT (model_id) DO UPDATE SET ddl_sql=EXCLUDED.ddl_sql,status=EXCLUDED.status,generated_at=CURRENT_TIMESTAMP
                """, modelId, b.get("ddlSql"), b.getOrDefault("status", "DRAFT"));
        return Result.success();
    }
}
