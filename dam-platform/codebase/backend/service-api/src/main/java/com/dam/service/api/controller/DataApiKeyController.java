package com.dam.service.api.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

@RestController
@RequestMapping("/api/data-service/api-keys")
public class DataApiKeyController {

    private final JdbcTemplate jdbc;
    private final SecureRandom random = new SecureRandom();

    public DataApiKeyController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT id,name,key_prefix,status,created_at,last_used_at FROM dam_dsp.data_api_key ORDER BY id DESC"));
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> b) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String plain = "dam_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        String prefix = plain.substring(0, 12);
        jdbc.update("INSERT INTO dam_dsp.data_api_key(name,key_prefix,key_hash,status) VALUES(?,?,?,'ACTIVE')",
                b.get("name"), prefix, sha256(plain));
        return Result.success(Map.of("name", b.get("name"), "key", plain, "prefix", prefix));
    }

    @PostMapping("/{id}/revoke")
    public Result<Void> revoke(@PathVariable long id) {
        jdbc.update("UPDATE dam_dsp.data_api_key SET status='REVOKED' WHERE id=?", id);
        return Result.success();
    }

    @PostMapping("/verify")
    public Result<Map<String, Object>> verify(@RequestBody Map<String, Object> b) {
        String key = b.get("key") == null ? null : String.valueOf(b.get("key"));
        if (key == null || key.isBlank()) throw new com.dam.platform.common.exception.BusinessException(400, "key 不能为空");
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dsp.data_api_key WHERE key_hash=? AND status='ACTIVE'", sha256(key));
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(401, "API Key 无效");
        jdbc.update("UPDATE dam_dsp.data_api_key SET last_used_at=CURRENT_TIMESTAMP WHERE id=?", rows.get(0).get("id"));
        return Result.success(Map.of("valid", true, "name", rows.get(0).get("name")));
    }

    private static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : digest) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
