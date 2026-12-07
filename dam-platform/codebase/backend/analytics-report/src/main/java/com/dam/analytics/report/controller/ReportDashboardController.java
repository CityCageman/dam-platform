package com.dam.analytics.report.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/catalog/dashboards")
public class ReportDashboardController {

    private final JdbcTemplate jdbc;

    public ReportDashboardController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_dashboard WHERE status='ACTIVE' ORDER BY id DESC"));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.report_dashboard(name,description,layout_json,status) VALUES(?,?,?,?)",
                b.get("name"), b.get("description"), b.get("layoutJson"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dan.report_dashboard SET name=?,description=?,layout_json=?,status=? WHERE id=?",
                b.get("name"), b.get("description"), b.get("layoutJson"), b.getOrDefault("status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("UPDATE dam_dan.report_dashboard SET status='DELETED' WHERE id=?", id);
        return Result.success();
    }
}
