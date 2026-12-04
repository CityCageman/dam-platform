package com.dam.processing.develop.controller;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import com.dam.platform.common.exception.BusinessException;
import com.dam.platform.common.vo.PageResult;
import com.dam.platform.common.vo.Result;
import com.dam.processing.develop.dto.DevTaskCreateRequest;
import com.dam.processing.develop.dto.DevTaskExecutionResult;
import com.dam.processing.develop.dto.DevTaskExecuteRequest;
import com.dam.processing.develop.dto.DevTaskSchemaResult;
import com.dam.processing.develop.dto.DevTaskUpdateRequest;
import com.dam.processing.develop.entity.DevTask;
import com.dam.processing.develop.entity.DevTaskVersion;
import com.dam.processing.develop.service.DevTaskExecutionService;
import com.dam.processing.develop.service.DevTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据开发任务管理接口
 * <p>
 * 提供 SQL/Python/Shell 任务定义的增删改查、版本查询与发布/下线。任务内容变更时
 * 自动生成新版本；所有响应统一使用 {@link Result} 包装。除任务管理外，额外提供
 * 已发布 SQL 任务的只读执行入口（单条 SELECT/WITH）与参数/列信息探测；Python/Shell
 * 任务不提供执行能力。
 *
 * @author DAM Platform
 */
@RestController
@RequestMapping("/api/dev")
@RequiredArgsConstructor
public class DevTaskController {

    /** 数据开发任务服务 */
    private final DevTaskService devTaskService;

    /** SQL 任务执行服务 */
    private final DevTaskExecutionService devTaskExecutionService;
    private final com.dam.processing.develop.service.DevTaskDependencyService dependencies;

