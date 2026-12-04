package com.dam.governance.lifecycle.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/lifecycle")
public class LifecycleCostController {
    private final JdbcTemplate jdbc;
    public LifecycleCostController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/costs")
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.lifecycle_cost ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/costs")
    public Result<Void> save(@RequestBody Map<String, Object> b) {
        BigDecimal storage = dec(b, "storageCost");
        BigDecimal compute = dec(b, "computeCost");
        jdbc.update("INSERT INTO dam_dgp.lifecycle_cost(asset_id,asset_name,storage_cost,compute_cost,total_cost,period) VALUES(?,?,?,?,?,?)",
                lng(b, "assetId"), b.get("assetName"), storage, compute, storage.add(compute), b.get("period"));
        return Result.success();
    }

    @GetMapping("/cost-summary")
    public Result<Map<String, Object>> summary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalCost", jdbc.queryForObject("SELECT COALESCE(SUM(total_cost),0) FROM dam_dgp.lifecycle_cost", BigDecimal.class));
        data.put("storageCost", jdbc.queryForObject("SELECT COALESCE(SUM(storage_cost),0) FROM dam_dgp.lifecycle_cost", BigDecimal.class));
        data.put("computeCost", jdbc.queryForObject("SELECT COALESCE(SUM(compute_cost),0) FROM dam_dgp.lifecycle_cost", BigDecimal.class));
        data.put("byPeriod", jdbc.queryForList("SELECT period,SUM(total_cost) AS total FROM dam_dgp.lifecycle_cost GROUP BY period ORDER BY period DESC LIMIT 24"));
        return Result.success(data);
    }

    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
    private static BigDecimal dec(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?BigDecimal.ZERO:new BigDecimal(String.valueOf(v)); }
}
