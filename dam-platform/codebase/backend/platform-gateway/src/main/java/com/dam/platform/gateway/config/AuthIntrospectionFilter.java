package com.dam.platform.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Set;

/**
 * 每次受保护请求调用认证服务 introspection，支持多网关实例共享退出状态。
 */
@Component
public class AuthIntrospectionFilter implements GlobalFilter, Ordered {

    private static final Set<String> SKIP = Set.of(
            "/api/auth/login", "/api/auth/public-key", "/api/auth/introspect");

    private final WebClient client;

    public AuthIntrospectionFilter(
            @Value("${dam.auth-introspect-url:http://127.0.0.1:8081/api/auth/introspect}") String url) {
        this.client = WebClient.builder().baseUrl(url).build();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String token = exchange.getRequest().getHeaders().getFirst("token");
        if (!path.startsWith("/api/") || SKIP.contains(path) || token == null || token.isBlank()) {
            return chain.filter(exchange);
        }
        return client.get().header("token", token).retrieve().bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(3))
                .flatMap(body -> {
                    Object code = body.get("code");
                    if (code instanceof Number n && n.intValue() == 200) return chain.filter(exchange);
                    return unauthorized(exchange);
                })
                .onErrorResume(e -> unauthorized(exchange));
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        byte[] body = "{\"code\":401,\"message\":\"登录已失效，请重新登录\"}"
                .getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(
                Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -90;
    }
}
