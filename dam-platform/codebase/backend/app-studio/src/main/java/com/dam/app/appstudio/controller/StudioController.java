package com.dam.app.appstudio.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/app-studio")
public class StudioController {

    private final JdbcTemplate jdbc;

    public StudioController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(Map.of("service", "app-studio", "status", "UP", "domain", "DAPP/APP"));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("apps", count("dam_dapp.app_application"));
        data.put("published", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dapp.app_application WHERE status='PUBLISHED'", Long.class));
        data.put("draft", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dapp.app_application WHERE status='DRAFT'", Long.class));
        data.put("versions", count("dam_dapp.app_version"));
        return Result.success(data);
    }

    @GetMapping("/apps")
    public Result<List<Map<String, Object>>> apps(@RequestParam(required = false) String status) {
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dapp.app_application ORDER BY id DESC"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dapp.app_application WHERE status=? ORDER BY id DESC", status));
    }

    @PostMapping("/apps")
    public Result<Void> createApp(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dapp.app_application(code,name,description,app_type,status,config_json,version) VALUES(?,?,?,?,?,?,0)",
                text(b, "code"), text(b, "name"), text(b, "description"), textOr(b, "appType", "DASHBOARD"), textOr(b, "status", "DRAFT"), text(b, "configJson"));
        return Result.success();
    }

    @PutMapping("/apps/{id}")
    public Result<Void> updateApp(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dapp.app_application SET code=?,name=?,description=?,app_type=?,config_json=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
                text(b, "code"), text(b, "name"), text(b, "description"), textOr(b, "appType", "DASHBOARD"), text(b, "configJson"), id);
        return Result.success();
    }

    @Transactional
    @PostMapping("/apps/{id}/publish")
    public Result<Void> publish(@PathVariable long id) {
        Integer version = jdbc.queryForObject("SELECT version FROM dam_dapp.app_application WHERE id=?", Integer.class, id);
        int next = (version == null ? 1 : version + 1);
        jdbc.update("UPDATE dam_dapp.app_application SET status='PUBLISHED',version=?,published_at=CURRENT_TIMESTAMP,updated_at=CURRENT_TIMESTAMP WHERE id=?", next, id);
        String config = jdbc.queryForObject("SELECT config_json FROM dam_dapp.app_application WHERE id=?", String.class, id);
        jdbc.update("INSERT INTO dam_dapp.app_version(app_id,version,config_json) VALUES(?,?,?)", id, next, config);
        return Result.success();
    }

    @Transactional
    @PostMapping("/apps/{id}/versions/{versionId}/rollback")
    public Result<Void> rollback(@PathVariable long id, @PathVariable long versionId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dapp.app_version WHERE id=? AND app_id=?", versionId, id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "应用版本不存在");
        Integer version = ((Number) rows.get(0).get("version")).intValue();
        jdbc.update("UPDATE dam_dapp.app_application SET config_json=?,version=?,status='PUBLISHED',updated_at=CURRENT_TIMESTAMP WHERE id=?",
                rows.get(0).get("config_json"), version, id);
        return Result.success();
    }

    @PostMapping("/apps/{id}/offline")
    public Result<Void> offline(@PathVariable long id) {
        jdbc.update("UPDATE dam_dapp.app_application SET status='OFFLINE',updated_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    @DeleteMapping("/apps/{id}")
    public Result<Void> deleteApp(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dapp.app_application WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/apps/{id}/versions")
    public Result<List<Map<String, Object>>> versions(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dapp.app_version WHERE app_id=? ORDER BY id DESC", id));
    }

    private long count(String table) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }
    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
}
