package com.dam.ai.modelgateway.service;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

@Service
public class GatewayApiKeyService {

    private final ObjectProvider<JdbcTemplate> jdbcProvider;

    public GatewayApiKeyService(ObjectProvider<JdbcTemplate> jdbcProvider) {
        this.jdbcProvider = jdbcProvider;
    }

    private JdbcTemplate jdbc() {
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc == null) throw new IllegalStateException("AI 数据源未配置");
        return jdbc;
    }

    public Map<String, Object> create(String name) {
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        String raw = "dam_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        jdbc().update("INSERT INTO dam_ai.gateway_api_key(name,key_hash,key_prefix) VALUES(?,?,?)",
                name, sha256(raw), raw.substring(0, 12));
        return Map.of("name", name, "apiKey", raw, "prefix", raw.substring(0, 12));
    }

    public List<Map<String, Object>> list() {
        return jdbc().queryForList("SELECT id,name,key_prefix,status,created_at FROM dam_ai.gateway_api_key ORDER BY id DESC");
    }

    public boolean valid(String raw) {
        if (raw == null || raw.isBlank()) return false;
        Integer count = jdbc().queryForObject("SELECT COUNT(*) FROM dam_ai.gateway_api_key WHERE key_hash=? AND status='ACTIVE'",
                Integer.class, sha256(raw));
        return count != null && count > 0;
    }

    public void revoke(long id) {
        jdbc().update("UPDATE dam_ai.gateway_api_key SET status='REVOKED' WHERE id=?", id);
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
