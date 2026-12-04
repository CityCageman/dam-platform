package com.dam.analytics.report.client;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SecurityPolicyClient {

    private static final Pattern FROM_PATTERN = Pattern.compile("(?i)\\bfrom\\s+([a-zA-Z0-9_.]+)");

    private final RestClient client;
    private final boolean enabled;

    public SecurityPolicyClient(@Value("${dam.security-policy-enabled:false}") boolean enabled,
                                @Value("${dam.security-url:http://127.0.0.1:8086}") String baseUrl) {
        this.enabled = enabled;
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    public String apply(String sql) {
        if (!enabled || sql == null) return sql;
        Matcher matcher = FROM_PATTERN.matcher(sql);
        if (!matcher.find()) return sql;
        String table = matcher.group(1);
        if (table.contains(".")) table = table.substring(table.lastIndexOf('.') + 1);
        try {
            Object roles = StpUtil.getExtra("roles");
            String role = roles == null ? "" : String.valueOf(roles);
            Map<?, ?> response = client.post().uri("/api/security/data-policies/apply")
                    .header("token", StpUtil.getTokenValue())
                    .body(Map.of("sql", sql, "tableName", table, "roleCode", role))
                    .retrieve().body(Map.class);
            Object data = response == null ? null : response.get("data");
            if (data instanceof Map<?, ?> map && map.get("sql") != null) return String.valueOf(map.get("sql"));
        } catch (Exception e) {
            log.warn("安全策略改写失败，使用原 SQL: {}", e.getMessage());
        }
        return sql;
    }
}
