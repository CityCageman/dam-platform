package com.dam.asset.catalog.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/catalog/data-map")
public class DataMapController {

    private final JdbcTemplate jdbc;

    public DataMapController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public Result<Map<String, Object>> map() {
        List<Map<String, Object>> nodes = jdbc.queryForList("""
                SELECT a.id, a.asset_code, a.asset_name, COALESCE(l.x,0) AS x, COALESCE(l.y,0) AS y
                FROM dam_dam.asset_info a LEFT JOIN dam_dam.data_map_layout l ON l.asset_id=a.id
                ORDER BY a.id LIMIT 1000
                """);
        List<Map<String, Object>> edges = jdbc.queryForList("SELECT * FROM dam_dam.data_map_edge ORDER BY id DESC LIMIT 2000");
        return Result.success(Map.of("nodes", nodes, "edges", edges));
    }

    @PostMapping("/edges")
    public Result<Void> createEdge(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_dam.data_map_edge(source_asset_id,target_asset_id,relation_type) VALUES(?,?,?)",
                b.get("sourceAssetId"), b.get("targetAssetId"), b.getOrDefault("relationType", "LINEAGE"));
        return Result.success();
    }

    @PutMapping("/layout/{assetId}")
    public Result<Void> saveLayout(@PathVariable long assetId, @RequestBody Map<String, Object> b) {
        jdbc.update("""
                INSERT INTO dam_dam.data_map_layout(asset_id,x,y) VALUES(?,?,?)
                ON CONFLICT (asset_id) DO UPDATE SET x=EXCLUDED.x,y=EXCLUDED.y,updated_at=CURRENT_TIMESTAMP
                """, assetId, dec(b.get("x")), dec(b.get("y")));
        return Result.success();
    }

    private static BigDecimal dec(Object v) { return v == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(v)); }
}
