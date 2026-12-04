package com.dam.access.integration.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/integration")
public class IntegrationStreamController {

    private final JdbcTemplate jdbc;

    public IntegrationStreamController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/cdc/subscriptions")
    public Result<List<Map<String, Object>>> subscriptions() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dap.integration_cdc_subscription ORDER BY id DESC"));
    }

    @PostMapping("/cdc/subscriptions")
    public Result<Void> createSubscription(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dap.integration_cdc_subscription(name,source_system,source_table,slot_name,status) VALUES(?,?,?,?,?)",
                b.get("name"), b.get("sourceSystem"), b.get("sourceTable"), b.get("slotName"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/cdc/subscriptions/{id}/status")
    public Result<Void> updateSubscription(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dap.integration_cdc_subscription SET status=? WHERE id=?", b.getOrDefault("status", "ACTIVE"), id);
        return Result.success();
    }

    @GetMapping("/messages")
    public Result<List<Map<String, Object>>> messages(@RequestParam(required = false) String status) {
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dap.integration_message ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dap.integration_message WHERE status=? ORDER BY id DESC LIMIT 500", status));
    }

    @PostMapping("/messages")
    public Result<Void> ingest(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dap.integration_message(topic,message_key,payload,status) VALUES(?,?,?,?)",
                b.get("topic"), b.get("messageKey"), b.get("payload"), b.getOrDefault("status", "RECEIVED"));
        return Result.success();
    }

    @PostMapping("/messages/{id}/status")
    public Result<Void> updateMessage(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dap.integration_message SET status=?,processed_at=CASE WHEN ?='PROCESSED' THEN CURRENT_TIMESTAMP ELSE processed_at END WHERE id=?",
                b.getOrDefault("status", "RECEIVED"), b.getOrDefault("status", "RECEIVED"), id);
        return Result.success();
    }
}
