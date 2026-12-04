package com.dam.analytics.report.controller;

import com.dam.analytics.report.service.ReportService;
import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/catalog/reports")
public class ReportSelfServiceController {

    private final ReportService reportService;
    private final JdbcTemplate jdbc;

    public ReportSelfServiceController(ReportService reportService, JdbcTemplate jdbc) {
        this.reportService = reportService;
        this.jdbc = jdbc;
    }

    @PostMapping("/self-service/query")
    public Result<Map<String, Object>> query(@RequestBody Map<String, Object> b) {
        Long dataSourceId = b.get("dataSourceId") instanceof Number n ? n.longValue() : null;
        String sql = b.get("sql") == null ? null : String.valueOf(b.get("sql"));
        Integer limit = b.get("limit") instanceof Number n ? n.intValue() : 500;
        @SuppressWarnings("unchecked")
        Map<String, Object> params = b.get("params") instanceof Map ? (Map<String, Object>) b.get("params") : Map.of();
        return Result.success(reportService.executeWithParams(dataSourceId, sql, params, limit, false));
    }

    @GetMapping("/{id}/layout")
    public Result<Map<String, Object>> layout(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dan.report_layout WHERE report_id=?", id);
        return Result.success(rows.isEmpty() ? Map.of("reportId", id, "layoutJson", null) : rows.get(0));
    }

    @PutMapping("/{id}/layout")
    public Result<Void> saveLayout(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dan.report_layout(report_id,layout_json,updated_at) VALUES(?,?,CURRENT_TIMESTAMP)
                ON CONFLICT (report_id) DO UPDATE SET layout_json=EXCLUDED.layout_json,updated_at=CURRENT_TIMESTAMP
                """, id, b.get("layoutJson"));
        return Result.success();
    }

    @GetMapping("/{id}/lineage")
    public Result<List<Map<String, Object>>> lineage(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_lineage WHERE report_id=? ORDER BY id DESC", id));
    }

    @PostMapping("/{id}/lineage")
    public Result<Void> addLineage(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.report_lineage(report_id,source_type,source_id,source_name) VALUES(?,?,?,?)",
                id, b.get("sourceType"), b.get("sourceId") instanceof Number n ? n.longValue() : null, b.get("sourceName"));
        return Result.success();
    }

    @GetMapping("/lineage/all")
    public Result<List<Map<String, Object>>> allLineage() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_lineage ORDER BY id DESC LIMIT 500"));
    }
}
