package com.dam.platform.system.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/system")
public class SystemGovernanceController {

    private final JdbcTemplate jdbc;

    @org.springframework.beans.factory.annotation.Value("${dam.system.notification-webhook:}")
    private String notificationWebhook;

    public SystemGovernanceController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/tenants")
    public Result<List<Map<String, Object>>> tenants() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_tenant ORDER BY id DESC"));
    }

    @PostMapping("/tenants")
    public Result<Void> createTenant(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.sys_tenant(code,name,contact_name,contact_phone,status) VALUES(?,?,?,?,?)",
                b.get("code"), b.get("name"), b.get("contactName"), b.get("contactPhone"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @GetMapping("/tenants/{id}/users")
    public Result<List<Map<String, Object>>> tenantUsers(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT id,username,real_name,email,status,tenant_id FROM dam_dpm.sys_user WHERE tenant_id=? ORDER BY id", id));
    }

    @PostMapping("/tenants/{id}/users/{userId}")
    public Result<Void> bindUser(@PathVariable long id, @PathVariable long userId) {
        jdbc.update("UPDATE dam_dpm.sys_user SET tenant_id=? WHERE id=?", id, userId);
        return Result.success();
    }

    @DeleteMapping("/tenants/{id}/users/{userId}")
    public Result<Void> unbindUser(@PathVariable long id, @PathVariable long userId) {
        jdbc.update("UPDATE dam_dpm.sys_user SET tenant_id=NULL WHERE id=? AND tenant_id=?", userId, id);
        return Result.success();
    }

    @GetMapping("/orgs")
    public Result<List<Map<String, Object>>> orgs() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_org WHERE status=1 ORDER BY sort_order,id"));
    }

    @PostMapping("/orgs")
    public Result<Void> saveOrg(@RequestBody Map<String, Object> b) {
        int updated = jdbc.update("UPDATE dam_dpm.sys_org SET parent_id=?,org_name=?,org_type=?,sort_order=?,updated_at=CURRENT_TIMESTAMP WHERE org_code=?",
                b.get("parentId"), b.get("orgName"), b.get("orgType"), b.getOrDefault("sortOrder", 0), b.get("orgCode"));
        if (updated == 0) {
            jdbc.update("INSERT INTO dam_dpm.sys_org(parent_id,org_code,org_name,org_type,sort_order,status) VALUES(?,?,?,?,?,1)",
                    b.get("parentId"), b.get("orgCode"), b.get("orgName"), b.get("orgType"), b.getOrDefault("sortOrder", 0));
        }
        audit("SAVE_ORG", String.valueOf(b.get("orgCode")), String.valueOf(b.get("orgName")));
        return Result.success();
    }

    @DeleteMapping("/orgs/{code}")
    public Result<Void> deleteOrg(@PathVariable String code) {
        jdbc.update("UPDATE dam_dpm.sys_org SET status=0 WHERE org_code=?", code);
        return Result.success();
    }

    @GetMapping("/audit-logs")
    public Result<List<Map<String, Object>>> auditLogs(@RequestParam(defaultValue = "200") int limit) {
        int n = Math.max(1, Math.min(limit, 1000));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_audit_log ORDER BY id DESC LIMIT ?", n));
    }

    private void audit(String action, String target, String detail) {
        try {
            jdbc.update("""
                    INSERT INTO dam_dpm.sys_audit_log(trace_id,session_id,operator_id,operator_ip,module,operation,operation_type,target_type,target_name,request_params,is_success,operation_time,status,created_by,created_at,updated_at,updated_by)
                    VALUES(md5(random()::text),'','system','127.0.0.1','SYSTEM',?,?,'CONFIG',?,to_jsonb(?::text),true,CURRENT_TIMESTAMP,1,'system',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'system')
                    """, action, action, target, detail);
        } catch (Exception ignored) { }
    }

    @GetMapping("/configs")
    public Result<List<Map<String, Object>>> configs() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_config WHERE status=1 ORDER BY config_code"));
    }

    @PostMapping("/configs")
    public Result<Void> saveConfig(@RequestBody Map<String, Object> b) {
        int updated = jdbc.update("UPDATE dam_dpm.sys_config SET config_name=?,config_value=?,description=?,updated_at=CURRENT_TIMESTAMP WHERE config_code=?",
                b.getOrDefault("configName", b.get("configKey")), b.get("configValue"), b.get("description"), b.get("configKey"));
        if (updated == 0) {
            jdbc.update("INSERT INTO dam_dpm.sys_config(config_type,config_code,config_name,config_value,description,status) VALUES('SYSTEM',?,?,?,?,1)",
                    b.get("configKey"), b.getOrDefault("configName", b.get("configKey")), b.get("configValue"), b.get("description"));
        }
        audit("SAVE_CONFIG", String.valueOf(b.get("configKey")), String.valueOf(b.get("configValue")));
        return Result.success();
    }

    @DeleteMapping("/configs/{key}")
    public Result<Void> deleteConfig(@PathVariable String key) {
        jdbc.update("UPDATE dam_dpm.sys_config SET status=0 WHERE config_code=?", key);
        return Result.success();
    }

    @GetMapping("/notifications")
    public Result<List<Map<String, Object>>> notifications(@RequestParam(required = false) String status) {
        Long tenantId = com.dam.platform.system.tenant.TenantContext.get();
        if (tenantId != null) {
            if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_notification WHERE tenant_id=? ORDER BY id DESC LIMIT 500", tenantId));
            return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_notification WHERE tenant_id=? AND status=? ORDER BY id DESC LIMIT 500", tenantId, status));
        }
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_notification ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dpm.sys_notification WHERE status=? ORDER BY id DESC LIMIT 500", status));
    }

    @PostMapping("/notifications")
    public Result<Void> createNotification(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status,target_user,tenant_id) VALUES(?,?,?,?,?,?)",
                b.get("title"), b.get("content"), b.getOrDefault("level", "INFO"), b.getOrDefault("status", "UNREAD"), b.get("targetUser"),
                com.dam.platform.system.tenant.TenantContext.get());
        return Result.success();
    }

    @PostMapping("/notifications/{id}/push")
    public Result<Map<String, Object>> pushNotification(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dpm.sys_notification WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "通知不存在");
        if (notificationWebhook == null || notificationWebhook.isBlank()) {
            return Result.success(Map.of("status", "SKIPPED", "reason", "未配置 webhook"));
        }
        try {
            org.springframework.web.client.RestClient.create(notificationWebhook).post()
                    .body(rows.get(0)).retrieve().toBodilessEntity();
            return Result.success(Map.of("status", "SENT"));
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "通知推送失败: " + e.getMessage());
        }
    }

    @PostMapping("/notifications/{id}/read")
    public Result<Void> read(@PathVariable long id) {
        jdbc.update("UPDATE dam_dpm.sys_notification SET status='READ',read_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }
}
