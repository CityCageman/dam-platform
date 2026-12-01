package com.dam.platform.gateway.config;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 网关退出令牌黑名单。Sa-Token 无状态 JWT 本身不能被 logout 撤销，
 * 因此网关在 /api/auth/logout 时记录 token，直到 token 过期。
 */
@Component
public class TokenRevocationFilter implements GlobalFilter, Ordered {

    private static final long TTL_MS = 15 * 60 * 1000L;
    private final Map<String, Long> revoked = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String token = exchange.getRequest().getHeaders().getFirst("token");
        long now = System.currentTimeMillis();
        revoked.entrySet().removeIf(e -> e.getValue() < now);

        if (token != null && !token.isBlank()) {
            if ("/api/auth/logout".equals(path)) {
                revoked.put(token, now + TTL_MS);
            } else if (revoked.containsKey(token)) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                exchange.getResponse().getHeaders().add("Content-Type", "application/json;charset=UTF-8");
                byte[] body = "{\"code\":401,\"message\":\"登录已退出，请重新登录\"}"
                        .getBytes(StandardCharsets.UTF_8);
                return exchange.getResponse().writeWith(
                        Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
            }
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
