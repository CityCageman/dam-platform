package com.dam.ai.modelgateway.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/model-gateway")
public class ModelProviderController {

    private final ObjectProvider<JdbcTemplate> jdbcProvider;
    private final ObjectProvider<com.dam.platform.common.security.CredentialCipher> cipherProvider;

    public ModelProviderController(ObjectProvider<JdbcTemplate> jdbcProvider,
                                   ObjectProvider<com.dam.platform.common.security.CredentialCipher> cipherProvider) {
        this.jdbcProvider = jdbcProvider;
        this.cipherProvider = cipherProvider;
    }

    @GetMapping("/providers")
    public Result<List<Map<String, Object>>> providers() {
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc == null) return Result.success(List.of());
        return Result.success(jdbc.queryForList("SELECT id,name,base_url,default_model,api_key_masked,status,health_status,weight,created_at FROM dam_ai.model_provider ORDER BY id"));
    }

    @PostMapping("/providers")
    public Result<Void> createProvider(@RequestBody Map<String, Object> b) {
        JdbcTemplate jdbc = requireJdbc();
        String key = b.get("apiKey") == null ? null : String.valueOf(b.get("apiKey"));
        String masked = key == null || key.isBlank() ? null : key.substring(0, Math.min(4, key.length())) + "****";
        String cipher = null;
        if (key != null && !key.isBlank()) {
            var cipherBean = cipherProvider.getIfAvailable();
            cipher = cipherBean == null ? key : cipherBean.encrypt(key);
        }
        jdbc.update("INSERT INTO dam_ai.model_provider(name,base_url,default_model,api_key_masked,api_key_cipher,status,weight) VALUES(?,?,?,?,?,?,?)",
                b.get("name"), b.get("baseUrl"), b.get("defaultModel"), masked, cipher, b.getOrDefault("status", "ACTIVE"), b.getOrDefault("weight", 100));
        return Result.success();
    }

    @PostMapping("/providers/{id}/check")
    public Result<Map<String, Object>> checkProvider(@PathVariable long id) throws Exception {
        JdbcTemplate jdbc = requireJdbc();
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_ai.model_provider WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "供应商不存在");
        String baseUrl = String.valueOf(rows.get(0).get("base_url"));
        long start = System.currentTimeMillis();
        String status = "DOWN";
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(3)).build();
            java.net.http.HttpResponse<Void> response = client.send(
                    java.net.http.HttpRequest.newBuilder(java.net.URI.create(baseUrl)).timeout(java.time.Duration.ofSeconds(5)).GET().build(),
                    java.net.http.HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 500) status = "UP";
        } catch (Exception ignored) { }
        long latency = System.currentTimeMillis() - start;
        jdbc.update("UPDATE dam_ai.model_provider SET health_status=? WHERE id=?", status, id);
        return Result.success(Map.of("id", id, "status", status, "latencyMs", latency));
    }

    @GetMapping("/routes")
    public Result<List<Map<String, Object>>> routes() {
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc == null) return Result.success(List.of());
        return Result.success(jdbc.queryForList("""
                SELECT r.*, p.name AS provider_name FROM dam_ai.model_route r
                LEFT JOIN dam_ai.model_provider p ON p.id=r.provider_id ORDER BY r.agent_type
                """));
    }

    @PostMapping("/routes")
    public Result<Void> saveRoute(@RequestBody Map<String, Object> b) {
        JdbcTemplate jdbc = requireJdbc();
        jdbc.update("""
                INSERT INTO dam_ai.model_route(agent_type,provider_id,model,status,updated_at)
                VALUES(?,?,?,?,CURRENT_TIMESTAMP)
                ON CONFLICT (agent_type) DO UPDATE SET provider_id=EXCLUDED.provider_id,model=EXCLUDED.model,
                  status=EXCLUDED.status,updated_at=CURRENT_TIMESTAMP
                """, b.get("agentType"), b.get("providerId"), b.get("model"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    private JdbcTemplate requireJdbc() {
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc == null) throw new com.dam.platform.common.exception.BusinessException(503, "模型网关未配置数据源");
        return jdbc;
    }
}
