package com.dam.ai.modelgateway.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.dam.ai.modelgateway.dto.ChatCompletionResponse;
import com.dam.ai.modelgateway.dto.ChatRequest;
import com.dam.ai.modelgateway.service.ModelGatewayService;
import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 模型网关接口
 * <p>
 * 提供：
 * <ul>
 *   <li>流式对话（独立聊天窗口，SSE 返回）</li>
 *   <li>一次性完成（业务嵌入，如生成资产描述/工单摘要）</li>
 * </ul>
 *
 * @author DAM Platform
 */
@RestController
@RequestMapping({"/api/model-gateway", "/api/agent"})
@RequiredArgsConstructor
public class ModelGatewayController {

    private final ModelGatewayService gatewayService;
    private final com.dam.ai.modelgateway.service.GatewayApiKeyService apiKeyService;
    private final org.springframework.beans.factory.ObjectProvider<JdbcTemplate> jdbcProvider;

    /**
     * 流式对话（独立聊天窗口）
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chat(@Valid @RequestBody ChatRequest request) {
        StpUtil.checkLogin();
        return gatewayService.streamChat(request);
    }

    /**
     * 一次性完成（业务嵌入）
     */
    @GetMapping("/usage/summary")
    public Result<Map<String, Object>> usageSummary() {
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        Map<String, Object> data = new LinkedHashMap<>();
        if (jdbc == null) {
            data.put("total", Map.of("tokens", 0, "calls", 0));
            data.put("byModel", List.of());
            return Result.success(data);
        }
        data.put("total", jdbc.queryForMap("SELECT COALESCE(SUM(total_tokens),0) AS tokens, COUNT(*) AS calls FROM dam_ai.model_usage"));
        data.put("byModel", jdbc.queryForList("SELECT model, SUM(total_tokens) AS tokens, COUNT(*) AS calls FROM dam_ai.model_usage GROUP BY model ORDER BY tokens DESC"));
        return Result.success(data);
    }

    @PostMapping("/complete")
    public Result<ChatCompletionResponse> complete(@Valid @RequestBody ChatRequest request,
                                                   @RequestHeader(value = "X-API-Key", required = false) String apiKey) {
        if (!apiKeyService.valid(apiKey)) StpUtil.checkLogin();
        return Result.success(gatewayService.complete(request));
    }
}
