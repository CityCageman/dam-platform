package com.dam.analytics.report.controller;

import com.dam.analytics.report.service.ReportCatalogService;
import com.dam.platform.common.vo.Result;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/catalog/reports")
public class ReportDeliveryController {

    private final ReportCatalogService reportService;
    private final JdbcTemplate jdbc;
    private final com.dam.analytics.report.service.ReportSubscriptionScheduler subscriptionScheduler;

    public ReportDeliveryController(ReportCatalogService reportService, JdbcTemplate jdbc,
                                    com.dam.analytics.report.service.ReportSubscriptionScheduler subscriptionScheduler) {
        this.reportService = reportService;
        this.jdbc = jdbc;
        this.subscriptionScheduler = subscriptionScheduler;
    }

    @PostMapping("/{id}/export")
    public ResponseEntity<byte[]> export(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        @SuppressWarnings("unchecked")
        Map<String, Object> params = b != null && b.get("params") instanceof Map ? (Map<String, Object>) b.get("params") : Map.of();
        Long dataSourceId = b != null && b.get("dataSourceId") instanceof Number n ? n.longValue() : null;
        Map<String, Object> result = reportService.run(id, params, dataSourceId);
        Object columnsRaw = result.get("columns");
        Object rowsRaw = result.get("rows");
        List<String> columns = new ArrayList<>();
        if (columnsRaw instanceof List<?> list) for (Object c : list) columns.add(String.valueOf(c));
        StringBuilder csv = new StringBuilder();
        csv.append(String.join(",", columns.stream().map(this::escape).toList())).append("\n");
        if (rowsRaw instanceof List<?> rows) {
            for (Object rowObj : rows) {
                if (rowObj instanceof Map<?, ?> row) {
                    for (int i = 0; i < columns.size(); i++) {
                        if (i > 0) csv.append(',');
                        csv.append(escape(row.get(columns.get(i))));
                    }
                    csv.append('\n');
                }
            }
        }
        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report-" + id + ".csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(bytes);
    }

