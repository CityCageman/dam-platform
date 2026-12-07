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

    @org.springframework.beans.factory.annotation.Value("${dam.market.callback-secret:}")
    private String callbackSecret;

    @org.springframework.beans.factory.annotation.Value("${dam.market.payment-gateway-url:}")
    private String paymentGatewayUrl;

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

    @GetMapping("/invoices")
    public Result<List<Map<String, Object>>> invoices() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_invoice ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/bills/{id}/invoice")
    public Result<Map<String, Object>> invoice(@PathVariable long id) {
        List<Map<String, Object>> bills = jdbc.queryForList("SELECT * FROM dam_mkt.mkt_bill WHERE id=?", id);
        if (bills.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "账单不存在");
        String invoiceNo = "INV-" + id + "-" + System.currentTimeMillis();
        jdbc.update("""
                INSERT INTO dam_mkt.mkt_invoice(bill_id,invoice_no,amount,status)
                VALUES(?,?,?, 'ISSUED')
                ON CONFLICT (bill_id) DO NOTHING
                """, id, invoiceNo, bills.get(0).get("amount"));
        return Result.success(Map.of("billId", id, "invoiceNo", invoiceNo));
    }

    @PostMapping("/bills/{id}/refund")
    public Result<Void> refund(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        List<Map<String, Object>> bills = jdbc.queryForList("SELECT status FROM dam_mkt.mkt_bill WHERE id=?", id);
        if (bills.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "账单不存在");
        String current = String.valueOf(bills.get(0).get("status"));
        if (!"PAID".equals(current) && !"PARTIAL_REFUND".equals(current)) throw new com.dam.platform.common.exception.BusinessException(400, "仅已支付/部分退款账单可退款");
        java.math.BigDecimal amount = b != null && b.get("amount") instanceof Number n
                ? java.math.BigDecimal.valueOf(n.doubleValue())
                : jdbc.queryForObject("SELECT amount FROM dam_mkt.mkt_bill WHERE id=?", java.math.BigDecimal.class, id);
        String reason = b == null || b.get("reason") == null ? null : String.valueOf(b.get("reason"));
        java.math.BigDecimal total = jdbc.queryForObject("SELECT amount FROM dam_mkt.mkt_bill WHERE id=?", java.math.BigDecimal.class, id);
        java.math.BigDecimal previous = jdbc.queryForObject("SELECT COALESCE(refunded_total,0) FROM dam_mkt.mkt_bill WHERE id=?", java.math.BigDecimal.class, id);
        java.math.BigDecimal refunded = previous.add(amount);
        String status = refunded.compareTo(total) < 0 ? "PARTIAL_REFUND" : "REFUNDED";
        jdbc.update("UPDATE dam_mkt.mkt_bill SET status=?,refund_amount=?,refund_reason=?,refunded_total=?,refunded_at=CURRENT_TIMESTAMP WHERE id=?",
                status, amount, reason, refunded, id);
        jdbc.update("INSERT INTO dam_mkt.mkt_refund(bill_id,amount,reason,status) VALUES(?,?,?, 'SUCCESS')", id, amount, reason);
        return Result.success();
    }

    @PostMapping("/payments/callback")
    public Result<Map<String, Object>> paymentCallback(@RequestBody Map<String, Object> b,
                                                        @RequestHeader(value = "X-Signature", required = false) String signature) {
        Long billId = b.get("billId") instanceof Number n ? n.longValue() : null;
        String status = b.get("status") == null ? "SUCCESS" : String.valueOf(b.get("status"));
        if (billId == null) throw new com.dam.platform.common.exception.BusinessException(400, "billId 必填");
        String transactionNo = b.get("transactionNo") == null ? null : String.valueOf(b.get("transactionNo"));
        if (callbackSecret != null && !callbackSecret.isBlank()) {
            Object tsObj = b.get("timestamp");
            if (!(tsObj instanceof Number n) || Math.abs(System.currentTimeMillis() / 1000 - n.longValue()) > 300) {
                throw new com.dam.platform.common.exception.BusinessException(401, "支付回调时间戳无效");
            }
            String nonce = b.get("nonce") == null ? null : String.valueOf(b.get("nonce"));
            if (nonce == null || nonce.isBlank()) throw new com.dam.platform.common.exception.BusinessException(401, "支付回调 nonce 不能为空");
            String expected = hmac(billId + "|" + transactionNo + "|" + status + "|" + tsObj + "|" + nonce, callbackSecret);
            if (signature == null || !java.security.MessageDigest.isEqual(expected.getBytes(java.nio.charset.StandardCharsets.UTF_8), signature.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
                throw new com.dam.platform.common.exception.BusinessException(401, "支付回调签名无效");
            }
            try {
                jdbc.update("INSERT INTO dam_mkt.mkt_payment_nonce(nonce,bill_id) VALUES(?,?)", nonce, billId);
            } catch (Exception e) {
                return Result.success(Map.of("billId", billId, "status", status, "duplicated", true));
            }
        }
        if (transactionNo != null) {
            Long exists = jdbc.queryForObject("SELECT COUNT(*) FROM dam_mkt.mkt_payment_callback WHERE transaction_no=?", Long.class, transactionNo);
            if (exists != null && exists > 0) return Result.success(Map.of("billId", billId, "status", status, "duplicated", true));
        }
        jdbc.update("INSERT INTO dam_mkt.mkt_payment_callback(bill_id,transaction_no,status,payload) VALUES(?,?,?,?)",
                billId, transactionNo, status, String.valueOf(b));
        if ("SUCCESS".equals(status)) {
            jdbc.update("UPDATE dam_mkt.mkt_bill SET status='PAID',payment_method=?,transaction_no=?,paid_at=CURRENT_TIMESTAMP WHERE id=? AND status='PENDING'",
                    b.getOrDefault("paymentMethod", "CHANNEL"), transactionNo, billId);
        }
        return Result.success(Map.of("billId", billId, "status", status, "duplicated", false));
    }

    @GetMapping("/refunds")
    public Result<List<Map<String, Object>>> refunds(@RequestParam(required = false) Long billId) {
        if (billId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_refund ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mkt.mkt_refund WHERE bill_id=? ORDER BY id DESC", billId));
    }

    private static String hmac(String payload, String secret) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] bytes = mac.doFinal(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : bytes) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    @DeleteMapping("/payments/nonces")
    public Result<Map<String, Object>> cleanupNonces(@RequestParam(defaultValue = "1") int beforeDays) {
        int days = Math.max(1, Math.min(beforeDays, 30));
        int deleted = jdbc.update("DELETE FROM dam_mkt.mkt_payment_nonce WHERE created_at < CURRENT_TIMESTAMP - (? || ' days')::interval", days);
        return Result.success(Map.of("deleted", deleted, "beforeDays", days));
    }

    @GetMapping("/bills/reconciliation")
    public Result<Map<String, Object>> reconciliation(@RequestParam(required = false) String period) {
        String where = period == null || period.isBlank() ? "" : " WHERE period=?";
        Object[] args = period == null || period.isBlank() ? new Object[0] : new Object[]{period};
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("byStatus", jdbc.queryForList("SELECT status, COUNT(*) AS count, COALESCE(SUM(amount),0) AS amount FROM dam_mkt.mkt_bill" + where + " GROUP BY status", args));
        data.put("byPaymentMethod", jdbc.queryForList("SELECT COALESCE(payment_method,'UNPAID') AS method, COUNT(*) AS count, COALESCE(SUM(amount),0) AS amount FROM dam_mkt.mkt_bill" + where + " GROUP BY payment_method", args));
        data.put("total", jdbc.queryForObject("SELECT COALESCE(SUM(amount),0) FROM dam_mkt.mkt_bill" + where, java.math.BigDecimal.class, args));
        return Result.success(data);
    }

    @PostMapping("/bills/{id}/pay-intent")
    public Result<Map<String, Object>> payIntent(@PathVariable long id) {
        if (paymentGatewayUrl == null || paymentGatewayUrl.isBlank()) {
            throw new com.dam.platform.common.exception.BusinessException(400, "未配置支付渠道");
        }
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_mkt.mkt_bill WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "账单不存在");
        if (!"PENDING".equals(String.valueOf(rows.get(0).get("status")))) throw new com.dam.platform.common.exception.BusinessException(409, "账单不是待支付状态");
        try {
            Map<?, ?> response = org.springframework.web.client.RestClient.create(paymentGatewayUrl).post()
                    .body(Map.of("billId", id, "amount", rows.get(0).get("amount"), "subject", "DAM账单-" + id))
                    .retrieve().body(Map.class);
            return Result.success(response == null ? Map.of() : (Map<String, Object>) response);
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "支付渠道调用失败: " + e.getMessage());
        }
    }

    @PostMapping("/bills/{id}/pay")
    public Result<Void> pay(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        String method = b == null || b.get("paymentMethod") == null ? "MANUAL" : String.valueOf(b.get("paymentMethod"));
        String transactionNo = b == null || b.get("transactionNo") == null ? "MANUAL-" + System.currentTimeMillis() : String.valueOf(b.get("transactionNo"));
        jdbc.update("UPDATE dam_mkt.mkt_bill SET status='PAID',payment_method=?,transaction_no=?,paid_at=CURRENT_TIMESTAMP WHERE id=?",
                method, transactionNo, id);
        return Result.success();
    }
}
