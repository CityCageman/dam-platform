package com.dam.ai.modelgateway.service;

import com.dam.ai.modelgateway.config.ModelConfigProperties;
import com.dam.ai.modelgateway.config.ModelGatewayProperties;
import com.dam.ai.modelgateway.dto.ChatCompletionResponse;
import com.dam.ai.modelgateway.dto.ChatRequest;
import com.dam.platform.common.exception.BusinessException;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 智能体业务服务
 * <p>
 * 流式对话通过 SseEmitter 转发上游增量；一次性完成供业务嵌入调用。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelGatewayService {

    private final ModelGatewayClient agentClient;
    private final ModelGatewayProperties properties;
    private final ModelProviderRegistry providerRegistry;

    @org.springframework.beans.factory.annotation.Value("${dam.ai.max-retries:1}")
    private int maxRetries;

    @org.springframework.beans.factory.annotation.Value("${dam.ai.rate-limit-per-minute:0}")
    private int rateLimitPerMinute;

    private final java.util.concurrent.atomic.AtomicInteger windowCount = new java.util.concurrent.atomic.AtomicInteger();
    private volatile long windowStart = System.currentTimeMillis();
    private final ObjectProvider<JdbcTemplate> jdbcProvider;

    /** 流式转发线程池（阻塞式 HTTP 调用在独立线程执行，避免占用 Servlet 线程） */
    private final ExecutorService streamExecutor = Executors.newCachedThreadPool();

    /**
     * 流式对话，SSE 事件约定：
     * <ul>
     *   <li>{@code {"reasoning":"思考文本"}} 思考过程增量</li>
     *   <li>{@code {"delta":"文本片段"}} 最终结论增量</li>
     *   <li>{@code {"done":true}} 正常结束</li>
     *   <li>{@code {"error":"错误信息"}} 出错</li>
     * </ul>
     */
    public SseEmitter streamChat(ChatRequest request) {
        ModelConfigProperties resolved = providerRegistry.resolve(request.getAgentType());
        final ModelConfigProperties config = resolved == null ? properties.of(request.getAgentType()) : resolved;
        long timeoutMs = config.getTimeoutSeconds() * 1000L + 10_000L;
        SseEmitter emitter = new SseEmitter(timeoutMs);

        streamExecutor.submit(() -> {
            try {
                agentClient.streamChat(
                        config, request.getMessages(), request.getModel(), request.getTemperature(), request.getMaxTokens(),
                        reasoning -> send(emitter, Map.of("reasoning", reasoning)),
                        delta -> send(emitter, Map.of("delta", delta)),
                        error -> send(emitter, Map.of("error", error)));
                send(emitter, Map.of("done", true));
                emitter.complete();
            } catch (Exception e) {
                log.error("智能体流式调用失败", e);
                try {
                    send(emitter, Map.of("error", "智能体调用失败: " + e.getMessage()));
                    emitter.complete();
                } catch (Exception ignored) {
                    // 客户端已断开连接，忽略
                }
            }
        });
        return emitter;
    }

    private void checkRateLimit() {
        if (rateLimitPerMinute <= 0) return;
        long now = System.currentTimeMillis();
        if (now - windowStart >= 60_000) {
            synchronized (this) {
                if (now - windowStart >= 60_000) { windowStart = now; windowCount.set(0); }
            }
        }
        if (windowCount.incrementAndGet() > rateLimitPerMinute) {
            throw new BusinessException(429, "AI 调用超过每分钟限额");
        }
    }

    /**
     * 一次性完成（业务嵌入：生成资产描述、工单摘要等）
     */
    public ChatCompletionResponse complete(ChatRequest request) {
        checkRateLimit();
        ModelConfigProperties resolved = providerRegistry.resolve(request.getAgentType());
        final ModelConfigProperties config = resolved == null ? properties.of(request.getAgentType()) : resolved;
        Exception last = null;
        for (int attempt = 0; attempt <= Math.max(0, maxRetries); attempt++) {
        try {
            ChatCompletionResponse response = agentClient.complete(config, request.getMessages(), request.getModel(), request.getTemperature(), request.getMaxTokens());
            try {
                JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
                if (jdbc != null) jdbc.update("INSERT INTO dam_ai.model_usage(agent_type,model,prompt_tokens,completion_tokens,total_tokens) VALUES(?,?,?,?,?)",
                        request.getAgentType(), response.getModel(), response.getPromptTokens(), response.getCompletionTokens(), response.getTotalTokens());
            } catch (Exception ignored) { }
            return response;
        } catch (Exception e) {
            last = e;
            if (attempt < maxRetries) log.warn("智能体调用失败，准备重试: attempt={}, error={}", attempt + 1, e.getMessage());
        }
        }
        log.error("智能体一次性调用失败", last);
        throw new BusinessException("智能体调用失败: " + (last == null ? "未知错误" : last.getMessage()));
    }

    /** 发送一个 SSE 事件，失败（客户端断开）时抛异常以终止上游读取 */
    private void send(SseEmitter emitter, Map<String, ?> data) {
        try {
            emitter.send(data);
        } catch (Exception e) {
            throw new IllegalStateException("SSE 发送失败", e);
        }
    }

    @PreDestroy
    public void shutdown() {
        streamExecutor.shutdownNow();
    }
}
