package com.dam.asset.storage.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/storage/lakehouse")
public class LakehouseController {

    private final JdbcTemplate jdbc;

    public LakehouseController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/tables")
    public Result<List<Map<String, Object>>> tables() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_sto.sto_lakehouse_table ORDER BY id DESC"));
    }

    @PostMapping("/tables")
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_sto.sto_lakehouse_table(database_name,table_name,storage_format,location,partition_spec,data_layer,row_count,size_gb,status) VALUES(?,?,?,?,?,?,?,?,?)",
                b.getOrDefault("databaseName", "dam"), b.get("tableName"), b.getOrDefault("storageFormat", "PARQUET"), b.get("location"),
                b.get("partitionSpec"), b.getOrDefault("dataLayer", "ODS"), b.getOrDefault("rowCount", 0), b.getOrDefault("sizeGb", 0), b.getOrDefault("status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/tables/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_sto.sto_lakehouse_table SET database_name=?,table_name=?,storage_format=?,location=?,partition_spec=?,data_layer=?,row_count=?,size_gb=?,status=? WHERE id=?",
                b.getOrDefault("databaseName", "dam"), b.get("tableName"), b.getOrDefault("storageFormat", "PARQUET"), b.get("location"),
                b.get("partitionSpec"), b.getOrDefault("dataLayer", "ODS"), b.getOrDefault("rowCount", 0), b.getOrDefault("sizeGb", 0), b.getOrDefault("status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/tables/{id}")
    public Result<Void> delete(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_sto.sto_lakehouse_table WHERE id=?", id);
        return Result.success();
    }
}
