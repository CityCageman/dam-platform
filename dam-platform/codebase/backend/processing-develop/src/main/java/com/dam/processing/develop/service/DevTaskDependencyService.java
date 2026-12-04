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
