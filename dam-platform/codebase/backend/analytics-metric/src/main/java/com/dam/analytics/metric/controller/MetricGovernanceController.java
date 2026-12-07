package com.dam.analytics.metric.controller;

import com.dam.platform.common.vo.Result;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/metrics")
public class MetricGovernanceController {

    private final JdbcTemplate jdbc;

    public MetricGovernanceController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/{id}/versions")
    public Result<List<Map<String, Object>>> versions(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.metric_version WHERE metric_id=? ORDER BY version DESC", id));
    }

    @PostMapping("/{id}/versions")
    public Result<Map<String, Object>> createVersion(@PathVariable long id, @RequestBody Map<String, Object> b) {
        Integer max = jdbc.queryForObject("SELECT COALESCE(MAX(version),0) FROM dam_dan.metric_version WHERE metric_id=?", Integer.class, id);
        int next = (max == null ? 1 : max + 1);
        Long vid = jdbc.queryForObject("INSERT INTO dam_dan.metric_version(metric_id,version,definition_json,status) VALUES(?,?,?,'DRAFT') RETURNING id",
                Long.class, id, next, text(b, "definitionJson"));
        jdbc.update("INSERT INTO dam_dan.metric_approval(metric_id,version_id,status,comment) VALUES(?,?,'PENDING',?)", id, vid, text(b, "comment"));
        return Result.success(Map.of("versionId", vid, "version", next, "status", "DRAFT"));
    }

    @GetMapping("/approvals/pending")
    public Result<List<Map<String, Object>>> pending() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.metric_approval WHERE status='PENDING' ORDER BY id DESC"));
    }

    @PostMapping("/versions/{versionId}/approve")
    public Result<Void> approve(@PathVariable long versionId, @RequestBody(required = false) Map<String, Object> b) {
        requireApprover();
        jdbc.update("UPDATE dam_dan.metric_version SET status='APPROVED',approved_at=CURRENT_TIMESTAMP WHERE id=?", versionId);
        jdbc.update("UPDATE dam_dan.metric_approval SET status='APPROVED',comment=?,decided_at=CURRENT_TIMESTAMP WHERE version_id=?", b == null ? null : text(b, "comment"), versionId);
        try {
            jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?, 'INFO', 'UNREAD')",
                    "指标版本审批通过", "指标版本 " + versionId + " 已通过审批");
        } catch (Exception ignored) { }
        return Result.success();
    }

    @PostMapping("/versions/{versionId}/reject")
    public Result<Void> reject(@PathVariable long versionId, @RequestBody(required = false) Map<String, Object> b) {
        requireApprover();
        jdbc.update("UPDATE dam_dan.metric_version SET status='REJECTED' WHERE id=?", versionId);
        jdbc.update("UPDATE dam_dan.metric_approval SET status='REJECTED',comment=?,decided_at=CURRENT_TIMESTAMP WHERE version_id=?", b == null ? null : text(b, "comment"), versionId);
        try {
            jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?, 'WARNING', 'UNREAD')",
                    "指标版本被驳回", "指标版本 " + versionId + " 被驳回");
        } catch (Exception ignored) { }
        return Result.success();
    }

    @PostMapping("/versions/{versionId}/publish")
    public Result<Void> publish(@PathVariable long versionId) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT status FROM dam_dan.metric_version WHERE id=?", versionId);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "指标版本不存在");
        if (!"APPROVED".equals(String.valueOf(rows.get(0).get("status")))) {
            throw new com.dam.platform.common.exception.BusinessException(400, "指标版本未审批通过，不能发布");
        }
        jdbc.update("UPDATE dam_dan.metric_version SET status='PUBLISHED',published_at=CURRENT_TIMESTAMP WHERE id=?", versionId);
        return Result.success();
    }

    private static void requireApprover() {
        try {
            StpUtil.checkLogin();
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(401, "未登录");
        }
        Object roles = StpUtil.getExtra("roles");
        String value = roles == null ? "" : String.valueOf(roles);
        if (!(value.contains("super_admin") || value.contains("admin") || value.contains("governor"))) {
            throw new com.dam.platform.common.exception.BusinessException(403, "仅管理员/治理角色可审批指标版本");
        }
    }

    @GetMapping("/{id}/lineage")
    public Result<List<Map<String, Object>>> lineage(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dan.metric_lineage WHERE metric_id=? ORDER BY id DESC", id));
    }

    @PostMapping("/{id}/lineage")
    public Result<Void> addLineage(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dan.metric_lineage(metric_id,source_type,source_id,source_name) VALUES(?,?,?,?)",
                id, text(b, "sourceType"), lng(b, "sourceId"), text(b, "sourceName"));
        return Result.success();
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
}
