package com.dam.platform.scheduler.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/scheduler")
public class SchedulerResourceGroupController {

    private final JdbcTemplate jdbc;

    public SchedulerResourceGroupController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/resource-groups")
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.schedule_resource_group ORDER BY id DESC"));
    }

    @PostMapping("/resource-groups")
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.schedule_resource_group(code,name,cpu_limit,memory_gb,max_concurrent_tasks,status,description) VALUES(?,?,?,?,?,?,?)",
                b.get("code"), b.get("name"), dec(b.get("cpuLimit")), dec(b.get("memoryGb")),
                b.getOrDefault("maxConcurrentTasks", 0), b.getOrDefault("status", "ACTIVE"), b.get("description"));
        return Result.success();
    }

    @PutMapping("/resource-groups/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dpm.schedule_resource_group SET name=?,cpu_limit=?,memory_gb=?,max_concurrent_tasks=?,status=?,description=? WHERE id=?",
                b.get("name"), dec(b.get("cpuLimit")), dec(b.get("memoryGb")),
                b.getOrDefault("maxConcurrentTasks", 0), b.getOrDefault("status", "ACTIVE"), b.get("description"), id);
        return Result.success();
    }

    @DeleteMapping("/resource-groups/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dpm.schedule_resource_group WHERE id=?", id);
        return Result.success();
    }

    private static BigDecimal dec(Object v) { return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v)); }
}
