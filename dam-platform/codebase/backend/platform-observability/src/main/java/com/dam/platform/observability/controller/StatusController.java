package com.dam.platform.observability.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/observability")
public class StatusController {
    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(Map.of("service", "platform-observability", "status", "UP", "domain", "DPM/OBS"));
    }
}
