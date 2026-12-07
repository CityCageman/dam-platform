package com.dam.platform.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class TraceCollectorFilter implements GlobalFilter, Ordered {

    private final WebClient client;

    @Value("${dam.observability.url:}")
    private String observabilityUrl;

    public TraceCollectorFilter(WebClient.Builder builder) {
        this.client = builder.build();
    }

    @Override
    public Mono<Void> filter(org.springframework.web.server.ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.currentTimeMillis();
        String traceId = UUID.randomUUID().toString().replace("-", "");
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();
        return chain.filter(exchange).doFinally(signal -> {
            if (observabilityUrl == null || observabilityUrl.isBlank()) return;
            long duration = System.currentTimeMillis() - start;
            String status = exchange.getResponse().getStatusCode() == null
                    ? "UNKNOWN" : String.valueOf(exchange.getResponse().getStatusCode().value());
            Mono.fromRunnable(() -> client.post()
                    .uri(observabilityUrl + "/api/observability/traces")
                    .bodyValue(Map.of("traceId", traceId, "serviceName", "gateway",
                            "spanName", method + " " + path, "status", status, "durationMs", duration))
                    .retrieve().toBodilessEntity().block())
                    .subscribeOn(Schedulers.boundedElastic()).subscribe();
        });
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
