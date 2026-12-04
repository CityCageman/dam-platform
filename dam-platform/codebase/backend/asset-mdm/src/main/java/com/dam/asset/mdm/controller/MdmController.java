package com.dam.asset.mdm.controller;

import com.dam.platform.common.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/mdm")
public class MdmController {

    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MdmController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(Map.of("service", "asset-mdm", "status", "UP", "role", "master data"));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("domains", count("dam_mdm.mdm_domain"));
        data.put("entities", count("dam_mdm.mdm_entity"));
        data.put("sources", count("dam_mdm.mdm_source"));
        data.put("matchRules", count("dam_mdm.mdm_match_rule"));
        data.put("goldenRecords", count("dam_mdm.mdm_golden_record"));
        data.put("distributions", count("dam_mdm.mdm_distribution"));
        return Result.success(data);
    }

    @GetMapping("/domains")
    public Result<List<Map<String, Object>>> domains() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_domain ORDER BY id DESC"));
    }

    @PostMapping("/domains")
    public Result<Void> createDomain(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mdm.mdm_domain(code,name,description,status) VALUES(?,?,?,?)",
                text(b, "code"), text(b, "name"), text(b, "description"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/domains/{id}")
    public Result<Void> updateDomain(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_mdm.mdm_domain SET code=?,name=?,description=?,status=? WHERE id=?",
                text(b, "code"), text(b, "name"), text(b, "description"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/domains/{id}")
    public Result<Void> deleteDomain(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_mdm.mdm_domain WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/entities")
    public Result<List<Map<String, Object>>> entities(@RequestParam(required = false) Long domainId) {
        if (domainId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_entity ORDER BY id DESC"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_entity WHERE domain_id=? ORDER BY id DESC", domainId));
    }

    @PostMapping("/entities")
    public Result<Void> createEntity(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mdm.mdm_entity(domain_id,code,name,table_name,description,status) VALUES(?,?,?,?,?,?)",
                lng(b, "domainId"), text(b, "code"), text(b, "name"), text(b, "tableName"), text(b, "description"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/entities/{id}")
    public Result<Void> updateEntity(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_mdm.mdm_entity SET domain_id=?,code=?,name=?,table_name=?,description=?,status=? WHERE id=?",
                lng(b, "domainId"), text(b, "code"), text(b, "name"), text(b, "tableName"), text(b, "description"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/entities/{id}")
    public Result<Void> deleteEntity(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_mdm.mdm_entity WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/sources")
    public Result<List<Map<String, Object>>> sources(@RequestParam(required = false) Long entityId) {
        if (entityId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_source ORDER BY id DESC"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_source WHERE entity_id=? ORDER BY id DESC", entityId));
    }

    @PostMapping("/sources")
    public Result<Void> createSource(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mdm.mdm_source(entity_id,source_system,source_table,match_keys,status) VALUES(?,?,?,?,?)",
                lng(b, "entityId"), text(b, "sourceSystem"), text(b, "sourceTable"), text(b, "matchKeys"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/sources/{id}")
    public Result<Void> updateSource(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_mdm.mdm_source SET entity_id=?,source_system=?,source_table=?,match_keys=?,status=? WHERE id=?",
                lng(b, "entityId"), text(b, "sourceSystem"), text(b, "sourceTable"), text(b, "matchKeys"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @DeleteMapping("/sources/{id}")
    public Result<Void> deleteSource(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_mdm.mdm_source WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/match-rules")
    public Result<List<Map<String, Object>>> matchRules(@RequestParam(required = false) Long entityId) {
        if (entityId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_match_rule ORDER BY id DESC"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_match_rule WHERE entity_id=? ORDER BY id DESC", entityId));
    }

    @PostMapping("/match-rules")
    public Result<Void> createMatchRule(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mdm.mdm_match_rule(entity_id,name,rule_json,status) VALUES(?,?,?,?)",
                lng(b, "entityId"), text(b, "name"), text(b, "ruleJson"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @DeleteMapping("/match-rules/{id}")
    public Result<Void> deleteMatchRule(@PathVariable long id) {
        jdbc.update("DELETE FROM dam_mdm.mdm_match_rule WHERE id=?", id);
        return Result.success();
    }

    @GetMapping("/golden-records")
    public Result<List<Map<String, Object>>> goldenRecords(@RequestParam(required = false) Long entityId) {
        if (entityId == null) return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_golden_record ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_golden_record WHERE entity_id=? ORDER BY id DESC LIMIT 500", entityId));
    }

    @PostMapping("/golden-records")
    public Result<Void> createGoldenRecord(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mdm.mdm_golden_record(entity_id,business_key,data_json,version,status) VALUES(?,?,?,?,?)",
                lng(b, "entityId"), text(b, "businessKey"), text(b, "dataJson"), integer(b, "version"), textOr(b, "status", "ACTIVE"));
        return Result.success();
    }

    @PutMapping("/golden-records/{id}")
    public Result<Void> updateGoldenRecord(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_mdm.mdm_golden_record SET data_json=?,version=version+1,status=?,updated_at=CURRENT_TIMESTAMP WHERE id=?",
                text(b, "dataJson"), textOr(b, "status", "ACTIVE"), id);
        return Result.success();
    }

    @Transactional
    @PostMapping("/golden-records/merge")
    public Result<Map<String, Object>> merge(@RequestBody Map<String, Object> b) {
        Long entityId = lng(b, "entityId");
        String businessKey = text(b, "businessKey");
        if (entityId == null || businessKey == null || businessKey.isBlank()) {
            throw new com.dam.platform.common.exception.BusinessException(400, "entityId 和 businessKey 必填");
        }
        String dataJson;
        try {
            dataJson = objectMapper.writeValueAsString(b.getOrDefault("records", b.get("data")));
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "records 不是合法 JSON");
        }
        Long id = jdbc.queryForObject("""
                INSERT INTO dam_mdm.mdm_golden_record(entity_id,business_key,data_json,version,status)
                VALUES(?,?,?,1,'ACTIVE')
                ON CONFLICT (entity_id,business_key) DO UPDATE
                SET data_json=EXCLUDED.data_json, version=dam_mdm.mdm_golden_record.version+1,
                    status='ACTIVE', updated_at=CURRENT_TIMESTAMP
                RETURNING id
                """, Long.class, entityId, businessKey, dataJson);
        jdbc.update("INSERT INTO dam_mdm.mdm_version(entity_id,golden_record_id,version,snapshot_json) VALUES(?,?,1,?)", entityId, id, dataJson);
        List<String> targets = new ArrayList<>();
        Object raw = b.get("targetSystems");
        if (raw instanceof List<?> list) for (Object o : list) if (o != null) targets.add(String.valueOf(o));
        for (String target : targets) {
            jdbc.update("INSERT INTO dam_mdm.mdm_distribution(golden_record_id,target_system,status) VALUES(?,?,'PENDING')", id, target);
        }
        return Result.success(Map.of("goldenRecordId", id, "businessKey", businessKey, "distributions", targets.size()));
    }

    @GetMapping("/golden-records/{id}/versions")
    public Result<List<Map<String, Object>>> versions(@PathVariable long id) {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_version WHERE golden_record_id=? ORDER BY id DESC", id));
    }

    @GetMapping("/distributions")
    public Result<List<Map<String, Object>>> distributions() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_distribution ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/distributions")
    public Result<Void> distribute(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_mdm.mdm_distribution(golden_record_id,target_system,status) VALUES(?,?,?)",
                lng(b, "goldenRecordId"), text(b, "targetSystem"), textOr(b, "status", "PENDING"));
        return Result.success();
    }

    private long count(String table) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }
    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
    private static Integer integer(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?1:((Number)v).intValue(); }
}
