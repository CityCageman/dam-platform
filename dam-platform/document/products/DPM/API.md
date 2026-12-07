# DPM API 契约

Base URL：`/api`（经网关）

## 鉴权

```http
token: <JWT>
```

登录接口：`POST /api/auth/login`。除登录/公钥外，网关要求 token。

## 统一响应

```json
{"code":200,"message":"success","data":{}}
```

## 网关路由

- `/api/portal/**`
- `/api/catalog/menus/**`
- `/api/task-center/**`
- `/api/scheduler/**`
- `/api/operations/**`
- `/api/observability/**`

## 端点清单（131 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| platform-system | GET | `/api/catalog/menus` |
| platform-observability | GET | `/api/observability/alert-rules` |
| platform-observability | POST | `/api/observability/alert-rules` |
| platform-observability | GET | `/api/observability/alerts` |
| platform-observability | POST | `/api/observability/alerts` |
| platform-observability | POST | `/api/observability/alerts/evaluate` |
| platform-observability | PUT | `/api/observability/alerts/{id}/resolve` |
| platform-observability | POST | `/api/observability/collect/run` |
| platform-observability | DELETE | `/api/observability/logs` |
| platform-observability | GET | `/api/observability/logs` |
| platform-observability | POST | `/api/observability/logs` |
| platform-observability | POST | `/api/observability/logs/collect/run` |
| platform-observability | GET | `/api/observability/metrics` |
| platform-observability | POST | `/api/observability/metrics` |
| platform-observability | GET | `/api/observability/metrics/summary` |
| platform-observability | GET | `/api/observability/overview` |
| platform-observability | GET | `/api/observability/services` |
| platform-observability | POST | `/api/observability/services` |
| platform-observability | PUT | `/api/observability/services/{id}` |
| platform-observability | GET | `/api/observability/status` |
| platform-observability | GET | `/api/observability/tasks` |
| platform-observability | POST | `/api/observability/tasks` |
| platform-observability | GET | `/api/observability/traces` |
| platform-observability | POST | `/api/observability/traces` |
| platform-observability | GET | `/api/observability/traces/{traceId}` |
| platform-observability | GET | `/api/observability/traces/{traceId}/tree` |
| platform-operations | GET | `/api/operations/alerts` |
| platform-operations | POST | `/api/operations/alerts` |
| platform-operations | POST | `/api/operations/alerts/{id}/resolve` |
| platform-operations | GET | `/api/operations/cost-summary` |
| platform-operations | GET | `/api/operations/costs` |
| platform-operations | POST | `/api/operations/costs` |
| platform-operations | GET | `/api/operations/dashboard` |
| platform-operations | GET | `/api/operations/dashboard/overview` |
| platform-operations | GET | `/api/operations/oncall` |
| platform-operations | POST | `/api/operations/oncall` |
| platform-operations | GET | `/api/operations/tickets` |
| platform-operations | POST | `/api/operations/tickets` |
| platform-operations | GET | `/api/operations/tickets/sla` |
| platform-operations | PUT | `/api/operations/tickets/{id}/assign` |
| platform-operations | GET | `/api/operations/tickets/{id}/sla` |
| platform-operations | PUT | `/api/operations/tickets/{id}/status` |
| platform-operations | GET | `/api/operations/tickets/{ticketId}/comments` |
| platform-operations | POST | `/api/operations/tickets/{ticketId}/comments` |
| platform-operations | GET | `/api/operations/usage-stats` |
| platform-operations | GET | `/api/operations/user-behavior` |
| platform-operations | GET | `/api/operations/valuation/distribution` |
| platform-operations | POST | `/api/operations/valuation/evaluate-all` |
| platform-operations | GET | `/api/operations/valuation/{assetId}` |
| platform-portal | GET | `/api/portal/domains` |
| platform-portal | GET | `/api/portal/domains/{code}` |
| platform-portal | GET | `/api/portal/home/summary` |
| platform-portal | GET | `/api/portal/status` |
| platform-scheduler | GET | `/api/scheduler/backfills` |
| platform-scheduler | POST | `/api/scheduler/backfills/{id}/execute` |
| platform-scheduler | POST | `/api/scheduler/backfills/{id}/status` |
| platform-scheduler | GET | `/api/scheduler/calendar/next` |
| platform-scheduler | GET | `/api/scheduler/calendars` |
| platform-scheduler | POST | `/api/scheduler/calendars` |
| platform-scheduler | GET | `/api/scheduler/dags` |
| platform-scheduler | POST | `/api/scheduler/dags` |
| platform-scheduler | DELETE | `/api/scheduler/dags/{code}` |
| platform-scheduler | GET | `/api/scheduler/dags/{code}` |
| platform-scheduler | PUT | `/api/scheduler/dags/{code}` |
| platform-scheduler | POST | `/api/scheduler/dispatch/run` |
| platform-scheduler | GET | `/api/scheduler/dispatch/status` |
| platform-scheduler | POST | `/api/scheduler/engine/dolphin/test` |
| platform-scheduler | GET | `/api/scheduler/engine/status` |
| platform-scheduler | GET | `/api/scheduler/jobs` |
| platform-scheduler | POST | `/api/scheduler/jobs` |
| platform-scheduler | DELETE | `/api/scheduler/jobs/{id}` |
| platform-scheduler | GET | `/api/scheduler/jobs/{id}` |
| platform-scheduler | PUT | `/api/scheduler/jobs/{id}` |
| platform-scheduler | GET | `/api/scheduler/jobs/{id}/runs` |
| platform-scheduler | POST | `/api/scheduler/jobs/{id}/status` |
| platform-scheduler | POST | `/api/scheduler/jobs/{id}/trigger` |
| platform-scheduler | POST | `/api/scheduler/jobs/{jobId}/backfill` |
| platform-scheduler | GET | `/api/scheduler/resource-groups` |
| platform-scheduler | POST | `/api/scheduler/resource-groups` |
| platform-scheduler | DELETE | `/api/scheduler/resource-groups/{id}` |
| platform-scheduler | PUT | `/api/scheduler/resource-groups/{id}` |
| platform-scheduler | GET | `/api/scheduler/sla` |
| platform-scheduler | POST | `/api/scheduler/sla` |
| platform-scheduler | GET | `/api/scheduler/status` |
| platform-system | GET | `/api/system/audit-logs` |
| platform-system | GET | `/api/system/configs` |
| platform-system | POST | `/api/system/configs` |
| platform-system | DELETE | `/api/system/configs/{key}` |
| platform-system | GET | `/api/system/notifications` |
| platform-system | POST | `/api/system/notifications` |
| platform-system | POST | `/api/system/notifications/{id}/push` |
| platform-system | POST | `/api/system/notifications/{id}/read` |
| platform-system | GET | `/api/system/orgs` |
| platform-system | POST | `/api/system/orgs` |
| platform-system | DELETE | `/api/system/orgs/{code}` |
| platform-system | GET | `/api/system/tenants` |
| platform-system | POST | `/api/system/tenants` |
| platform-system | GET | `/api/system/tenants/{id}/users` |
| platform-system | DELETE | `/api/system/tenants/{id}/users/{userId}` |
| platform-system | POST | `/api/system/tenants/{id}/users/{userId}` |
| platform-task-center | GET | `/api/task-center/alerts` |
| platform-task-center | POST | `/api/task-center/alerts` |
| platform-task-center | POST | `/api/task-center/alerts/{id}/resolve` |
| platform-task-center | GET | `/api/task-center/calendars` |
| platform-task-center | POST | `/api/task-center/calendars` |
| platform-task-center | POST | `/api/task-center/callbacks/start` |
| platform-task-center | GET | `/api/task-center/callbacks/{instanceId}` |
| platform-task-center | POST | `/api/task-center/callbacks/{instanceId}/finish` |
| platform-task-center | POST | `/api/task-center/callbacks/{instanceId}/log` |
| platform-task-center | GET | `/api/task-center/definitions` |
| platform-task-center | POST | `/api/task-center/definitions` |
| platform-task-center | DELETE | `/api/task-center/definitions/{id}` |
| platform-task-center | GET | `/api/task-center/definitions/{id}` |
| platform-task-center | PUT | `/api/task-center/definitions/{id}` |
| platform-task-center | POST | `/api/task-center/definitions/{id}/trigger` |
| platform-task-center | GET | `/api/task-center/dependencies` |
| platform-task-center | POST | `/api/task-center/dependencies` |
| platform-task-center | DELETE | `/api/task-center/dependencies/{id}` |
| platform-task-center | GET | `/api/task-center/instances` |
| platform-task-center | GET | `/api/task-center/instances/{id}` |
| platform-task-center | POST | `/api/task-center/instances/{id}/cancel` |
| platform-task-center | GET | `/api/task-center/instances/{id}/logs` |
| platform-task-center | POST | `/api/task-center/instances/{id}/logs` |
| platform-task-center | POST | `/api/task-center/instances/{id}/retry` |
| platform-task-center | POST | `/api/task-center/instances/{id}/status` |
| platform-task-center | POST | `/api/task-center/recovery/run` |
| platform-task-center | GET | `/api/task-center/recovery/status` |
| platform-task-center | GET | `/api/task-center/slas` |
| platform-task-center | POST | `/api/task-center/slas` |
| platform-task-center | DELETE | `/api/task-center/slas/{id}` |
| platform-task-center | GET | `/api/task-center/status` |

## 跨产品调用

- DAM `/api/catalog/assets/**`：资产统计/运维看板

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
