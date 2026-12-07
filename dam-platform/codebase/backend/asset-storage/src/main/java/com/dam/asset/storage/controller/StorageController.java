package com.dam.asset.storage.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/storage")
public class StorageController {

    private final JdbcTemplate jdbc;

    private final com.dam.platform.common.security.CredentialCipher credentialCipher;

    @Value("${dam.storage.file-root:/tmp}")
    private String fileRoot;

    @Value("${dam.storage.s3-endpoint:}")
    private String s3Endpoint;

    @Value("${dam.storage.oss-endpoint:}")
    private String ossEndpoint;

    public StorageController(JdbcTemplate jdbc, com.dam.platform.common.security.CredentialCipher credentialCipher) {
        this.jdbc = jdbc;
        this.credentialCipher = credentialCipher;
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(Map.of("service", "asset-storage", "status", "UP", "domain", "DAM/STO"));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("storageResources", count("dam_sto.sto_storage_resource"));
        data.put("computeResources", count("dam_sto.sto_compute_resource"));
        data.put("lakehouseTables", count("dam_sto.sto_lakehouse_table"));
        data.put("quotas", count("dam_sto.sto_quota"));
        data.put("tierPolicies", count("dam_sto.sto_tier_policy"));
        data.put("totalCapacityGb", number("SELECT COALESCE(SUM(capacity_gb),0) FROM dam_sto.sto_storage_resource"));
        data.put("usedCapacityGb", number("SELECT COALESCE(SUM(used_gb),0) FROM dam_sto.sto_storage_resource"));
        data.put("tableSizeGb", number("SELECT COALESCE(SUM(size_gb),0) FROM dam_sto.sto_lakehouse_table"));
        return Result.success(data);
    }

