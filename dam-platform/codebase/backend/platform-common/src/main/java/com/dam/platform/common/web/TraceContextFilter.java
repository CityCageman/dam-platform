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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import jakarta.annotation.PreDestroy;

@Slf4j
@Component
public class TraceContextFilter extends OncePerRequestFilter {

    @Value("${dam.observability.url:}")
    private String observabilityUrl;

    @Value("${spring.application.name:service}")
    private String serviceName;

    private final ExecutorService reporter = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "trace-reporter");
        thread.setDaemon(true);
        return thread;
    });

    @PreDestroy
    public void shutdown() { reporter.shutdownNow(); }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String traceId = request.getHeader("X-Trace-Id");
        if (traceId == null || traceId.isBlank()) traceId = UUID.randomUUID().toString().replace("-", "");
        String parentSpanId = request.getHeader("X-Span-Id");
        if (parentSpanId == null || parentSpanId.isBlank()) parentSpanId = request.getHeader("X-Parent-Span-Id");
        String spanId = UUID.randomUUID().toString().replace("-", "");
        MDC.put("traceId", traceId);
        response.setHeader("X-Trace-Id", traceId);
        response.setHeader("X-Span-Id", spanId);
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            MDC.remove("traceId");
            if (observabilityUrl != null && !observabilityUrl.isBlank()) {
                String method = request.getMethod(), uri = request.getRequestURI();
                String status = String.valueOf(response.getStatus());
                long durationMs = duration;
                String finalTraceId = traceId;
                String finalParent = parentSpanId;
                String finalSpanId = spanId;
                reporter.submit(() -> {
                    try {
                        RestClient.create(observabilityUrl).post().uri("/api/observability/traces")
                                .body(Map.of("traceId", finalTraceId, "serviceName", serviceName,
                                        "spanName", method + " " + uri, "status", status, "durationMs", durationMs,
                                        "parentSpanId", finalParent == null ? "" : finalParent,
                                        "spanId", finalSpanId))
                                .retrieve().toBodilessEntity();
                    } catch (Exception e) {
                        log.warn("trace 上报失败: {}", e.getMessage());
                    }
                });
            }
        }
    }
}
