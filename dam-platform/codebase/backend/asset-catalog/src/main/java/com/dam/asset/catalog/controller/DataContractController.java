package com.dam.asset.catalog.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/catalog/contracts")
public class DataContractController {

    private final JdbcTemplate jdbc;

    public DataContractController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dam.data_contract ORDER BY id DESC"));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable long id) {
        return Result.success(jdbc.queryForMap("SELECT * FROM dam_dam.data_contract WHERE id=?", id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dam.data_contract(contract_code,name,asset_id,table_name,version,status,schema_json,owner_name,description) VALUES(?,?,?,?,0,?,?,?,?)",
                text(b, "contractCode"), text(b, "name"), lng(b, "assetId"), text(b, "tableName"),
                textOr(b, "status", "DRAFT"), text(b, "schemaJson"), text(b, "ownerName"), text(b, "description"));
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dam.data_contract SET name=?,asset_id=?,table_name=?,schema_json=?,owner_name=?,description=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
                text(b, "name"), lng(b, "assetId"), text(b, "tableName"), text(b, "schemaJson"),
                text(b, "ownerName"), text(b, "description"), id);
        return Result.success();
    }

    @Transactional
    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable long id) {
        Integer version = jdbc.queryForObject("SELECT version FROM dam_dam.data_contract WHERE id=?", Integer.class, id);
        int next = version == null || version == 0 ? 1 : version + 1;
        String schema = jdbc.queryForObject("SELECT schema_json FROM dam_dam.data_contract WHERE id=?", String.class, id);
        jdbc.update("UPDATE dam_dam.data_contract SET status='PUBLISHED',version=?,published_at=CURRENT_TIMESTAMP,updated_at=CURRENT_TIMESTAMP WHERE id=?", next, id);
        jdbc.update("INSERT INTO dam_dam.data_contract_version(contract_id,version,schema_json) VALUES(?,?,?)", id, next, schema);
        return Result.success();
    }

    @PostMapping("/{id}/archive")
    public Result<Void> archive(@PathVariable long id) {
        jdbc.update("UPDATE dam_dam.data_contract SET status='ARCHIVED',updated_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/{id}/versions")
    public Result<List<Map<String, Object>>> versions(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dam.data_contract_version WHERE contract_id=? ORDER BY version DESC", id));
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
}
