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

    @GetMapping("/assets/{id}/360")
    public Result<Map<String, Object>> asset360(@PathVariable long id) {
        List<Map<String, Object>> assets = jdbc.queryForList("SELECT * FROM dam_dam.asset_info WHERE id=? AND deleted_at IS NULL", id);
        if (assets.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "资产不存在");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("asset", assets.get(0));
        data.put("tags", jdbc.queryForList("""
                SELECT t.* FROM dam_dam.asset_tag t
                JOIN dam_dam.asset_tag_rel r ON r.tag_id=t.id
                WHERE r.asset_id=? AND r.deleted_at IS NULL
                """, id));
        data.put("rating", jdbc.queryForMap("SELECT COALESCE(AVG(rating_score),0) AS avgScore, COUNT(*) AS count FROM dam_dam.asset_rating WHERE asset_id=? AND deleted_at IS NULL", id));
        data.put("favoriteCount", jdbc.queryForObject("SELECT COUNT(*) FROM dam_dam.asset_favorite WHERE asset_id=? AND deleted_at IS NULL", Long.class, id));
        data.put("statistics", jdbc.queryForList("SELECT * FROM dam_dam.asset_statistics WHERE asset_id=? ORDER BY stat_date DESC LIMIT 30", id));
        return Result.success(data);
    }

    @GetMapping("/business-metadata/summary")
    public Result<Map<String, Object>> businessMetadataSummary() {
        long assets = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_dam.asset_info WHERE deleted_at IS NULL", Long.class)).orElse(0L);
        long described = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_dam.asset_info WHERE deleted_at IS NULL AND description IS NOT NULL AND description<>''", Long.class)).orElse(0L);
        long owned = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_dam.asset_info WHERE deleted_at IS NULL AND business_owner_id IS NOT NULL", Long.class)).orElse(0L);
        long fields = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_dam.metadata_column WHERE deleted_at IS NULL", Long.class)).orElse(0L);
        long commented = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_dam.metadata_column WHERE deleted_at IS NULL AND column_comment IS NOT NULL AND column_comment<>''", Long.class)).orElse(0L);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("assets", assets); result.put("describedAssets", described); result.put("ownedAssets", owned);
        result.put("fields", fields); result.put("commentedFields", commented);
        result.put("descriptionCoverage", assets == 0 ? 100.0 : Math.round(described * 10000.0 / assets) / 100.0);
        result.put("commentCoverage", fields == 0 ? 100.0 : Math.round(commented * 10000.0 / fields) / 100.0);
        return Result.success(result);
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
