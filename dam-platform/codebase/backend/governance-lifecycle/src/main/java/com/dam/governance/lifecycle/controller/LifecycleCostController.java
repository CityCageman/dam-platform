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

    @GetMapping("/cost-forecast")
    public Result<java.util.Map<String, Object>> forecast(@RequestParam(defaultValue = "3") int months) {
        int n = Math.max(1, Math.min(months, 12));
        List<java.util.Map<String, Object>> periods = jdbc.queryForList(
                "SELECT period,SUM(total_cost) AS total FROM dam_dgp.lifecycle_cost GROUP BY period ORDER BY period DESC LIMIT 6");
        java.math.BigDecimal avg = java.math.BigDecimal.ZERO;
        if (!periods.isEmpty()) {
            java.math.BigDecimal sum = java.math.BigDecimal.ZERO;
            for (java.util.Map<String, Object> row : periods) sum = sum.add((java.math.BigDecimal) row.get("total"));
            avg = sum.divide(java.math.BigDecimal.valueOf(periods.size()), 2, java.math.RoundingMode.HALF_UP);
        }
        java.util.List<java.util.Map<String, Object>> forecast = new java.util.ArrayList<>();
        java.time.YearMonth cursor = java.time.YearMonth.now();
        for (int i = 1; i <= n; i++) {
            cursor = cursor.plusMonths(1);
            forecast.add(java.util.Map.of("period", cursor.toString(), "forecastCost", avg));
        }
        return Result.success(java.util.Map.of("averagePeriodCost", avg, "forecast", forecast));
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
