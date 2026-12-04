package com.dam.governance.standard.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@RestController
@RequestMapping("/api/standard/naming-rules")
public class NamingRuleController {

    private final JdbcTemplate jdbc;

    public NamingRuleController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_dgp.standard_naming_rule ORDER BY id DESC"));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        String pattern = text(b, "pattern");
        try { if (pattern != null) Pattern.compile(pattern); } catch (PatternSyntaxException e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "命名正则不合法");
        }
        jdbc.update("INSERT INTO dam_dgp.standard_naming_rule(code,name,target_type,pattern,example,description,status) VALUES(?,?,?,?,?,?,?)",
                text(b, "code"), text(b, "name"), text(b, "targetType"), pattern, text(b, "example"), text(b, "description"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/validate")
    public Result<Map<String, Object>> validate(@RequestBody Map<String, Object> b) {
        Long id = lng(b, "ruleId");
        String value = text(b, "value");
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dgp.standard_naming_rule WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "命名规则不存在");
        String pattern = String.valueOf(rows.get(0).get("pattern"));
        boolean valid = value != null && Pattern.compile(pattern).matcher(value).matches();
        return Result.success(Map.of("valid", valid, "value", value == null ? "" : value, "pattern", pattern));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_dgp.standard_naming_rule WHERE id=?", id);
        return Result.success();
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
}
