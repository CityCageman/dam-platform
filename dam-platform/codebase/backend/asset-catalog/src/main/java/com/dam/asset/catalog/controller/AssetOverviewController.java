package com.dam.asset.catalog.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/catalog")
public class AssetOverviewController {

    private final JdbcTemplate jdbc;

    public AssetOverviewController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dam.asset_info WHERE deleted_at IS NULL", Long.class));
        data.put("byType", jdbc.queryForList("""
                SELECT COALESCE(CAST(asset_type_id AS text), '未分类') AS name, COUNT(*) AS value
                FROM dam_dam.asset_info WHERE deleted_at IS NULL GROUP BY asset_type_id ORDER BY value DESC
                """));
        data.put("byStatus", jdbc.queryForList("""
                SELECT COALESCE(CAST(status AS text), 'UNKNOWN') AS name, COUNT(*) AS value
                FROM dam_dam.asset_info WHERE deleted_at IS NULL GROUP BY status ORDER BY value DESC
                """));
        data.put("byCategory", jdbc.queryForList("""
                SELECT COALESCE(c.category_name, '未分类') AS name, COUNT(*) AS value
                FROM dam_dam.asset_info a LEFT JOIN dam_dam.asset_category c ON c.id=a.category_id
                WHERE a.deleted_at IS NULL GROUP BY c.category_name ORDER BY value DESC
                """));
        return Result.success(data);
    }
}
