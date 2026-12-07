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

    @GetMapping("/self-service/queries")
    public Result<List<Map<String, Object>>> savedQueries() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_self_service_query WHERE status='ACTIVE' ORDER BY id DESC"));
    }

    @PostMapping("/self-service/queries")
    public Result<Void> saveQuery(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.report_self_service_query(name,data_source_id,sql_text,params_json,status) VALUES(?,?,?,?,?)",
                b.get("name"), b.get("dataSourceId"), b.get("sql"), b.get("paramsJson"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @DeleteMapping("/self-service/queries/{id}")
    public Result<Void> deleteQuery(@PathVariable long id) {
        jdbc.update("UPDATE dam_dan.report_self_service_query SET status='DELETED' WHERE id=?", id);
        return Result.success();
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

    @PostMapping("/{id}/lineage/parse")
    public Result<Map<String, Object>> parseLineage(@PathVariable long id) {
        List<Map<String, Object>> reports = jdbc.queryForList("SELECT sql_content FROM dam_dan.report_catalog WHERE id=? AND deleted_at IS NULL", id);
        if (reports.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "报表不存在");
        String sql = reports.get(0).get("sql_content") == null ? "" : String.valueOf(reports.get(0).get("sql_content"));
        java.util.Set<String> tables = new java.util.LinkedHashSet<>();
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?i)\\b(?:from|join)\\s+([a-zA-Z_][a-zA-Z0-9_.]*)").matcher(sql);
        while (matcher.find()) {
            String table = matcher.group(1);
            if (table.contains(".")) table = table.substring(table.lastIndexOf('.') + 1);
            tables.add(table);
        }
        jdbc.update("DELETE FROM dam_dan.report_lineage WHERE report_id=? AND source_type='TABLE_AUTO'", id);
        for (String table : tables) {
            jdbc.update("INSERT INTO dam_dan.report_lineage(report_id,source_type,source_name) VALUES(?, 'TABLE_AUTO', ?)", id, table);
        }
        return Result.success(Map.of("reportId", id, "tables", tables));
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
