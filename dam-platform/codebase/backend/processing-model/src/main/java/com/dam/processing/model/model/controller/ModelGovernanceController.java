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

    @GetMapping("/changes")
    public Result<List<Map<String, Object>>> changes(@RequestParam(required = false) Long modelId) {
        if (modelId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_dpp.model_change ORDER BY id DESC LIMIT 200"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpp.model_change WHERE model_id=? ORDER BY id DESC", modelId));
    }

    @PostMapping("/changes")
    public Result<Void> createChange(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpp.model_change(model_id,change_type,change_json,status) VALUES(?,?,?,'PENDING')",
                b.get("modelId"), b.get("changeType"), b.get("changeJson"));
        return Result.success();
    }

    @PostMapping("/changes/{id}/approve")
    public Result<Void> approveChange(@PathVariable long id) {
        jdbc.update("UPDATE dam_dpp.model_change SET status='APPROVED',approved_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    @PostMapping("/changes/{id}/reject")
    public Result<Void> rejectChange(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        jdbc.update("UPDATE dam_dpp.model_change SET status='REJECTED',remark=? WHERE id=?", b == null ? null : b.get("remark"), id);
        return Result.success();
    }

    @GetMapping("/{modelId}/ddl")
    public Result<Map<String, Object>> getDdl(@PathVariable long modelId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dpp.model_ddl WHERE model_id=?", modelId);
        return Result.success(rows.isEmpty() ? Map.of("modelId", modelId, "ddlSql", null) : rows.get(0));
    }

    @GetMapping("/{modelId}/approval")
    public Result<Map<String, Object>> approval(@PathVariable long modelId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dpp.model_approval WHERE model_id=?", modelId);
        return Result.success(rows.isEmpty() ? Map.of("modelId", modelId, "status", "PENDING") : rows.get(0));
    }

    @PostMapping("/{modelId}/approve")
    public Result<Void> approve(@PathVariable long modelId, @RequestBody(required = false) Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dpp.model_approval(model_id,status,approver,comment,decided_at)
                VALUES(?, 'APPROVED', ?, ?, CURRENT_TIMESTAMP)
                ON CONFLICT (model_id) DO UPDATE SET status='APPROVED',approver=EXCLUDED.approver,
                  comment=EXCLUDED.comment,decided_at=CURRENT_TIMESTAMP
                """, modelId, b == null ? null : b.get("approver"), b == null ? null : b.get("comment"));
        return Result.success();
    }

    @PostMapping("/{modelId}/reject")
    public Result<Void> reject(@PathVariable long modelId, @RequestBody(required = false) Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dpp.model_approval(model_id,status,approver,comment,decided_at)
                VALUES(?, 'REJECTED', ?, ?, CURRENT_TIMESTAMP)
                ON CONFLICT (model_id) DO UPDATE SET status='REJECTED',approver=EXCLUDED.approver,
                  comment=EXCLUDED.comment,decided_at=CURRENT_TIMESTAMP
                """, modelId, b == null ? null : b.get("approver"), b == null ? null : b.get("comment"));
        return Result.success();
    }

    @PostMapping("/{modelId}/ddl/generate")
    public Result<Map<String, Object>> generateDdl(@PathVariable long modelId) {
        List<Map<String, Object>> models = jdbc.queryForList("SELECT * FROM dam_dpp.model_domain WHERE id=?", modelId);
        if (models.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "模型不存在");
        String table = String.valueOf(models.get(0).get("domain_code"));
        if (!table.matches("[a-zA-Z_][a-zA-Z0-9_]*")) throw new com.dam.platform.common.exception.BusinessException(400, "模型编码不能作为表名");
        List<Map<String, Object>> fields = jdbc.queryForList("SELECT * FROM dam_dpp.model_column_mapping WHERE model_id=? AND status=1 ORDER BY sort_order,id", modelId);
        if (fields.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(400, "模型没有字段");
        StringBuilder sql = new StringBuilder("CREATE TABLE ").append(table).append(" (\n");
        List<String> keys = new ArrayList<>();
        for (int i = 0; i < fields.size(); i++) {
            Map<String, Object> f = fields.get(i);
            String col = String.valueOf(f.get("target_column_name"));
            if (!col.matches("[a-zA-Z_][a-zA-Z0-9_]*")) throw new com.dam.platform.common.exception.BusinessException(400, "字段名不合法: " + col);
            sql.append("  ").append(col).append(' ').append(f.get("target_column_type") == null ? "text" : f.get("target_column_type"));
            if (f.get("is_primary_key") != null && ((Number) f.get("is_primary_key")).intValue() == 1) keys.add(col);
            if (i < fields.size() - 1) sql.append(',');
            sql.append('\n');
        }
        if (!keys.isEmpty()) sql.append(",\n  PRIMARY KEY (").append(String.join(", ", keys)).append(")\n");
        sql.append(");");
        jdbc.update("""
                INSERT INTO dam_dpp.model_ddl(model_id,ddl_sql,status) VALUES(?,?, 'GENERATED')
                ON CONFLICT (model_id) DO UPDATE SET ddl_sql=EXCLUDED.ddl_sql,status='GENERATED',generated_at=CURRENT_TIMESTAMP
                """, modelId, sql.toString());
        return Result.success(Map.of("modelId", modelId, "ddlSql", sql.toString()));
    }

    @PostMapping("/{modelId}/ddl/execute")
    public Result<Map<String, Object>> executeDdl(@PathVariable long modelId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dpp.model_ddl WHERE model_id=?", modelId);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "DDL 不存在");
        String sql = String.valueOf(rows.get(0).get("ddl_sql"));
        String normalized = sql == null ? "" : sql.trim().toUpperCase();
        if (!normalized.startsWith("CREATE TABLE") && !normalized.startsWith("ALTER TABLE")) {
            throw new com.dam.platform.common.exception.BusinessException(400, "只允许执行 CREATE/ALTER TABLE");
        }
        try {
            jdbc.execute(sql);
            jdbc.update("UPDATE dam_dpp.model_ddl SET status='EXECUTED' WHERE model_id=?", modelId);
            return Result.success(Map.of("modelId", modelId, "status", "EXECUTED"));
        } catch (Exception e) {
            jdbc.update("UPDATE dam_dpp.model_ddl SET status='FAILED' WHERE model_id=?", modelId);
            throw new com.dam.platform.common.exception.BusinessException(400, "DDL 执行失败: " + e.getMessage());
        }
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
