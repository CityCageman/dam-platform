package com.dam.ai.workbench.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/ai-workbench/prompts")
public class PromptTemplateController {

    private final JdbcTemplate jdbc;

    public PromptTemplateController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_ai.prompt_template ORDER BY id DESC"));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_ai.prompt_template(name,description,template,model_code,status) VALUES(?,?,?,?,?)",
                b.get("name"), b.get("description"), b.get("template"), b.get("modelCode"), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PostMapping("/{id}/render")
    public Result<Map<String, Object>> render(@PathVariable long id, @RequestBody(required = false) Map<String, Object> b) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_ai.prompt_template WHERE id=?", id);
        if (rows.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "模板不存在");
        String template = String.valueOf(rows.get(0).get("template"));
        Map<String, Object> vars = b == null || b.get("variables") == null ? Map.of() : (Map<String, Object>) b.get("variables");
        for (Map.Entry<String, Object> e : vars.entrySet()) {
            template = template.replace("{{" + e.getKey() + "}}", String.valueOf(e.getValue()));
        }
        return Result.success(Map.of("id", id, "rendered", template));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_ai.prompt_template SET name=?,description=?,template=?,model_code=?,status=? WHERE id=?",
                b.get("name"), b.get("description"), b.get("template"), b.get("modelCode"), b.getOrDefault("status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_ai.prompt_template WHERE id=?", id);
        return Result.success();
    }
}
