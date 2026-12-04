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
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.security_data_policy ORDER BY id DESC"));
    }

    @PostMapping("/data-policies")
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        String type = String.valueOf(b.getOrDefault("policyType", "COLUMN"));
        if (!"ROW".equals(type) && !"COLUMN".equals(type)) throw new com.dam.platform.common.exception.BusinessException(400, "policyType 仅支持 ROW/COLUMN");
        jdbc.update("INSERT INTO dam_dgp.security_data_policy(policy_name,table_id,table_name,column_name,role_code,policy_type,expression,mask_rule,status) VALUES(?,?,?,?,?,?,?,?,?)",
                b.get("policyName"), b.get("tableId"), b.get("tableName"), b.get("columnName"), b.get("roleCode"),
                type, b.get("expression"), b.get("maskRule"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/data-policies/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dgp.security_data_policy SET policy_name=?,table_id=?,table_name=?,column_name=?,role_code=?,policy_type=?,expression=?,mask_rule=?,status=? WHERE id=?",
                b.get("policyName"), b.get("tableId"), b.get("tableName"), b.get("columnName"), b.get("roleCode"),
                b.getOrDefault("policyType", "COLUMN"), b.get("expression"), b.get("maskRule"), b.getOrDefault("status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/data-policies/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dgp.security_data_policy WHERE id=?", id);
        return Result.success();
    }
}
