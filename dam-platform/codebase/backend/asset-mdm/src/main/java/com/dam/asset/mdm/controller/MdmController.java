package com.dam.asset.mdm.controller;

import com.dam.platform.common.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;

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

    @PostMapping("/match")
    public Result<List<Map<String, Object>>> match(@RequestBody Map<String, Object> b) {
        Long entityId = lng(b, "entityId");
        @SuppressWarnings("unchecked")
        Map<String, Object> input = b.get("fields") instanceof Map ? (Map<String, Object>) b.get("fields") : Map.of();
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("name", 0.6); weights.put("phone", 0.3); weights.put("idCard", 0.1);
        List<Map<String, Object>> rules = jdbc.queryForList("SELECT * FROM dam_mdm.mdm_match_rule WHERE entity_id=? AND status='ACTIVE' ORDER BY id DESC LIMIT 1", entityId);
        if (!rules.isEmpty() && rules.get(0).get("rule_json") != null) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> w = new ObjectMapper().readValue(String.valueOf(rules.get(0).get("rule_json")), Map.class);
                weights.clear();
                for (Map.Entry<String, Object> e : w.entrySet()) if (e.getValue() instanceof Number n) weights.put(e.getKey(), n.doubleValue());
            } catch (Exception ignored) { }
        }
        String businessKey = text(b, "businessKey");
        List<Map<String, Object>> records = jdbc.queryForList("SELECT * FROM dam_mdm.mdm_golden_record WHERE entity_id=? AND status='ACTIVE' ORDER BY id DESC LIMIT 500", entityId);
        List<Map<String, Object>> result = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        for (Map<String, Object> record : records) {
            String candidateKey = text(record, "business_key");
            Map<String, Object> data;
            try {
                Object parsed = mapper.readValue(String.valueOf(record.get("data_json")), Object.class);
                if (parsed instanceof Map<?, ?> map) data = new LinkedHashMap<>((Map<String, Object>) map);
                else if (parsed instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?, ?> map)
                    data = new LinkedHashMap<>((Map<String, Object>) map);
                else data = Map.of();
            } catch (Exception e) { data = Map.of(); }
            double score;
            if (businessKey != null && !businessKey.isBlank() && businessKey.equals(candidateKey)) score = 1.0;
            else {
                double sum = 0; double weightSum = 0;
                for (Map.Entry<String, Double> e : weights.entrySet()) {
                    weightSum += e.getValue();
                    Object v = input.get(e.getKey());
                    Object c = data.get(e.getKey());
                    sum += e.getValue() * similarity(v == null ? null : String.valueOf(v), c == null ? null : String.valueOf(c));
                }
                score = weightSum == 0 ? 0 : sum / weightSum;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("recordId", record.get("id"));
            item.put("businessKey", candidateKey);
            item.put("score", Math.round(score * 10000d) / 10000d);
            item.put("data", data);
            result.add(item);
        }
        result.sort((a, b2) -> Double.compare((Double) b2.get("score"), (Double) a.get("score")));
        if (!result.isEmpty()) {
            Map<String, Object> top = result.get(0);
            double score = (Double) top.get("score");
            if (score < 1 && score >= 0.5) {
                Long existing = jdbc.queryForObject("SELECT COUNT(*) FROM dam_mdm.mdm_review_queue WHERE entity_id=? AND candidate_id=? AND status='PENDING'",
                        Long.class, entityId, top.get("recordId"));
                if (existing == null || existing == 0) {
                    jdbc.update("INSERT INTO dam_mdm.mdm_review_queue(entity_id,business_key,input_json,candidate_id,score,status) VALUES(?,?,?,?,?,'PENDING')",
                            entityId, businessKey, json(input), top.get("recordId"), score);
                }
            }
        }
        return Result.success(result.stream().limit(10).toList());
    }

    private static String json(Map<String, Object> value) {
        try { return new ObjectMapper().writeValueAsString(value); } catch (Exception e) { return String.valueOf(value); }
    }

    private static double similarity(String a, String b) {
        if (a == null || b == null || a.isBlank() || b.isBlank()) return 0;
        String x = a.trim().toLowerCase(Locale.ROOT), y = b.trim().toLowerCase(Locale.ROOT);
        if (x.equals(y)) return 1;
        int[] prev = new int[y.length() + 1], cur = new int[y.length() + 1];
        for (int j = 0; j <= y.length(); j++) prev[j] = j;
        for (int i = 1; i <= x.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= y.length(); j++) {
                int cost = x.charAt(i - 1) == y.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev; prev = cur; cur = tmp;
        }
        return 1d - (double) prev[y.length()] / Math.max(x.length(), y.length());
    }

    @GetMapping("/review-queue")
    public Result<List<Map<String, Object>>> reviewQueue(@RequestParam(required = false) String status) {
        if (status == null || status.isBlank()) return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_review_queue ORDER BY id DESC LIMIT 500"));
        return Result.success(jdbc.queryForList("SELECT * FROM dam_mdm.mdm_review_queue WHERE status=? ORDER BY id DESC LIMIT 500", status));
    }

    @Transactional
    @PostMapping("/review-queue/{id}/decide")
    public Result<Void> decideReview(@PathVariable long id, @RequestBody Map<String, Object> b) {
        String status = textOr(b, "status", "APPROVED");
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) throw new com.dam.platform.common.exception.BusinessException(400, "status 仅支持 APPROVED/REJECTED");
        if ("APPROVED".equals(status)) {
            List<Map<String, Object>> reviews = jdbc.queryForList("SELECT * FROM dam_mdm.mdm_review_queue WHERE id=?", id);
            if (reviews.isEmpty()) throw new com.dam.platform.common.exception.BusinessException(404, "复核记录不存在");
            Long candidateId = reviews.get(0).get("candidate_id") instanceof Number n ? n.longValue() : null;
            String input = reviews.get(0).get("input_json") == null ? null : String.valueOf(reviews.get(0).get("input_json"));
            if (candidateId != null && input != null) mergeIntoGolden(candidateId, input);
        }
        jdbc.update("UPDATE dam_mdm.mdm_review_queue SET status=?,reviewer=?,comment=?,decided_at=CURRENT_TIMESTAMP WHERE id=?",
                status, text(b, "reviewer"), text(b, "comment"), id);
        return Result.success();
    }

    @SuppressWarnings("unchecked")
    private void mergeIntoGolden(long candidateId, String inputJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> input = mapper.readValue(inputJson, Map.class);
            List<Map<String, Object>> records = jdbc.queryForList("SELECT * FROM dam_mdm.mdm_golden_record WHERE id=?", candidateId);
            if (records.isEmpty()) return;
            Object parsed = mapper.readValue(String.valueOf(records.get(0).get("data_json")), Object.class);
            Map<String, Object> current;
            if (parsed instanceof Map<?, ?> map) current = new LinkedHashMap<>((Map<String, Object>) map);
            else current = new LinkedHashMap<>();
            current.putAll(input);
            jdbc.update("UPDATE dam_mdm.mdm_golden_record SET data_json=?,version=COALESCE(version,1)+1,updated_at=CURRENT_TIMESTAMP WHERE id=?",
                    mapper.writeValueAsString(current), candidateId);
        } catch (Exception e) {
            throw new com.dam.platform.common.exception.BusinessException(400, "复核输入不是合法 JSON 对象");
        }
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

    @GetMapping("/quality/overview")
    public Result<Map<String, Object>> qualityOverview() {
        long total = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_mdm.mdm_golden_record WHERE status='ACTIVE'", Long.class)).orElse(0L);
        long missingKey = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_mdm.mdm_golden_record WHERE status='ACTIVE' AND (business_key IS NULL OR business_key='')", Long.class)).orElse(0L);
        long missingData = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM dam_mdm.mdm_golden_record WHERE status='ACTIVE' AND data_json IS NULL", Long.class)).orElse(0L);
        long duplicates = Optional.ofNullable(jdbc.queryForObject("SELECT COUNT(*) FROM (SELECT business_key FROM dam_mdm.mdm_golden_record WHERE status='ACTIVE' GROUP BY business_key HAVING COUNT(*)>1) d", Long.class)).orElse(0L);
        long issues = missingKey + missingData;
        double score = total == 0 ? 100.0 : Math.round((total - issues) * 10000.0 / total) / 100.0;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total); result.put("missingBusinessKey", missingKey);
        result.put("missingData", missingData); result.put("duplicateBusinessKeys", duplicates);
        result.put("score", score);
        return Result.success(result);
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
