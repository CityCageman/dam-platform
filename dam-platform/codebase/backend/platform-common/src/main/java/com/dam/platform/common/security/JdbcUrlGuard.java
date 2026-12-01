package com.dam.platform.common.security;

import com.dam.platform.common.exception.BusinessException;

import java.util.Locale;

/** 阻止云元数据地址和明显的本机回环 JDBC 出站探测。 */
public final class JdbcUrlGuard {

    private static final String[] BLOCKED = {
            "169.254.169.254", "metadata.google.internal", "100.100.100.200",
            "fd00:ec2::254", "metadata.azure.com", "127.0.0.1", "localhost", "0.0.0.0", "::1"
    };

    private JdbcUrlGuard() {
    }

    public static void check(String jdbcUrl) {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new BusinessException(400, "JDBC URL 不能为空");
        }
        String lower = jdbcUrl.toLowerCase(Locale.ROOT);
        for (String blocked : BLOCKED) {
            if (lower.contains(blocked)) {
                throw new BusinessException(400, "JDBC 目标地址不允许访问: " + blocked);
            }
        }
    }
}
