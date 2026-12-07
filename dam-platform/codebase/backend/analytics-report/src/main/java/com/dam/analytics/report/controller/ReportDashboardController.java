package com.dam.analytics.report.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/catalog/dashboards")
public class ReportDashboardController {

    private final JdbcTemplate jdbc;
    private final com.dam.analytics.report.service.ReportCatalogService reportService;

    public ReportDashboardController(JdbcTemplate jdbc,
                                     com.dam.analytics.report.service.ReportCatalogService reportService) {
        this.jdbc = jdbc;
        this.reportService = reportService;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_dashboard WHERE status='ACTIVE' ORDER BY id DESC"));
    }

    @GetMapping("/{id}/render")
    public Result<Map<String, Object>> render(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dan.report_dashboard WHERE id=? AND status='ACTIVE'", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "看板不存在");
        List<Map<String, Object>> cards = new java.util.ArrayList<>();
        try {
            com.fasterxml.jackson.databind.JsonNode layout = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readTree(String.valueOf(rows.get(0).get("layout_json")));
            for (com.fasterxml.jackson.databind.JsonNode card : layout.path("cards")) {
                long reportId = card.path("reportId").asLong(0);
                if (reportId <= 0) continue;
                Map<String, Object> item = new java.util.LinkedHashMap<>();
                item.put("title", card.path("title").asText("报表 " + reportId));
                item.put("reportId", reportId);
                try { item.put("data", reportService.run(reportId, Map.of(), null)); }
                catch (Exception e) { item.put("error", e.getMessage()); }
                cards.add(item);
            }
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "看板布局不是合法 JSON");
        }
        return Result.success(Map.of("id", id, "name", rows.get(0).get("name"), "cards", cards));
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
