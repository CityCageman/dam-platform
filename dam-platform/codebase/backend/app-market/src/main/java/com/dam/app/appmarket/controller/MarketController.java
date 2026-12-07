package com.dam.app.appmarket.controller;

import com.dam.platform.common.vo.Result;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/app-market")
public class MarketController {

    private final JdbcTemplate jdbc;

    public MarketController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(Map.of("service", "app-market", "status", "UP", "domain", "DAPP/MKT"));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("products", count("dam_mkt.mkt_product"));
        data.put("published", jdbc.queryForObject("SELECT COUNT(*) FROM dam_mkt.mkt_product WHERE status='PUBLISHED'", Long.class));
        data.put("subscriptions", count("dam_mkt.mkt_subscription"));
        data.put("pendingApprovals", jdbc.queryForObject("SELECT COUNT(*) FROM dam_mkt.mkt_subscription WHERE status='PENDING'", Long.class));
        data.put("meteringRecords", count("dam_mkt.mkt_metering"));
        data.put("ratings", count("dam_mkt.mkt_rating"));
        return Result.success(data);
    }

    @GetMapping("/products")
    public Result<List<Map<String, Object>>> products(@RequestParam(required = false) String status,
                                                       @RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String category) {
        StringBuilder sql = new StringBuilder("SELECT * FROM dam_mkt.mkt_product WHERE 1=1");
        List<Object> args = new java.util.ArrayList<>();
        if (status != null && !status.isBlank()) { sql.append(" AND status=?"); args.add(status); }
        if (category != null && !category.isBlank()) { sql.append(" AND category=?"); args.add(category); }
        if (keyword != null && !keyword.isBlank()) { sql.append(" AND (name ILIKE ? OR code ILIKE ?)"); args.add("%" + keyword + "%"); args.add("%" + keyword + "%"); }
        sql.append(" ORDER BY id DESC");
        return Result.success(jdbc.queryForList(sql.toString(), args.toArray()));
    }

    @PostMapping("/products")
    public Result<Void> createProduct(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mkt.mkt_product(code,name,description,category,owner_name,status,price,billing_unit) VALUES(?,?,?,?,?,?,?,?)",
                text(b, "code"), text(b, "name"), text(b, "description"), text(b, "category"),
                text(b, "ownerName"), textOr(b, "status", "DRAFT"), dec(b, "price"), text(b, "billingUnit"));
        return Result.success();
    }

    @PutMapping("/products/{id}")
    public Result<Void> updateProduct(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_mkt.mkt_product SET code=?,name=?,description=?,category=?,owner_name=?,price=?,billing_unit=? WHERE id=?",
                text(b, "code"), text(b, "name"), text(b, "description"), text(b, "category"),
                text(b, "ownerName"), dec(b, "price"), text(b, "billingUnit"), id);
        return Result.success();
    }

    @PostMapping("/products/{id}/publish")
    public Result<Void> publish(@PathVariable long id) {
        jdbc.update("UPDATE dam_mkt.mkt_product SET status='PUBLISHED',published_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }

    @PostMapping("/products/{id}/offline")
    public Result<Void> offline(@PathVariable long id) {
        jdbc.update("UPDATE dam_mkt.mkt_product SET status='OFFLINE' WHERE id=?", id);
        return Result.success();
    }

    @DeleteMapping("/products/{id}")
    public Result<Void> deleteProduct(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_mkt.mkt_product WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/subscriptions")
    public Result<List<Map<String, Object>>> subscriptions(@RequestParam(required = false) Long productId) {
        if (productId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_subscription ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_subscription WHERE product_id=? ORDER BY id DESC", productId));
    }

    @PostMapping("/subscriptions")
    public Result<Void> createSubscription(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mkt.mkt_subscription(product_id,subscriber,status,remark) VALUES(?,?,?,?)",
                lng(b, "productId"), text(b, "subscriber"), textOr(b, "status", "PENDING"), text(b, "remark"));
        return Result.success();
    }

    @PostMapping("/subscriptions/{id}/approve")
    public Result<Void> approve(@PathVariable long id) {
        requireApprover();
        jdbc.update("UPDATE dam_mkt.mkt_subscription SET status='APPROVED',approved_at=CURRENT_TIMESTAMP WHERE id=?", id);
        try {
            jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?, 'INFO', 'UNREAD')",
                    "数据产品订阅通过", "订阅 " + id + " 已通过审批");
        } catch (Exception ignored) { }
        return Result.success();
    }

    @PostMapping("/subscriptions/{id}/reject")
    public Result<Void> reject(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        requireApprover();
        jdbc.update("UPDATE dam_mkt.mkt_subscription SET status='REJECTED',remark=? WHERE id=?",
                b == null ? null : text(b, "remark"), id);
        try {
            jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?, 'WARNING', 'UNREAD')",
                    "数据产品订阅被驳回", "订阅 " + id + " 被驳回");
        } catch (Exception ignored) { }
        return Result.success();
    }

    private static void requireApprover() {
        try { StpUtil.checkLogin(); } catch (Exception e) { throw new com.dam.platform.common.exception.BusinessException(401, "未登录"); }
        Object roles = StpUtil.getExtra("roles");
        String value = roles == null ? "" : String.valueOf(roles);
        if (!(value.contains("super_admin") || value.contains("admin") || value.contains("market_admin"))) {
            throw new com.dam.platform.common.exception.BusinessException(403, "仅管理员/市场管理员可审批订阅");
        }
    }

    @GetMapping("/metering")
    public Result<List<Map<String, Object>>> metering() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_metering ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/metering")
    public Result<Void> createMetering(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mkt.mkt_metering(product_id,subscription_id,usage_count,amount,period) VALUES(?,?,?,?,?)",
                lng(b, "productId"), lng(b, "subscriptionId"), integer(b, "usageCount"), dec(b, "amount"), text(b, "period"));
        return Result.success();
    }

    @GetMapping("/ratings")
    public Result<List<Map<String, Object>>> ratings(@RequestParam(required = false) Long productId) {
        if (productId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_rating ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_rating WHERE product_id=? ORDER BY id DESC", productId));
    }

    @PostMapping("/ratings")
    public Result<Void> createRating(@RequestBody Map<String, Object> b) {
        int score = integer(b, "score");
        if (score < 1 || score > 5) throw new com.dam.platform.common.exception.BusinessException(400, "评分必须在 1-5 之间");
        jdbc.update("INSERT INTO dam_mkt.mkt_rating(product_id,user_name,score,comment) VALUES(?,?,?,?)",
                lng(b, "productId"), text(b, "userName"), score, text(b, "comment"));
        return Result.success();
    }

    private long count(String table) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }
    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
    private static Integer integer(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?0:((Number)v).intValue(); }
    private static BigDecimal dec(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?BigDecimal.ZERO:new BigDecimal(String.valueOf(v)); }
}
