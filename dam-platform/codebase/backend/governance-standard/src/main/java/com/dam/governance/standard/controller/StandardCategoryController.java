package com.dam.governance.standard.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/standard/categories")
public class StandardCategoryController {

    private final JdbcTemplate jdbc;

    public StandardCategoryController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM dam_dgp.standard_category WHERE deleted_at IS NULL ORDER BY parent_id NULLS FIRST,id");
        Map<Long, Map<String, Object>> index = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            row.put("children", new ArrayList<Map<String, Object>>());
            index.put(((Number) row.get("id")).longValue(), row);
        }
        List<Map<String, Object>> roots = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Long parent = row.get("parent_id") == null ? null : ((Number) row.get("parent_id")).longValue();
            if (parent != null && index.containsKey(parent)) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) index.get(parent).get("children");
                children.add(row);
            } else roots.add(row);
        }
        return Result.success(roots);
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dgp.standard_category(parent_id,code,name,description,status,created_at,created_by,updated_at,updated_by) VALUES(?,?,?,?,1,CURRENT_TIMESTAMP,'system',CURRENT_TIMESTAMP,'system')",
                b.get("parentId"), b.get("code"), b.get("name"), b.get("description"));
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_dgp.standard_category SET parent_id=?,code=?,name=?,description=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
                b.get("parentId"), b.get("code"), b.get("name"), b.get("description"), id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("UPDATE dam_dgp.standard_category SET deleted_at=CURRENT_TIMESTAMP WHERE id=?", id);
        return Result.success();
    }
}
