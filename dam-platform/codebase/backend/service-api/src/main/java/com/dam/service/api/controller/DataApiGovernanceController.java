package com.dam.service.api.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/data-service")
public class DataApiGovernanceController {

    private final JdbcTemplate jdbc;

    public DataApiGovernanceController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/apis/{apiId}/versions")
    public Result<List<Map<String, Object>>> versions(@PathVariable long apiId) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dsp.data_api_version WHERE api_id=? ORDER BY version DESC", apiId));
    }

    @PostMapping("/apis/{apiId}/versions")
    public Result<Map<String, Object>> createVersion(@PathVariable long apiId, @RequestBody Map<String, Object> b) {
        Integer max = jdbc.queryForObject("SELECT COALESCE(MAX(version),0) FROM dam_dsp.data_api_version WHERE api_id=?", Integer.class, apiId);
        int next = max == null ? 1 : max + 1;
        Long id = jdbc.queryForObject("INSERT INTO dam_dsp.data_api_version(api_id,version,spec_json,status) VALUES(?,?,?,'DRAFT') RETURNING id",
                Long.class, apiId, next, text(b, "specJson"));
        return Result.success(Map.of("id", id, "version", next, "status", "DRAFT"));
    }

    @PostMapping("/apis/{apiId}/versions/{versionId}/publish")
    public Result<Void> publishVersion(@PathVariable long apiId, @PathVariable long versionId) {
        jdbc.update("UPDATE dam_dsp.data_api_version SET status='PUBLISHED',published_at=CURRENT_TIMESTAMP WHERE id=? AND api_id=?", versionId, apiId);
        return Result.success();
    }

    @GetMapping("/apis/{apiId}/versions/{versionId}/diff/{otherVersionId}")
    public Result<Map<String, Object>> diffVersions(@PathVariable long apiId, @PathVariable long versionId, @PathVariable long otherVersionId) {
        List<Map<String, Object>> a = jdbc.queryForList("SELECT * FROM dam_dsp.data_api_version WHERE id=? AND api_id=?", versionId, apiId);
        List<Map<String, Object>> b = jdbc.queryForList("SELECT * FROM dam_dsp.data_api_version WHERE id=? AND api_id=?", otherVersionId, apiId);
        if (a.isEmpty() || b.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "版本不存在");
        Map<String, Object> left = parseObject(String.valueOf(a.get(0).get("spec_json")));
        Map<String, Object> right = parseObject(String.valueOf(b.get(0).get("spec_json")));
        List<String> added = new ArrayList<>();
        List<String> removed = new ArrayList<>();
        Map<String, Object> changed = new LinkedHashMap<>();
        for (String key : right.keySet()) {
            if (!left.containsKey(key)) added.add(key);
            else if (!java.util.Objects.equals(left.get(key), right.get(key))) changed.put(key, Map.of("before", left.get(key), "after", right.get(key)));
        }
        for (String key : left.keySet()) if (!right.containsKey(key)) removed.add(key);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("same", added.isEmpty() && removed.isEmpty() && changed.isEmpty());
        data.put("beforeVersion", a.get(0).get("version"));
        data.put("afterVersion", b.get(0).get("version"));
        data.put("added", added);
        data.put("removed", removed);
        data.put("changed", changed);
        return Result.success(data);
    }

    @PostMapping("/apis/{apiId}/versions/{versionId}/deprecate")
    public Result<Void> deprecateVersion(@PathVariable long apiId, @PathVariable long versionId) {
        jdbc.update("UPDATE dam_dsp.data_api_version SET status='DEPRECATED' WHERE id=? AND api_id=?", versionId, apiId);
        return Result.success();
    }

    @GetMapping("/apis/{apiId}/quota")
    public Result<Map<String, Object>> quota(@PathVariable long apiId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dsp.data_api_quota WHERE api_id=?", apiId);
        return Result.success(rows.isEmpty() ? Map.of("apiId", apiId, "dailyLimit", 0, "monthlyLimit", 0) : rows.get(0));
    }

    @PutMapping("/apis/{apiId}/quota")
    public Result<Void> saveQuota(@PathVariable long apiId, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dsp.data_api_quota(api_id,daily_limit,monthly_limit,used_today,used_month,status)
                VALUES(?,?,?,?,?,?)
                ON CONFLICT (api_id) DO UPDATE SET daily_limit=EXCLUDED.daily_limit,
                  monthly_limit=EXCLUDED.monthly_limit,status=EXCLUDED.status,updated_at=CURRENT_TIMESTAMP
                """, apiId, lng(b, "dailyLimit"), lng(b, "monthlyLimit"), lng(b, "usedToday"), lng(b, "usedMonth"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/apis/{apiId}/quota/consume")
    public Result<Map<String, Object>> consumeQuota(@PathVariable long apiId, @RequestBody(required = false) Map<String, Object> b) {
        long count = b == null ? 1 : lng(b, "count");
        if (count <= 0) throw new com.dam.platform.common.exception.BusinessException(400, "count 必须大于 0");
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dsp.data_api_quota WHERE api_id=?", apiId);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "API 未配置配额");
        int updated = jdbc.update("""
                UPDATE dam_dsp.data_api_quota
                SET used_today=used_today+?, used_month=used_month+?, updated_at=CURRENT_TIMESTAMP
                WHERE api_id=? AND (daily_limit=0 OR used_today+?<=daily_limit)
                  AND (monthly_limit=0 OR used_month+?<=monthly_limit)
                """, count, count, apiId, count, count);
        if (updated == 0) throw new com.dam.platform.common.exception.BusinessException(429, "API 配额已用尽");
        Map<String, Object> q = jdbc.queryForMap("SELECT * FROM dam_dsp.data_api_quota WHERE api_id=?", apiId);
        long daily = q.get("daily_limit") == null ? 0 : ((Number) q.get("daily_limit")).longValue();
        long monthly = q.get("monthly_limit") == null ? 0 : ((Number) q.get("monthly_limit")).longValue();
        long usedToday = q.get("used_today") == null ? 0 : ((Number) q.get("used_today")).longValue();
        long usedMonth = q.get("used_month") == null ? 0 : ((Number) q.get("used_month")).longValue();
        long remainDaily = daily <= 0 ? -1 : daily - usedToday;
        long remainMonthly = monthly <= 0 ? -1 : monthly - usedMonth;
        return Result.success(Map.of("apiId", apiId, "consumed", count, "remainingDaily", remainDaily, "remainingMonthly", remainMonthly));
    }

    @GetMapping("/sdk/javascript")
    public ResponseEntity<String> sdkJavascript() {
        StringBuilder sb = new StringBuilder("// Generated DAM Data Service SDK\n");
        sb.append("export class DamDataService {\n  constructor(baseUrl, token) { this.baseUrl=baseUrl; this.token=token; }\n");
        sb.append("  async request(method, path, body) { const r=await fetch(this.baseUrl+path,{method,headers:{'Content-Type':'application/json','token':this.token},body:body?JSON.stringify(body):undefined}); if(!r.ok) throw new Error(await r.text()); return r.json(); }\n");
        for (Map<String,Object> api : jdbc.queryForList("SELECT * FROM dam_dsp.data_api WHERE deleted_at IS NULL AND status='ACTIVE' ORDER BY id")) {
            String code = String.valueOf(api.get("api_code")).replaceAll("[^a-zA-Z0-9_]", "_");
            sb.append("  ").append(code).append("(body) { return this.request('")
                    .append(api.get("method")).append("','").append(api.get("path")).append("', body); }\n");
        }
        sb.append("}\n");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dam-data-service-sdk.js")
                .contentType(MediaType.TEXT_PLAIN).body(sb.toString());
    }

    @GetMapping("/sdk/java")
    public ResponseEntity<String> sdkJava() {
        StringBuilder sb = new StringBuilder("// Generated DAM Data Service Java SDK\n");
        sb.append("import java.net.URI;\nimport java.net.http.*;\nimport java.time.Duration;\n\n");
        sb.append("public class DamDataService {\n");
        sb.append("  private final String baseUrl; private final String token; private final HttpClient client = HttpClient.newHttpClient();\n");
        sb.append("  public DamDataService(String baseUrl, String token) { this.baseUrl=baseUrl; this.token=token; }\n");
        sb.append("  private String request(String method, String path, String body) throws Exception {\n");
        sb.append("    HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(baseUrl+path)).timeout(Duration.ofSeconds(30)).header(\"Content-Type\",\"application/json\").header(\"token\",token);\n");
        sb.append("    b=b.method(method, body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body));\n");
        sb.append("    return client.send(b.build(), HttpResponse.BodyHandlers.ofString()).body();\n  }\n");
        for (Map<String,Object> api : jdbc.queryForList("SELECT * FROM dam_dsp.data_api WHERE deleted_at IS NULL AND status='ACTIVE' ORDER BY id")) {
            String code = String.valueOf(api.get("api_code")).replaceAll("[^a-zA-Z0-9_]", "_");
            sb.append("  // ").append(api.get("method")).append(' ').append(api.get("path")).append("\n");
            sb.append("  public String ").append(code).append("(String body) throws Exception { return request(\"")
                    .append(api.get("method")).append("\",\"").append(api.get("path")).append("\", body); }\n");
        }
        sb.append("}\n");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=DamDataService.java")
                .contentType(MediaType.TEXT_PLAIN).body(sb.toString());
    }

    @GetMapping("/sdk")
    public Result<Map<String, Object>> sdk() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("language", "JavaScript/Java");
        data.put("auth", "API Key or platform token");
        data.put("basePath", "/open-api/v1");
        data.put("apis", jdbc.queryForList("SELECT api_code,api_name,path,method,status FROM dam_dsp.data_api WHERE deleted_at IS NULL ORDER BY id"));
        return Result.success(data);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> parseObject(String json) {
        try { return new com.fasterxml.jackson.databind.ObjectMapper().readValue(json == null ? "{}" : json, Map.class); }
        catch (Exception e) { return Map.of(); }
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?0L:((Number)v).longValue(); }
}
