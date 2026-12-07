package com.dam.asset.storage.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/storage/lakehouse")
public class LakehouseController {

    private final JdbcTemplate jdbc;

    public LakehouseController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/tables")
    public Result<List<Map<String, Object>>> tables() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_lakehouse_table ORDER BY id DESC"));
    }

    @PostMapping("/tables")
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_lakehouse_table(database_name,table_name,storage_format,location,partition_spec,data_layer,row_count,size_gb,status) VALUES(?,?,?,?,?,?,?,?,?)",
                b.getOrDefault("databaseName", "dam"), b.get("tableName"), b.getOrDefault("storageFormat", "PARQUET"), b.get("location"),
                b.get("partitionSpec"), b.getOrDefault("dataLayer", "ODS"), b.getOrDefault("rowCount", 0), b.getOrDefault("sizeGb", 0), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/tables/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_sto.sto_lakehouse_table SET database_name=?,table_name=?,storage_format=?,location=?,partition_spec=?,data_layer=?,row_count=?,size_gb=?,status=? WHERE id=?",
                b.getOrDefault("databaseName", "dam"), b.get("tableName"), b.getOrDefault("storageFormat", "PARQUET"), b.get("location"),
                b.get("partitionSpec"), b.getOrDefault("dataLayer", "ODS"), b.getOrDefault("rowCount", 0), b.getOrDefault("sizeGb", 0), b.getOrDefault("status", "ACTIVE"), id);
        return Result.success();
    }

    @PutMapping("/tables/{id}/tier")
    public Result<Void> setTier(@PathVariable long id, @RequestBody Map<String, Object> b) {
        String tier = b.get("tier") == null ? "HOT" : String.valueOf(b.get("tier")).toUpperCase();
        if (!java.util.Set.of("HOT", "WARM", "COLD").contains(tier)) throw new com.dam.platform.common.exception.BusinessException(400, "tier 仅支持 HOT/WARM/COLD");
        jdbc.update("UPDATE dam_sto.sto_lakehouse_table SET storage_tier=? WHERE id=?", tier, id);
        return Result.success();
    }

    @PostMapping("/tables/{id}/small-files/archive")
    public Result<Map<String, Object>> archiveSmallFiles(@PathVariable long id,
                                                         @RequestParam(defaultValue = "128") long thresholdMb) throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_sto.sto_lakehouse_table WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "湖仓表不存在");
        String location = rows.get(0).get("location") == null ? null : String.valueOf(rows.get(0).get("location"));
        if (location == null || location.isBlank() || location.startsWith("webhdfs://") || location.startsWith("s3://") || location.startsWith("oss://")) {
            throw new com.dam.platform.common.exception.BusinessException(400, "仅支持本地目录归档");
        }
        java.nio.file.Path root = java.nio.file.Path.of(location);
        if (!java.nio.file.Files.isDirectory(root)) throw new com.dam.platform.common.exception.BusinessException(400, "目录不存在");
        java.nio.file.Path archive = root.resolve("_small_files_archive");
        java.nio.file.Files.createDirectories(archive);
        long threshold = Math.max(1, thresholdMb) * 1024L * 1024L;
        int count = 0;
        long size = 0;
        try (var stream = java.nio.file.Files.walk(root)) {
            for (java.nio.file.Path file : stream.filter(java.nio.file.Files::isRegularFile)
                    .filter(p -> !p.startsWith(archive)).toList()) {
                long fileSize = java.nio.file.Files.size(file);
                if (fileSize >= threshold) continue;
                java.nio.file.Files.move(file, archive.resolve(file.getFileName()),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                count++;
                size += fileSize;
            }
        }
        java.math.BigDecimal sizeGb = java.math.BigDecimal.valueOf(size)
                .divide(java.math.BigDecimal.valueOf(1024L * 1024 * 1024), 4, java.math.RoundingMode.HALF_UP);
        jdbc.update("INSERT INTO dam_sto.sto_small_file_task(table_id,archived_count,archived_size_gb,status) VALUES(?,?,?,'SUCCESS')",
                id, count, sizeGb);
        jdbc.update("UPDATE dam_sto.sto_lakehouse_table SET small_file_count=0 WHERE id=?", id);
        return Result.success(Map.of("tableId", id, "archivedCount", count, "archivedSizeGb", sizeGb));
    }

    @GetMapping("/tables/{id}/partitions")
    public Result<List<Map<String, Object>>> partitions(@PathVariable long id) throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_sto.sto_lakehouse_table WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "湖仓表不存在");
        String location = rows.get(0).get("location") == null ? null : String.valueOf(rows.get(0).get("location"));
        if (location == null || location.isBlank()) return Result.success(List.of());
        if (location.startsWith("webhdfs://")) return Result.success(webHdfsPartitions(location));
        java.nio.file.Path path = java.nio.file.Path.of(location);
        if (!java.nio.file.Files.isDirectory(path)) return Result.success(List.of());
        List<Map<String, Object>> partitions = new ArrayList<>();
        try (java.util.stream.Stream<java.nio.file.Path> stream = java.nio.file.Files.list(path)) {
            stream.filter(java.nio.file.Files::isDirectory).forEach(dir -> {
                String name = dir.getFileName().toString();
                if (name.contains("=")) {
                    String[] kv = name.split("=", 2);
                    int[] stats = new int[2];
                    long[] bytes = new long[1];
                    try {
                        try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.walk(dir)) {
                            files.filter(java.nio.file.Files::isRegularFile).forEach(f -> {
                                stats[0]++;
                                try {
                                    long size = java.nio.file.Files.size(f);
                                    bytes[0] += size;
                                    if (size < 16 * 1024 * 1024L) stats[1]++;
                                } catch (Exception ignored) { }
                            });
                        }
                    } catch (Exception ignored) { }
                    java.util.Map<String, Object> item = new java.util.LinkedHashMap<>();
                    item.put("name", name);
                    item.put("key", kv[0]);
                    item.put("value", kv[1]);
                    item.put("fileCount", stats[0]);
                    item.put("smallFileCount", stats[1]);
                    item.put("sizeBytes", bytes[0]);
                    partitions.add(item);
                }
            });
        }
        return Result.success(partitions);
    }

    private List<Map<String, Object>> webHdfsPartitions(String location) throws Exception {
        String withoutScheme = location.substring("webhdfs://".length());
        int slash = withoutScheme.indexOf('/');
        String authority = slash < 0 ? withoutScheme : withoutScheme.substring(0, slash);
        String path = slash < 0 ? "/" : withoutScheme.substring(slash);
        String url = "http://" + authority + "/webhdfs/v1" + path + "?op=LISTSTATUS";
        java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(5)).build();
        java.net.http.HttpResponse<String> response = client.send(
                java.net.http.HttpRequest.newBuilder(java.net.URI.create(url)).timeout(java.time.Duration.ofSeconds(10)).GET().build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) throw new com.dam.platform.common.exception.BusinessException(400, "WebHDFS 返回 " + response.statusCode());
        com.fasterxml.jackson.databind.JsonNode statuses = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response.body())
                .path("FileStatuses").path("FileStatus");
        List<Map<String, Object>> partitions = new ArrayList<>();
        for (com.fasterxml.jackson.databind.JsonNode item : statuses) {
            if (!"DIRECTORY".equals(item.path("type").asText())) continue;
            String name = item.path("pathSuffix").asText();
            if (!name.contains("=")) continue;
            String[] kv = name.split("=", 2);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", name); row.put("key", kv[0]); row.put("value", kv[1]);
            partitions.add(row);
        }
        return partitions;
    }

    @PostMapping("/tables/{id}/scan")
    public Result<Map<String, Object>> scan(@PathVariable long id) throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_sto.sto_lakehouse_table WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "湖仓表不存在");
        String location = rows.get(0).get("location") == null ? null : String.valueOf(rows.get(0).get("location"));
        if (location == null || location.isBlank()) throw new com.dam.platform.common.exception.BusinessException(400, "未配置 location");
        java.nio.file.Path path = java.nio.file.Path.of(location);
        if (!java.nio.file.Files.isDirectory(path)) throw new com.dam.platform.common.exception.BusinessException(400, "location 不是本地目录");
        int[] counts = new int[2];
        try (java.util.stream.Stream<java.nio.file.Path> stream = java.nio.file.Files.walk(path)) {
            stream.filter(java.nio.file.Files::isRegularFile).forEach(f -> {
                counts[0]++;
                try { if (java.nio.file.Files.size(f) < 16 * 1024 * 1024L) counts[1]++; } catch (Exception ignored) { }
            });
        }
        jdbc.update("UPDATE dam_sto.sto_lakehouse_table SET file_count=?,small_file_count=? WHERE id=?", counts[0], counts[1], id);
        return Result.success(Map.of("tableId", id, "fileCount", counts[0], "smallFileCount", counts[1]));
    }

    @DeleteMapping("/tables/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_sto.sto_lakehouse_table WHERE id=?", id);
        return Result.success();
    }
}
