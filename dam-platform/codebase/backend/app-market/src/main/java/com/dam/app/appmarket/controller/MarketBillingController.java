package com.dam.app.appmarket.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/app-market")
public class MarketBillingController {

    private final JdbcTemplate jdbc;

    public MarketBillingController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/bills")
    public Result<List<Map<String, Object>>> bills(@RequestParam(required = false) String period) {
        if (period == null || period.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_bill ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_bill WHERE period=? ORDER BY id DESC", period));
    }

    @PostMapping("/bills/generate")
    public Result<Map<String, Object>> generate(@RequestBody Map<String, Object> b) {
        String period = b.get("period") == null ? null : String.valueOf(b.get("period"));
        if (period == null || period.isBlank()) throw new com.dam.platform.common.exception.BusinessException(400, "period 必填");
        jdbc.update("DELETE FROM dam_mkt.mkt_bill WHERE period=? AND status='PENDING'", period);
        int inserted = jdbc.update("""
                INSERT INTO dam_mkt.mkt_bill(product_id,subscription_id,period,usage_count,amount,status)
                SELECT product_id, subscription_id, period, SUM(usage_count), SUM(amount), 'PENDING'
                FROM dam_mkt.mkt_metering WHERE period=?
                GROUP BY product_id, subscription_id, period
                """, period);
        BigDecimal total = jdbc.queryForObject("SELECT COALESCE(SUM(amount),0) FROM dam_mkt.mkt_bill WHERE period=?", BigDecimal.class, period);
        return Result.success(Map.of("period", period, "bills", inserted, "totalAmount", total));
    }

    @PostMapping("/bills/{id}/pay")
    public Result<Void> pay(@PathVariable long id) {
        jdbc.update("UPDATE dam_mkt.mkt_bill SET status='PAID' WHERE id=?", id);
        return Result.success();
    }
}
