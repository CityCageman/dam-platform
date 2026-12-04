package com.dam.governance.security.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/security")
public class DataPolicyController {

    private final JdbcTemplate jdbc;

    public DataPolicyController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/data-policies")
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.security_data_policy ORDER BY priority, id DESC"));
    }

    @PostMapping("/data-policies")
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        String type = String.valueOf(b.getOrDefault("policyType", "COLUMN"));
        if (!"ROW".equals(type) && !"COLUMN".equals(type)) throw new com.dam.platform.common.exception.BusinessException(400, "policyType 仅支持 ROW/COLUMN");
        Long duplicate = jdbc.queryForObject("""
                SELECT COUNT(*) FROM dam_dgp.security_data_policy
                WHERE status='ACTIVE' AND table_name=? AND policy_type=?
                  AND COALESCE(column_name,'')=COALESCE(?,'') AND COALESCE(role_code,'')=COALESCE(?,'')
                """, Long.class, b.get("tableName"), type, b.get("columnName"), b.get("roleCode"));
        if (duplicate != null && duplicate > 0) throw new com.dam.platform.common.exception.BusinessException(409, "存在相同表/列/角色的启用策略");
        jdbc.update("INSERT INTO dam_dgp.security_data_policy(policy_name,table_id,table_name,column_name,role_code,policy_type,expression,mask_rule,status,priority) VALUES(?,?,?,?,?,?,?,?,?,?)",
                b.get("policyName"), b.get("tableId"), b.get("tableName"), b.get("columnName"), b.get("roleCode"),
                type, b.get("expression"), b.get("maskRule"), b.getOrDefault("status", "ACTIVE"), b.getOrDefault("priority", 100));
        return Result.success();
    }

    @PutMapping("/data-policies/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dgp.security_data_policy SET policy_name=?,table_id=?,table_name=?,column_name=?,role_code=?,policy_type=?,expression=?,mask_rule=?,status=?,priority=? WHERE id=?",
                b.get("policyName"), b.get("tableId"), b.get("tableName"), b.get("columnName"), b.get("roleCode"),
                b.getOrDefault("policyType", "COLUMN"), b.get("expression"), b.get("maskRule"), b.getOrDefault("status", "ACTIVE"), b.getOrDefault("priority", 100), id);
        return Result.success();
    }

    @PostMapping("/data-policies/apply")
    public Result<Map<String, Object>> apply(@RequestBody Map<String, Object> b) {
        String sql = b.get("sql") == null ? null : String.valueOf(b.get("sql")).trim();
        String tableName = b.get("tableName") == null ? null : String.valueOf(b.get("tableName"));
        String roleCode = b.get("roleCode") == null ? null : String.valueOf(b.get("roleCode"));
        if (sql == null || !sql.toLowerCase().startsWith("select") || sql.contains(";")) {
            throw new com.dam.platform.common.exception.BusinessException(400, "仅支持单条 SELECT");
        }
        List<Map<String, Object>> policies = jdbc.queryForList(
                "SELECT * FROM dam_dgp.security_data_policy WHERE status='ACTIVE' AND table_name=? AND (role_code IS NULL OR role_code=?) ORDER BY priority",
                tableName, roleCode);
        List<String> rows = new ArrayList<>();
        List<Map<String, Object>> columns = new ArrayList<>();
        for (Map<String, Object> policy : policies) {
            if ("ROW".equals(policy.get("policy_type")) && policy.get("expression") != null) {
                rows.add(String.valueOf(policy.get("expression")));
            } else if ("COLUMN".equals(policy.get("policy_type"))) {
                columns.add(Map.of("column", String.valueOf(policy.get("column_name")),
                        "maskRule", String.valueOf(policy.get("mask_rule"))));
            }
        }
        String rewritten = sql;
        if (!rows.isEmpty()) {
            String predicate = String.join(" AND ", rows);
            rewritten = sql + (sql.toLowerCase().contains(" where ") ? " AND " : " WHERE ") + predicate;
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sql", rewritten);
        data.put("rowPredicates", rows);
        data.put("columnPolicies", columns);
        Map<String, String> maskExpressions = new LinkedHashMap<>();
        for (Map<String, Object> column : columns) {
            String name = String.valueOf(column.get("column"));
            String rule = String.valueOf(column.get("maskRule"));
            maskExpressions.put(name, maskExpression(name, rule));
        }
        data.put("maskExpressions", maskExpressions);
        data.put("maskedSql", maskSelectColumns(rewritten, maskExpressions));
        return Result.success(data);
    }

    private static String maskSelectColumns(String sql, Map<String, String> expressions) {
        if (expressions.isEmpty()) return sql;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?is)^\\s*select\\s+(.*?)\\s+from\\s+").matcher(sql);
        if (!matcher.find()) return sql;
        String[] parts = matcher.group(1).split(",");
        StringBuilder select = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            String bare = part.replaceAll("(?i)\\s+as\\s+.*$", "").trim();
            String alias = part.substring(bare.length()).trim();
            String expression = expressions.get(bare);
            if (i > 0) select.append(", ");
            if (expression != null) {
                select.append(expression).append(" AS ").append(bare);
            } else select.append(part);
        }
        return sql.substring(0, matcher.start(1)) + select + sql.substring(matcher.end(1));
    }

    private static String maskExpression(String column, String rule) {
        String col = column.matches("[a-zA-Z_][a-zA-Z0-9_]*") ? column : "column";
        String r = rule == null ? "" : rule.toUpperCase();
        if (r.contains("PHONE")) return "regexp_replace(" + col + ", '(\\d{3})\\d{4}(\\d{4})', '\\1****\\2')";
        if (r.contains("ID_CARD") || r.contains("IDCARD")) return "left(" + col + ", 6) || '********' || right(" + col + ", 4)";
        if (r.contains("EMAIL")) return "regexp_replace(" + col + ", '(.{2}).*(@.*)', '\\1***\\2')";
        if (r.contains("NAME")) return "left(" + col + ", 1) || '**'";
        return "CASE WHEN " + col + " IS NULL THEN NULL ELSE '***' END";
    }

    @DeleteMapping("/data-policies/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dgp.security_data_policy WHERE id=?", id);
        return Result.success();
    }
}
