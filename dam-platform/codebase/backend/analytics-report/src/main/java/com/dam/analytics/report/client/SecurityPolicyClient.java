package com.dam.analytics.report.client;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SecurityPolicyClient {

    private static final Pattern FROM_PATTERN = Pattern.compile("(?i)\\bfrom\\s+([a-zA-Z0-9_.]+)");

    private final RestClient client;
    private final boolean enabled;
    private final boolean required;

    public SecurityPolicyClient(@Value("${dam.security-policy-enabled:false}") boolean enabled,
                                @Value("${dam.security-policy-required:false}") boolean required,
                                @Value("${dam.security-url:http://127.0.0.1:8086}") String baseUrl) {
        this.enabled = enabled;
        this.required = required;
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    public String apply(String sql) {
        if (!enabled || sql == null) return sql;
        String effective = sql;
        Set<String> tables = new LinkedHashSet<>();
        Matcher matcher = FROM_PATTERN.matcher(sql);
        while (matcher.find()) {
            String table = matcher.group(1);
            if (table.contains(".")) table = table.substring(table.lastIndexOf('.') + 1);
            tables.add(table);
        }
        if (tables.isEmpty()) return sql;
        try {
            String role = "";
            try {
                Object roles = StpUtil.getExtra("roles");
                role = roles == null ? "" : String.valueOf(roles);
            } catch (Exception ignored) { }
            for (String table : tables) {
                String token = "";
            try { token = StpUtil.getTokenValue(); } catch (Exception ignored) { }
            Map<?, ?> response = client.post().uri("/api/security/data-policies/apply")
                        .header("token", token)
                        .body(Map.of("sql", effective, "tableName", table, "roleCode", role))
                        .retrieve().body(Map.class);
                Object data = response == null ? null : response.get("data");
                if (data instanceof Map<?, ?> map) {
                    Object next = map.get("maskedSql") != null ? map.get("maskedSql") : map.get("sql");
                    if (next != null) effective = String.valueOf(next);
                }
            }
            return effective;
        } catch (Exception e) {
            if (required) throw new com.dam.platform.common.exception.BusinessException(403, "安全策略服务不可用，已拒绝查询");
            log.warn("安全策略改写失败，使用原 SQL: {}", e.getMessage());
        }
        return sql;
    }
}
