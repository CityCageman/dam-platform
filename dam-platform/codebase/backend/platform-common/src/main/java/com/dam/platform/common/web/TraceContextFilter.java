package com.dam.platform.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class TraceContextFilter extends OncePerRequestFilter {

    @Value("${dam.observability.url:}")
    private String observabilityUrl;

    @Value("${spring.application.name:service}")
    private String serviceName;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String traceId = request.getHeader("X-Trace-Id");
        if (traceId == null || traceId.isBlank()) traceId = UUID.randomUUID().toString().replace("-", "");
        MDC.put("traceId", traceId);
        response.setHeader("X-Trace-Id", traceId);
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            MDC.remove("traceId");
            if (observabilityUrl != null && !observabilityUrl.isBlank()) {
                try {
                    RestClient.create(observabilityUrl).post().uri("/api/observability/traces")
                            .body(Map.of("traceId", traceId, "serviceName", serviceName,
                                    "spanName", request.getMethod() + " " + request.getRequestURI(),
                                    "status", String.valueOf(response.getStatus()), "durationMs", duration))
                            .retrieve().toBodilessEntity();
                } catch (Exception e) {
                    log.warn("trace 上报失败: {}", e.getMessage());
                }
            }
        }
    }
}