    @GetMapping("/compute-resources")
    public Result<List<Map<String, Object>>> computeResources() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_compute_resource ORDER BY id DESC"));
    }

    @PostMapping("/compute-resources")
    public Result<Void> createComputeResource(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_compute_resource(name,engine,endpoint,queue_name,max_slots,used_slots,status) VALUES(?,?,?,?,?,?,?)",
                text(b, "name"), text(b, "engine"), text(b, "endpoint"), text(b, "queueName"),
                integer(b, "maxSlots"), integer(b, "usedSlots"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/compute-resources/{id}")
    public Result<Void> updateComputeResource(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_sto.sto_compute_resource SET name=?,engine=?,endpoint=?,queue_name=?,max_slots=?,used_slots=?,status=? WHERE id=?",
                text(b, "name"), text(b, "engine"), text(b, "endpoint"), text(b, "queueName"),
                integer(b, "maxSlots"), integer(b, "usedSlots"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/compute-resources/{id}")
    public Result<Void> deleteComputeResource(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_sto.sto_compute_resource WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/resources")
    public Result<List<Map<String, Object>>> resources() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_storage_resource ORDER BY id DESC"));
    }

    @PostMapping("/resources")
    public Result<Void> createResource(@RequestBody Map<String, Object> b) {
        String secret = b.get("secretKey") == null ? null : credentialCipher.encrypt(String.valueOf(b.get("secretKey")));
        jdbc.update("INSERT INTO dam_sto.sto_storage_resource(name,resource_type,endpoint,capacity_gb,used_gb,status,access_key,secret_key_cipher,region) VALUES(?,?,?,?,?,?,?,?,?)",
                text(b, "name"), text(b, "resourceType"), text(b, "endpoint"), dec(b, "capacityGb"), dec(b, "usedGb"), textOr(b, "status", "ACTIVE"),
                text(b, "accessKey"), secret, text(b, "region"));
        return Result.success();
    }

    @PutMapping("/resources/{id}")
    public Result<Void> updateResource(@PathVariable long id, @RequestBody Map<String, Object> b) {
        String secret = b.get("secretKey") == null ? null : credentialCipher.encrypt(String.valueOf(b.get("secretKey")));
        jdbc.update("UPDATE dam_sto.sto_storage_resource SET name=?,resource_type=?,endpoint=?,capacity_gb=?,used_gb=?,status=?,access_key=?,secret_key_cipher=?,region=? WHERE id=?",
                text(b, "name"), text(b, "resourceType"), text(b, "endpoint"), dec(b, "capacityGb"), dec(b, "usedGb"), textOr(b, "status", "ACTIVE"),
                text(b, "accessKey"), secret, text(b, "region"), id);
        return Result.success();
    }

    @DeleteMapping("/resources/{id}")
    public Result<Void> deleteResource(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_sto.sto_storage_resource WHERE id=?", id);
        return Result.success();
    }

    @PostMapping("/resources/{id}/scan")
    public Result<Map<String, Object>> scanResource(@PathVariable long id) throws Exception {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_sto.sto_storage_resource WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "存储资源不存在");
        String endpoint = String.valueOf(rows.get(0).get("endpoint"));
        if (endpoint != null && endpoint.startsWith("webhdfs://")) {
            return scanWebHdfs(id, endpoint);
        }
        if (endpoint != null && endpoint.startsWith("s3://")) {
            return scanS3(id, endpoint, rows.get(0), s3Endpoint);
        }
        if (endpoint != null && endpoint.startsWith("oss://")) {
            return scanS3(id, "s3://" + endpoint.substring("oss://".length()), rows.get(0), ossEndpoint);
        }
        if (endpoint == null || !endpoint.startsWith("file:")) {
            throw new com.dam.platform.common.exception.BusinessException(400, "当前仅支持 file: 本地存储和 webhdfs:// 扫描");
        }
        String raw = endpoint.substring("file:".length());
        Path root = Path.of(fileRoot).toAbsolutePath().normalize();
        Path path = Path.of(raw).toAbsolutePath().normalize();
        if (!path.startsWith(root)) throw new com.dam.platform.common.exception.BusinessException(400, "路径不在允许的存储根目录内");
        if (!Files.exists(path)) throw new com.dam.platform.common.exception.BusinessException(400, "存储路径不存在");
        FileStore store = Files.getFileStore(path);
        BigDecimal capacity = BigDecimal.valueOf(store.getTotalSpace()).divide(BigDecimal.valueOf(1024L * 1024 * 1024), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal used = BigDecimal.valueOf(store.getTotalSpace() - store.getUsableSpace()).divide(BigDecimal.valueOf(1024L * 1024 * 1024), 2, java.math.RoundingMode.HALF_UP);
        jdbc.update("UPDATE dam_sto.sto_storage_resource SET capacity_gb=?,used_gb=? WHERE id=?", capacity, used, id);
        return Result.success(Map.of("id", id, "capacityGb", capacity, "usedGb", used));
    }

    @GetMapping("/resources/{resourceId}/quota")
    public Result<Map<String, Object>> quota(@PathVariable long resourceId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_sto.sto_quota WHERE resource_id=?", resourceId);
        return Result.success(rows.isEmpty() ? Map.of("resourceId", resourceId, "quotaGb", 0, "usedGb", 0) : rows.get(0));
    }

    @PutMapping("/resources/{resourceId}/quota")
    public Result<Void> saveQuota(@PathVariable long resourceId, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_sto.sto_quota(resource_id,resource_type,resource_name,quota_gb,used_gb,status)
                VALUES(?,'STORAGE',?,?,?,?)
                ON CONFLICT (resource_id) WHERE resource_id IS NOT NULL DO UPDATE SET quota_gb=EXCLUDED.quota_gb,used_gb=EXCLUDED.used_gb,
                  status=EXCLUDED.status
                """, resourceId, "resource-" + resourceId, b.getOrDefault("quotaGb", 0), b.getOrDefault("usedGb", 0), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/resources/{resourceId}/quota/check")
    public Result<Map<String, Object>> checkQuota(@PathVariable long resourceId, @RequestBody(required = false) Map<String, Object> b) {
        java.math.BigDecimal add = new java.math.BigDecimal(String.valueOf(b == null ? 0 : b.getOrDefault("addGb", 0)));
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_sto.sto_quota WHERE resource_id=?", resourceId);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "未配置配额");
        java.math.BigDecimal limit = new java.math.BigDecimal(String.valueOf(rows.get(0).get("quota_gb")));
        java.math.BigDecimal used = new java.math.BigDecimal(String.valueOf(rows.get(0).get("used_gb")));
        boolean allowed = limit.signum() <= 0 || used.add(add).compareTo(limit) <= 0;
        return Result.success(Map.of("allowed", allowed, "quotaGb", limit, "usedGb", used, "remainingGb", limit.signum() <= 0 ? -1 : limit.subtract(used)));
    }

    private Result<Map<String, Object>> scanS3(long id, String endpoint, Map<String, Object> resource, String endpointUrl) {
        String without = endpoint.substring("s3://".length());
        int slash = without.indexOf('/');
        String bucket = slash < 0 ? without : without.substring(0, slash);
        String prefix = slash < 0 ? "" : without.substring(slash + 1);
        String accessKey = resource.get("access_key") == null ? null : String.valueOf(resource.get("access_key"));
        String secret = resource.get("secret_key_cipher") == null ? "" : credentialCipher.decrypt(String.valueOf(resource.get("secret_key_cipher")));
        String region = resource.get("region") == null || String.valueOf(resource.get("region")).isBlank() ? "us-east-1" : String.valueOf(resource.get("region"));
        try {
            var builder = software.amazon.awssdk.services.s3.S3Client.builder()
                    .region(software.amazon.awssdk.regions.Region.of(region));
            if (endpointUrl != null && !endpointUrl.isBlank()) {
                builder.endpointOverride(java.net.URI.create(endpointUrl)).forcePathStyle(true);
            }
            if (accessKey != null && !accessKey.isBlank()) {
                builder.credentialsProvider(software.amazon.awssdk.auth.credentials.StaticCredentialsProvider.create(
                        software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create(accessKey, secret)));
            }
            long total = 0;
            int count = 0;
            try (var client = builder.build()) {
                var request = software.amazon.awssdk.services.s3.model.ListObjectsV2Request.builder()
                        .bucket(bucket).prefix(prefix).build();
                for (var page : client.listObjectsV2Paginator(request)) {
                    for (var object : page.contents()) { total += object.size(); count++; }
                }
            }
            java.math.BigDecimal used = java.math.BigDecimal.valueOf(total)
                    .divide(java.math.BigDecimal.valueOf(1024L * 1024 * 1024), 2, java.math.RoundingMode.HALF_UP);
            jdbc.update("UPDATE dam_sto.sto_storage_resource SET used_gb=? WHERE id=?", used, id);
            return Result.success(Map.of("id", id, "usedGb", used, "objectCount", count, "source", "s3"));
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "S3 扫描失败: " + e.getMessage());
        }
    }

    private Result<Map<String, Object>> scanWebHdfs(long id, String endpoint) throws Exception {
        String withoutScheme = endpoint.substring("webhdfs://".length());
        int slash = withoutScheme.indexOf('/');
        String authority = slash < 0 ? withoutScheme : withoutScheme.substring(0, slash);
        String path = slash < 0 ? "/" : withoutScheme.substring(slash);
        String url = "http://" + authority + "/webhdfs/v1" + path + "?op=GETCONTENTSUMMARY";
        java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(5)).build();
        java.net.http.HttpResponse<String> response = client.send(
                java.net.http.HttpRequest.newBuilder(java.net.URI.create(url)).timeout(java.time.Duration.ofSeconds(10)).GET().build(),
                java.net.http.HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) throw new com.dam.platform.common.exception.BusinessException(400, "WebHDFS 返回 " + response.statusCode());
        com.fasterxml.jackson.databind.JsonNode node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response.body()).path("ContentSummary");
        java.math.BigDecimal bytes = java.math.BigDecimal.valueOf(node.path("length").asLong(0));
        java.math.BigDecimal used = bytes.divide(java.math.BigDecimal.valueOf(1024L * 1024 * 1024), 2, java.math.RoundingMode.HALF_UP);
        jdbc.update("UPDATE dam_sto.sto_storage_resource SET used_gb=? WHERE id=?", used, id);
        return Result.success(Map.of("id", id, "usedGb", used, "source", "webhdfs"));
    }

    @GetMapping("/compute")
    public Result<List<Map<String, Object>>> compute() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_compute_resource ORDER BY id DESC"));
    }

    @PostMapping("/compute")
    public Result<Void> createCompute(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_compute_resource(name,engine,endpoint,queue_name,max_slots,used_slots,status) VALUES(?,?,?,?,?,?,?)",
                text(b, "name"), text(b, "engine"), text(b, "endpoint"), text(b, "queueName"), integer(b, "maxSlots"), integer(b, "usedSlots"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/compute/{id}")
    public Result<Void> updateCompute(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_sto.sto_compute_resource SET name=?,engine=?,endpoint=?,queue_name=?,max_slots=?,used_slots=?,status=? WHERE id=?",
                text(b, "name"), text(b, "engine"), text(b, "endpoint"), text(b, "queueName"), integer(b, "maxSlots"), integer(b, "usedSlots"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/compute/{id}")
    public Result<Void> deleteCompute(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_sto.sto_compute_resource WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/tables")
    public Result<List<Map<String, Object>>> tables() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_lakehouse_table ORDER BY id DESC"));
    }

    @PostMapping("/tables")
    public Result<Void> createTable(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_lakehouse_table(table_name,database_name,storage_format,location,partition_spec,data_layer,row_count,size_gb,status) VALUES(?,?,?,?,?,?,?,?,?)",
                text(b, "tableName"), text(b, "databaseName"), text(b, "storageFormat"), text(b, "location"), text(b, "partitionSpec"), text(b, "dataLayer"),
                integer(b, "rowCount"), dec(b, "sizeGb"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/tables/{id}")
    public Result<Void> updateTable(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_sto.sto_lakehouse_table SET table_name=?,database_name=?,storage_format=?,location=?,partition_spec=?,data_layer=?,row_count=?,size_gb=?,status=? WHERE id=?",
                text(b, "tableName"), text(b, "databaseName"), text(b, "storageFormat"), text(b, "location"), text(b, "partitionSpec"), text(b, "dataLayer"),
                integer(b, "rowCount"), dec(b, "sizeGb"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/tables/{id}")
    public Result<Void> deleteTable(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_sto.sto_lakehouse_table WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/tables/{id}/partitions")
    public Result<List<Map<String, Object>>> partitions(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_partition WHERE table_id=? ORDER BY id DESC", id));
    }

    @PostMapping("/tables/{id}/partitions")
    public Result<Void> createPartition(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_partition(table_id,partition_name,row_count,size_gb) VALUES(?,?,?,?)",
                id, text(b, "partitionName"), integer(b, "rowCount"), dec(b, "sizeGb"));
        return Result.success();
    }

    @GetMapping("/quotas")
    public Result<List<Map<String, Object>>> quotas() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_quota ORDER BY id DESC"));
    }

    @PostMapping("/quotas")
    public Result<Void> createQuota(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_quota(resource_type,resource_name,quota_gb,used_gb,status) VALUES(?,?,?,?,?)",
                text(b, "resourceType"), text(b, "resourceName"), dec(b, "quotaGb"), dec(b, "usedGb"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/quotas/{id}")
    public Result<Void> updateQuota(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_sto.sto_quota SET resource_type=?,resource_name=?,quota_gb=?,used_gb=?,status=? WHERE id=?",
                text(b, "resourceType"), text(b, "resourceName"), dec(b, "quotaGb"), dec(b, "usedGb"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @GetMapping("/tiering/policies")
    public Result<List<Map<String, Object>>> tierPolicies() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_tier_policy ORDER BY id DESC"));
    }

    @PostMapping("/tiering/policies")
    public Result<Void> createTierPolicy(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_tier_policy(name,hot_days,cold_days,archive_days,enabled) VALUES(?,?,?,?,?)",
                text(b, "name"), integer(b, "hotDays"), integer(b, "coldDays"), integer(b, "archiveDays"), bool(b, "enabled"));
        return Result.success();
    }

    @PostMapping("/tiering/execute")
    public Result<Map<String, Object>> executeTiering() {
        return Result.success(Map.of("executed", true, "tables", count("dam_sto.sto_lakehouse_table"), "policies", count("dam_sto.sto_tier_policy")));
    }

    @GetMapping("/file-scans")
    public Result<List<Map<String, Object>>> fileScans() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_file_scan ORDER BY id DESC"));
    }

    @PostMapping("/file-scans")
    public Result<Void> createFileScan(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_file_scan(table_id,file_count,small_file_count,status) VALUES(?,?,?,?)",
                b.get("tableId"), integer(b, "fileCount"), integer(b, "smallFileCount"), textOr(b, "status", "PENDING"));
        return Result.success();
    }

    private long count(String table) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }
    private BigDecimal number(String sql) {
        BigDecimal n = jdbc.queryForObject(sql, BigDecimal.class);
        return n == null ? BigDecimal.ZERO : n;
    }
    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Integer integer(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?0:((Number)v).intValue(); }
    private static BigDecimal dec(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?BigDecimal.ZERO:new BigDecimal(String.valueOf(v)); }
    private static boolean bool(Map<String,Object> b, String k) { Object v=b.get(k); return v==null || Boolean.parseBoolean(String.valueOf(v)); }
}
