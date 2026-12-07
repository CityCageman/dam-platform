package com.dam.ai.workbench.controller;

import com.dam.platform.common.vo.Result;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/ai-workbench")
public class AiGovernanceController {

    private final JdbcTemplate jdbc;

    public AiGovernanceController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/feedback")
    public Result<List<Map<String, Object>>> feedback() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_ai.ai_feedback ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/feedback")
    public Result<Void> addFeedback(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_ai.ai_feedback(task_id,rating,category,comment,created_by) VALUES(?,?,?,?,?)",
                lng(b, "taskId"), integer(b, "rating"), text(b, "category"), text(b, "comment"), text(b, "createdBy"));
        return Result.success();
    }

    @GetMapping("/reviews")
    public Result<List<Map<String, Object>>> reviews() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_ai.ai_review ORDER BY id DESC LIMIT 500"));
    }

    @PostMapping("/reviews")
    public Result<Void> addReview(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO dam_ai.ai_review(target_type,target_id,reviewer,decision,comment) VALUES(?,?,?,?,?)",
                text(b, "targetType"), lng(b, "targetId"), text(b, "reviewer"), textOr(b, "decision", "PENDING"), text(b, "comment"));
        return Result.success();
    }

    @PostMapping("/reviews/{id}/decide")
    public Result<Void> decide(@PathVariable long id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE dam_ai.ai_review SET decision=?,comment=?,decided_at=CURRENT_TIMESTAMP WHERE id=?",
                textOr(b, "decision", "APPROVED"), text(b, "comment"), id);
        return Result.success();
    }

    @GetMapping("/evaluations")
    public Result<List<Map<String, Object>>> evaluations() {
        return Result.success(jdbc.queryForList("SELECT * FROM dam_ai.ai_evaluation ORDER BY id DESC LIMIT 500"));
    }

    @GetMapping("/evaluations/summary")
    public Result<Map<String, Object>> evaluationSummary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", jdbc.queryForMap("SELECT COUNT(*) AS calls, COALESCE(AVG(score),0) AS avgScore FROM dam_ai.ai_evaluation"));
        data.put("byModel", jdbc.queryForList("SELECT model_name,COUNT(*) AS calls,COALESCE(AVG(score),0) AS avgScore FROM dam_ai.ai_evaluation GROUP BY model_name ORDER BY avgScore DESC"));
        data.put("byScenario", jdbc.queryForList("SELECT scenario,COUNT(*) AS calls,COALESCE(AVG(score),0) AS avgScore FROM dam_ai.ai_evaluation GROUP BY scenario ORDER BY avgScore DESC"));
        return Result.success(data);
    }

    @PostMapping("/evaluations")
    public Result<Void> addEvaluation(@RequestBody Map<String, Object> b) {
        java.math.BigDecimal score = dec(b, "score");
        jdbc.update("INSERT INTO dam_ai.ai_evaluation(model_name,scenario,score,metrics_json,comment) VALUES(?,?,?,?,?)",
                text(b, "modelName"), text(b, "scenario"), score, text(b, "metricsJson"), text(b, "comment"));
        if (score.compareTo(new java.math.BigDecimal("60")) < 0) {
            try {
                jdbc.update("INSERT INTO dam_dpm.sys_notification(title,content,level,status) VALUES(?,?, 'WARNING', 'UNREAD')",
                        "AI 评测低分", "模型 " + textOr(b, "modelName", "-") + " 场景 " + textOr(b, "scenario", "-") + " 得分 " + score);
            } catch (Exception ignored) { }
        }
        return Result.success();
    }

    private static String text(Map<String,Object> b, String k) { return b.get(k) == null ? null : String.valueOf(b.get(k)); }
    private static String textOr(Map<String,Object> b, String k, String d) { String v=text(b,k); return v==null||v.isBlank()?d:v; }
    private static Long lng(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?null:((Number)v).longValue(); }
    private static Integer integer(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?0:((Number)v).intValue(); }
    private static BigDecimal dec(Map<String,Object> b, String k) { Object v=b.get(k); return v==null?BigDecimal.ZERO:new BigDecimal(String.valueOf(v)); }
}