    /**
     * 数据开发服务运行状态
     *
     * @return 服务名、运行状态与角色
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("service", "processing-develop");
        status.put("status", "UP");
        status.put("role", "data development");
        // 能力边界：仅支持已发布 SQL 任务的只读 SELECT/WITH 执行，Python/Shell 未实现
        status.put("executionEngine", "sql-select-only");
        status.put("executionEngineNote", "仅执行 PUBLISHED 的 SQL 任务单条只读 SELECT/WITH；Python/Shell 未实现");
        return Result.success(status);
    }

    /**
     * 分页查询任务列表
     *
     * @param keyword  关键字，模糊匹配任务编码或任务名称
     * @param taskType 任务类型（SQL/PYTHON/SHELL）
     * @param status   发布状态（DRAFT/PUBLISHED/OFFLINE）
     * @param page     页码，从 1 开始，默认 1
     * @param pageSize 每页条数，默认 20，最大 200
     * @return 任务分页结果
     */
    @GetMapping("/tasks")
    public Result<PageResult<DevTask>> pageTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String taskType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(devTaskService.page(keyword, taskType, status, page, pageSize));
    }

    /**
     * 查询任务详情
     *
     * @param id 任务 ID
     * @return 任务定义
     */
    @GetMapping("/tasks/{id}")
    public Result<DevTask> getTask(@PathVariable Long id) {
        return Result.success(devTaskService.getTask(id));
    }

    /**
     * 创建任务
     * <p>
     * taskCode/taskName/taskType/content 必填；创建后状态为 DRAFT、版本号为 1。
     *
     * @param request 创建请求
     * @return 创建后的任务
     */
    @PostMapping("/tasks")
    public Result<DevTask> createTask(@Valid @RequestBody DevTaskCreateRequest request) {
        return Result.success(devTaskService.create(request));
    }

    /**
     * 更新任务（taskCode 不可修改）
     * <p>
     * content 与当前内容不同时，版本号加 1 并写入版本记录。
     *
     * @param id      任务 ID
     * @param request 更新请求
     * @return 更新后的任务
     */
    @PutMapping("/tasks/{id}")
    public Result<DevTask> updateTask(@PathVariable Long id,
                                      @Valid @RequestBody DevTaskUpdateRequest request) {
        return Result.success(devTaskService.update(id, request));
    }

    /**
     * 逻辑删除任务
     *
     * @param id 任务 ID
     * @return 空结果
     */
    @DeleteMapping("/tasks/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        devTaskService.delete(id);
        return Result.success();
    }

    /**
     * 发布任务（DRAFT/OFFLINE → PUBLISHED）
     *
     * @param id 任务 ID
     * @return 发布后的任务
     */
    @GetMapping("/tasks/{id}/dependencies")
    public Result<List<Map<String, Object>>> dependencies(@PathVariable Long id) {
        return Result.success(dependencies.query(id));
    }

    @PostMapping("/tasks/{id}/execute-graph")
    public Result<List<Map<String, Object>>> executeGraph(@PathVariable Long id) {
        requireLogin();
        Long runId = dependencies.startGraphRun(id);
        List<Map<String, Object>> results = new ArrayList<>();
        for (Long taskId : dependencies.order(id)) {
            try {
                DevTaskExecutionResult result = devTaskExecutionService.execute(taskId, Map.of());
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("taskId", taskId);
                row.put("status", "SUCCESS");
                row.put("rowCount", result.rowCount());
                row.put("elapsedMs", result.elapsedMs());
                results.add(row);
            } catch (Exception e) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("taskId", taskId);
                row.put("status", "FAILED");
                row.put("error", e.getMessage());
                results.add(row);
                break;
            }
        }
        boolean failed = results.stream().anyMatch(r -> "FAILED".equals(r.get("status")));
        try {
            dependencies.finishGraphRun(runId, failed ? "FAILED" : "SUCCESS",
                    new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(results));
        } catch (Exception ignored) { }
        return Result.success(results);
    }

    @GetMapping("/tasks/{id}/graph-runs")
    public Result<List<Map<String, Object>>> graphRuns(@PathVariable Long id) {
        requireLogin();
        return Result.success(dependencies.graphRuns(id));
    }

    @GetMapping("/tasks/{id}/dependency-order")
    public Result<List<Long>> dependencyOrder(@PathVariable Long id) {
        return Result.success(dependencies.order(id));
    }

    @PostMapping("/tasks/{id}/dependencies")
    public Result<Void> addDependency(@PathVariable Long id, @RequestBody Map<String, Object> b) {
        if (b.get("dependsOnTaskId") == null) throw new com.dam.platform.common.exception.BusinessException(400, "dependsOnTaskId 必填");
        long dependsOn = ((Number) b.get("dependsOnTaskId")).longValue();
        if (dependsOn == id) throw new com.dam.platform.common.exception.BusinessException(400, "任务不能依赖自身");
        dependencies.add(id, dependsOn);
        return Result.success();
    }

    @DeleteMapping("/tasks/{id}/dependencies/{dependsOnTaskId}")
    public Result<Void> removeDependency(@PathVariable Long id, @PathVariable Long dependsOnTaskId) {
        dependencies.remove(id, dependsOnTaskId);
        return Result.success();
    }

    @PostMapping("/tasks/{id}/publish")
    public Result<DevTask> publishTask(@PathVariable Long id) {
        return Result.success(devTaskService.publish(id));
    }

    /**
     * 下线任务（PUBLISHED → OFFLINE）
     *
     * @param id 任务 ID
     * @return 下线后的任务
     */
    @PostMapping("/tasks/{id}/offline")
    public Result<DevTask> offlineTask(@PathVariable Long id) {
        return Result.success(devTaskService.offline(id));
    }

    /**
     * 执行已发布的 SQL 任务（仅只读 SELECT/WITH）
     * <p>
     * 需登录。仅 SQL 类型且 status=PUBLISHED 的任务可执行；SQL 中的 {@code :name}
     * 按出现顺序绑定请求 {@code params} 中的同名参数。执行结果（列、行、行数、耗时）
     * 直接返回，不写入执行历史表。
     *
     * @param id      任务 ID
     * @param request 执行参数，可为空
     * @return 执行结果
     */
    @PostMapping("/tasks/{id}/execute")
    public Result<DevTaskExecutionResult> executeTask(
            @PathVariable Long id,
            @RequestBody(required = false) DevTaskExecuteRequest request) {
        requireLogin();
        Map<String, Object> params = request == null || request.getParams() == null
                ? Map.of() : request.getParams();
        return Result.success(devTaskExecutionService.execute(id, params));
    }

    /**
     * 查询 SQL 任务的命名参数与结果列信息
     * <p>
     * 需登录。仅 SQL 类型且 status=PUBLISHED 的任务可探测；列信息通过
     * {@code LIMIT 0} 查询获取，不读取业务数据。
     *
     * @param id 任务 ID
     * @return 参数名与列信息
     */
    @PostMapping("/tasks/{id}/execute-sql")
    public Result<DevTaskExecutionResult> executeSql(
            @PathVariable Long id,
            @RequestBody(required = false) DevTaskExecuteRequest request) {
        requireLogin();
        if (request == null || request.getSql() == null) throw new com.dam.platform.common.exception.BusinessException(400, "SQL 不能为空");
        Map<String, Object> params = request.getParams() == null ? Map.of() : request.getParams();
        return Result.success(devTaskExecutionService.executeAdhoc(id, request.getSql(), params));
    }

    @GetMapping("/tasks/{id}/execute/schema")
    public Result<DevTaskSchemaResult> executeSchema(@PathVariable Long id) {
        requireLogin();
        return Result.success(devTaskExecutionService.describeSchema(id));
    }

    /**
     * 查询任务的版本列表（最新版本在前）
     *
     * @param id 任务 ID
     * @return 版本列表
     */
    @GetMapping("/tasks/{id}/versions")
    public Result<List<DevTaskVersion>> listVersions(@PathVariable Long id) {
        return Result.success(devTaskService.listVersions(id));
    }

    /**
     * 查询任务指定版本详情
     *
     * @param id        任务 ID
     * @param versionNo 版本号
     * @return 版本快照
     */
    @GetMapping("/tasks/{id}/versions/{versionNo}")
    public Result<DevTaskVersion> getVersion(@PathVariable Long id,
                                             @PathVariable Integer versionNo) {
        return Result.success(devTaskService.getVersion(id, versionNo));
    }

    /**
     * 校验当前请求已登录；未登录统一转换为 401 业务异常
     */
    private static void requireLogin() {
        try {
            StpUtil.checkLogin();
        } catch (NotLoginException e) {
            throw new BusinessException(401, "未登录");
        }
    }
}
