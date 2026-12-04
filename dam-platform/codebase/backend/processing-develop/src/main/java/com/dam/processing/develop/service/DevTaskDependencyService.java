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
        jdbc.update("INSERT INTO dam_dpp.dev_task_dependency(task_id,depends_on_task_id) VALUES(?,?) ON CONFLICT DO NOTHING",
                taskId, dependsOnTaskId);
    }

    public void remove(long taskId, long dependsOnTaskId) {
        jdbc.update("DELETE FROM dam_dpp.dev_task_dependency WHERE task_id=? AND depends_on_task_id=?", taskId, dependsOnTaskId);
    }
}
