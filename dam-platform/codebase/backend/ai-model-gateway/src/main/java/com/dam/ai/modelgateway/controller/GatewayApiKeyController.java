package com.dam.ai.modelgateway.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.dam.ai.modelgateway.service.GatewayApiKeyService;
import com.dam.platform.common.vo.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/model-gateway/keys")
public class GatewayApiKeyController {

    private final GatewayApiKeyService service;

    public GatewayApiKeyController(GatewayApiKeyService service) {
        this.service = service;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        StpUtil.checkLogin();
        return Result.success(service.list());
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> b) {
        StpUtil.checkLogin();
        return Result.success(service.create(String.valueOf(b.getOrDefault("name", "key"))));
    }

    @DeleteMapping("/{id}")
    public Result<Void> revoke(@PathVariable long id) {
        StpUtil.checkLogin();
        service.revoke(id);
        return Result.success();
    }
}
