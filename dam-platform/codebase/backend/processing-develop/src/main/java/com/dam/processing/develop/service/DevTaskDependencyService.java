package com.dam.processing.develop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DevTaskDependencyService {

    private final JdbcTemplate jdbc;

    public List<Map<String, Object>> query(long taskId) {
        return jdbc.queryForList("SELECT * FROM dam_dpp.dev_task_dependency WHERE task_id=? ORDER BY id", taskId);
    }

    public void add(long taskId, long dependsOnTaskId) {
        if (wouldCreateCycle(taskId, dependsOnTaskId)) {
            throw new com.dam.platform.common.exception.BusinessException(400, "任务依赖会形成环");
        }
        jdbc.update("INSERT INTO dam_dpp.dev_task_dependency(task_id,depends_on_task_id) VALUES(?,?) ON CONFLICT DO NOTHING",
                taskId, dependsOnTaskId);
    }

    public Long startGraphRun(long taskId) {
        return jdbc.queryForObject("INSERT INTO dam_dpp.dev_task_graph_run(task_id,status) VALUES(?,'RUNNING') RETURNING id", Long.class, taskId);
    }

    public void finishGraphRun(long runId, String status, String resultJson) {
        jdbc.update("UPDATE dam_dpp.dev_task_graph_run SET status=?,result_json=?,finished_at=CURRENT_TIMESTAMP WHERE id=?",
                status, resultJson, runId);
    }

    public List<Map<String, Object>> graphRuns(long taskId) {
        return jdbc.queryForList("SELECT * FROM dam_dpp.dev_task_graph_run WHERE task_id=? ORDER BY id DESC LIMIT 100", taskId);
    }

    /** 返回从根依赖到任务自身的拓扑顺序。 */
    public List<Long> order(long taskId) {
        java.util.LinkedHashSet<Long> visited = new java.util.LinkedHashSet<>();
        java.util.List<Long> result = new java.util.ArrayList<>();
        visit(taskId, visited, result, new java.util.HashSet<>());
        return result;
    }

    private void visit(long taskId, java.util.Set<Long> visited, java.util.List<Long> result, java.util.Set<Long> stack) {
        if (visited.contains(taskId)) return;
        if (!stack.add(taskId)) throw new com.dam.platform.common.exception.BusinessException(400, "任务依赖存在环");
        for (Map<String, Object> row : jdbc.queryForList("SELECT depends_on_task_id FROM dam_dpp.dev_task_dependency WHERE task_id=?", taskId)) {
            Object v = row.get("depends_on_task_id");
            if (v instanceof Number n) visit(n.longValue(), visited, result, stack);
        }
        stack.remove(taskId);
        visited.add(taskId);
        result.add(taskId);
    }

    /** 从 dependsOnTaskId 出发沿依赖向上查找，若回到 taskId 则成环。 */
    private boolean wouldCreateCycle(long taskId, long dependsOnTaskId) {
        java.util.Set<Long> visited = new java.util.HashSet<>();
        java.util.ArrayDeque<Long> queue = new java.util.ArrayDeque<>();
        queue.add(dependsOnTaskId);
        while (!queue.isEmpty()) {
            long current = queue.poll();
            if (current == taskId) return true;
            if (!visited.add(current)) continue;
            for (Map<String, Object> row : jdbc.queryForList("SELECT depends_on_task_id FROM dam_dpp.dev_task_dependency WHERE task_id=?", current)) {
                Object v = row.get("depends_on_task_id");
                if (v instanceof Number n) queue.add(n.longValue());
            }
        }
        return false;
    }

    public void remove(long taskId, long dependsOnTaskId) {
        jdbc.update("DELETE FROM dam_dpp.dev_task_dependency WHERE task_id=? AND depends_on_task_id=?", taskId, dependsOnTaskId);
    }
}
