# DAN API 契约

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

- `/api/metrics/**`
- `/api/catalog/reports/**`
- `/api/catalog/internal/ai/**`

## 端点清单（73 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| analytics-report | GET | `/api/catalog/dashboards` |
| analytics-report | POST | `/api/catalog/dashboards` |
| analytics-report | DELETE | `/api/catalog/dashboards/{id}` |
| analytics-report | PUT | `/api/catalog/dashboards/{id}` |
| analytics-report | GET | `/api/catalog/dashboards/{id}/render` |
| analytics-report | POST | `/api/catalog/internal/ai/metrics/sql` |
| analytics-report | POST | `/api/catalog/internal/ai/reports/generate` |
| analytics-report | POST | `/api/catalog/internal/ai/reports/save-generated` |
| analytics-report | POST | `/api/catalog/internal/ai/reports/title` |
| analytics-report | GET | `/api/catalog/internal/ai/reports/{id}` |
| analytics-report | POST | `/api/catalog/report/execute` |
| analytics-report | POST | `/api/catalog/reports` |
| analytics-report | GET | `/api/catalog/reports/cards` |
| analytics-report | GET | `/api/catalog/reports/delivery-logs` |
| analytics-report | GET | `/api/catalog/reports/dimensions` |
| analytics-report | GET | `/api/catalog/reports/exports/{taskId}` |
| analytics-report | GET | `/api/catalog/reports/exports/{taskId}/download` |
| analytics-report | GET | `/api/catalog/reports/lineage/all` |
| analytics-report | GET | `/api/catalog/reports/self-service/queries` |
| analytics-report | POST | `/api/catalog/reports/self-service/queries` |
| analytics-report | DELETE | `/api/catalog/reports/self-service/queries/{id}` |
| analytics-report | POST | `/api/catalog/reports/self-service/query` |
| analytics-report | GET | `/api/catalog/reports/subscriptions` |
| analytics-report | POST | `/api/catalog/reports/subscriptions/run` |
| analytics-report | POST | `/api/catalog/reports/subscriptions/{id}/status` |
| analytics-report | DELETE | `/api/catalog/reports/{id}` |
| analytics-report | GET | `/api/catalog/reports/{id}` |
| analytics-report | PUT | `/api/catalog/reports/{id}` |
| analytics-report | POST | `/api/catalog/reports/{id}/drill` |
| analytics-report | POST | `/api/catalog/reports/{id}/export` |
| analytics-report | POST | `/api/catalog/reports/{id}/export/async` |
| analytics-report | POST | `/api/catalog/reports/{id}/export/excel` |
| analytics-report | GET | `/api/catalog/reports/{id}/layout` |
| analytics-report | PUT | `/api/catalog/reports/{id}/layout` |
| analytics-report | GET | `/api/catalog/reports/{id}/lineage` |
| analytics-report | POST | `/api/catalog/reports/{id}/lineage` |
| analytics-report | POST | `/api/catalog/reports/{id}/lineage/parse` |
| analytics-report | GET | `/api/catalog/reports/{id}/subscriptions` |
| analytics-report | POST | `/api/catalog/reports/{id}/subscriptions` |
| analytics-metric | GET | `/api/metrics` |
| analytics-metric | POST | `/api/metrics` |
| analytics-metric | GET | `/api/metrics/approvals/pending` |
| analytics-metric | GET | `/api/metrics/categories` |
| analytics-metric | POST | `/api/metrics/categories` |
| analytics-metric | DELETE | `/api/metrics/categories/{id}` |
| analytics-metric | GET | `/api/metrics/formulas` |
| analytics-metric | POST | `/api/metrics/formulas` |
| analytics-metric | DELETE | `/api/metrics/formulas/{id}` |
| analytics-metric | POST | `/api/metrics/formulas/{id}/evaluate` |
| analytics-metric | GET | `/api/metrics/internal/active` |
| analytics-metric | GET | `/api/metrics/internal/by-data-source/{dataSourceId:\}` |
| analytics-metric | GET | `/api/metrics/semantic-models` |
| analytics-metric | POST | `/api/metrics/semantic-models` |
| analytics-metric | DELETE | `/api/metrics/semantic-models/{id}` |
| analytics-metric | POST | `/api/metrics/semantic-models/{id}/query` |
| analytics-metric | GET | `/api/metrics/status` |
| analytics-metric | GET | `/api/metrics/time-grains` |
| analytics-metric | POST | `/api/metrics/time-grains` |
| analytics-metric | DELETE | `/api/metrics/time-grains/{id}` |
| analytics-metric | POST | `/api/metrics/versions/{versionId}/approve` |
| analytics-metric | POST | `/api/metrics/versions/{versionId}/publish` |
| analytics-metric | POST | `/api/metrics/versions/{versionId}/reject` |
| analytics-metric | DELETE | `/api/metrics/{id:\}` |
| analytics-metric | GET | `/api/metrics/{id:\}` |
| analytics-metric | PUT | `/api/metrics/{id:\}` |
| analytics-metric | POST | `/api/metrics/{id:\}/ai-sql` |
| analytics-metric | GET | `/api/metrics/{id:\}/values` |
| analytics-metric | POST | `/api/metrics/{id:\}/values` |
| analytics-metric | DELETE | `/api/metrics/{id:\}/values/{valueId:\}` |
| analytics-metric | GET | `/api/metrics/{id}/lineage` |
| analytics-metric | POST | `/api/metrics/{id}/lineage` |
| analytics-metric | GET | `/api/metrics/{id}/versions` |
| analytics-metric | POST | `/api/metrics/{id}/versions` |

## 跨产品调用

- DAM `/api/catalog/report-data/**`：报表数据源、资产、指标、知识

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