    @PostMapping("/{id}/export/excel")
    public ResponseEntity<byte[]> exportExcel(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        @SuppressWarnings("unchecked")
        Map<String, Object> params = b != null && b.get("params") instanceof Map ? (Map<String, Object>) b.get("params") : Map.of();
        Long dataSourceId = b != null && b.get("dataSourceId") instanceof Number n ? n.longValue() : null;
        Map<String, Object> result = reportService.run(id, params, dataSourceId);
        List<String> columns = new ArrayList<>();
        if (result.get("columns") instanceof List<?> list) for (Object c : list) columns.add(String.valueOf(c));
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("report");
            org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
            for (int i = 0; i < columns.size(); i++) header.createCell(i).setCellValue(columns.get(i));
            if (result.get("rows") instanceof List<?> rows) {
                int r = 1;
                for (Object rowObj : rows) {
                    if (!(rowObj instanceof Map<?, ?> row)) continue;
                    org.apache.poi.ss.usermodel.Row excelRow = sheet.createRow(r++);
                    for (int i = 0; i < columns.size(); i++) {
                        Object v = row.get(columns.get(i));
                        excelRow.createCell(i).setCellValue(v == null ? "" : String.valueOf(v));
                    }
                }
            }
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            workbook.write(out);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report-" + id + ".xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(out.toByteArray());
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(500, "Excel 导出失败");
        }
    }

    @PostMapping("/{id}/export/async")
    public Result<Map<String, Object>> exportAsync(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        Long taskId = jdbc.queryForObject("INSERT INTO dam_dan.report_export_task(report_id,format,status) VALUES(?, 'CSV', 'RUNNING') RETURNING id", Long.class, id);
        java.util.concurrent.CompletableFuture.runAsync(() -> {
            try {
                Map<String, Object> result = reportService.run(id, Map.of(), null);
                Object columnsRaw = result.get("columns");
                Object rowsRaw = result.get("rows");
                List<String> columns = new ArrayList<>();
                if (columnsRaw instanceof List<?> list) for (Object c : list) columns.add(String.valueOf(c));
                StringBuilder csv = new StringBuilder();
                csv.append(String.join(",", columns.stream().map(this::escape).toList())).append("\n");
                if (rowsRaw instanceof List<?> rows) for (Object rowObj : rows) {
                    if (!(rowObj instanceof Map<?, ?> row)) continue;
                    for (int i = 0; i < columns.size(); i++) {
                        if (i > 0) csv.append(',');
                        csv.append(escape(row.get(columns.get(i))));
                    }
                    csv.append('\n');
                }
                java.nio.file.Path dir = java.nio.file.Path.of(System.getProperty("java.io.tmpdir"), "dam-exports");
                java.nio.file.Files.createDirectories(dir);
                java.nio.file.Path file = dir.resolve("report-" + id + "-" + taskId + ".csv");
                java.nio.file.Files.writeString(file, csv.toString(), java.nio.charset.StandardCharsets.UTF_8);
                jdbc.update("UPDATE dam_dan.report_export_task SET status='SUCCESS',file_path=?,finished_at=CURRENT_TIMESTAMP WHERE id=?", file.toString(), taskId);
            } catch (Exception e) {
                jdbc.update("UPDATE dam_dan.report_export_task SET status='FAILED',error=?,finished_at=CURRENT_TIMESTAMP WHERE id=?", e.getMessage(), taskId);
            }
        });
        return Result.success(Map.of("taskId", taskId, "status", "RUNNING"));
    }

    @GetMapping("/exports/{taskId}")
    public Result<Map<String, Object>> exportTask(@PathVariable long taskId) {
        return Result.success(jdbc.queryForMap("SELECT * FROM dam_dan.report_export_task WHERE id=?", taskId));
    }

    @GetMapping("/exports/{taskId}/download")
    public ResponseEntity<byte[]> downloadExport(@PathVariable long taskId) throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dan.report_export_task WHERE id=?", taskId);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "导出任务不存在");
        if (!"SUCCESS".equals(String.valueOf(rows.get(0).get("status")))) throw new com.dam.platform.common.exception.BusinessException(409, "导出任务未完成");
        byte[] bytes = java.nio.file.Files.readAllBytes(java.nio.file.Path.of(String.valueOf(rows.get(0).get("file_path"))));
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report-export-" + taskId + ".csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(bytes);
    }

    @GetMapping("/{id}/subscriptions")
    public Result<List<Map<String, Object>>> subscriptions(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_subscription WHERE report_id=? ORDER BY id DESC", id));
    }

    @PostMapping("/{id}/subscriptions")
    public Result<Void> subscribe(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.report_subscription(report_id,subscriber,frequency,channel,status) VALUES(?,?,?,?,?)",
                id, text(b, "subscriber"), textOr(b, "frequency", "DAILY"), textOr(b, "channel", "EMAIL"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/subscriptions/{id}/status")
    public Result<Void> updateStatus(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dan.report_subscription SET status=? WHERE id=?", textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @PostMapping("/subscriptions/run")
    public Result<Map<String, Object>> runSubscriptions() {
        return Result.success(Map.of("sent", subscriptionScheduler.runDue()));
    }

    @GetMapping("/delivery-logs")
    public Result<List<Map<String, Object>>> deliveryLogs(@RequestParam(required = false) Long subscriptionId) {
        if (subscriptionId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_delivery_log ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_delivery_log WHERE subscription_id=? ORDER BY id DESC LIMIT 500", subscriptionId));
    }

    @GetMapping("/subscriptions")
    public Result<List<Map<String, Object>>> allSubscriptions() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.report_subscription ORDER BY id DESC LIMIT 500"));
    }

    private String escape(Object value) {
        if (value == null) return "";
        String s = String.valueOf(value);
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
}
