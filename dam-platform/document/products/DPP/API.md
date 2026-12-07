# DPP API 契约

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

- `/api/dev/**`
- `/api/catalog/models/**`

## 端点清单（54 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| processing-model | GET | `/api/catalog/models` |
| processing-model | POST | `/api/catalog/models` |
| processing-model | PUT | `/api/catalog/models` |
| processing-model | GET | `/api/catalog/models/changes` |
| processing-model | POST | `/api/catalog/models/changes` |
| processing-model | POST | `/api/catalog/models/changes/{id}/approve` |
| processing-model | POST | `/api/catalog/models/changes/{id}/reject` |
| processing-model | POST | `/api/catalog/models/compare` |
| processing-model | GET | `/api/catalog/models/compare/assets` |
| processing-model | DELETE | `/api/catalog/models/fields/{fieldId}` |
| processing-model | GET | `/api/catalog/models/layers` |
| processing-model | POST | `/api/catalog/models/layers` |
| processing-model | GET | `/api/catalog/models/theme-domains` |
| processing-model | POST | `/api/catalog/models/theme-domains` |
| processing-model | DELETE | `/api/catalog/models/{id}` |
| processing-model | GET | `/api/catalog/models/{id}` |
| processing-model | POST | `/api/catalog/models/{id}/archive` |
| processing-model | POST | `/api/catalog/models/{id}/publish` |
| processing-model | GET | `/api/catalog/models/{modelId}/approval` |
| processing-model | POST | `/api/catalog/models/{modelId}/approve` |
| processing-model | GET | `/api/catalog/models/{modelId}/ddl` |
| processing-model | POST | `/api/catalog/models/{modelId}/ddl` |
| processing-model | POST | `/api/catalog/models/{modelId}/ddl/execute` |
| processing-model | POST | `/api/catalog/models/{modelId}/ddl/generate` |
| processing-model | GET | `/api/catalog/models/{modelId}/fields` |
| processing-model | POST | `/api/catalog/models/{modelId}/fields` |
| processing-model | PUT | `/api/catalog/models/{modelId}/fields` |
| processing-model | POST | `/api/catalog/models/{modelId}/reject` |
| processing-develop | GET | `/api/dev/resource-groups` |
| processing-develop | POST | `/api/dev/resource-groups` |
| processing-develop | DELETE | `/api/dev/resource-groups/{id}` |
| processing-develop | GET | `/api/dev/status` |
| processing-develop | GET | `/api/dev/tasks` |
| processing-develop | POST | `/api/dev/tasks` |
| processing-develop | DELETE | `/api/dev/tasks/{id}` |
| processing-develop | GET | `/api/dev/tasks/{id}` |
| processing-develop | PUT | `/api/dev/tasks/{id}` |
| processing-develop | GET | `/api/dev/tasks/{id}/dependencies` |
| processing-develop | POST | `/api/dev/tasks/{id}/dependencies` |
| processing-develop | DELETE | `/api/dev/tasks/{id}/dependencies/{dependsOnTaskId}` |
| processing-develop | GET | `/api/dev/tasks/{id}/dependency-order` |
| processing-develop | POST | `/api/dev/tasks/{id}/execute` |
| processing-develop | POST | `/api/dev/tasks/{id}/execute-graph` |
| processing-develop | POST | `/api/dev/tasks/{id}/execute-sql` |
| processing-develop | GET | `/api/dev/tasks/{id}/execute/schema` |
| processing-develop | GET | `/api/dev/tasks/{id}/graph-runs` |
| processing-develop | POST | `/api/dev/tasks/{id}/offline` |
| processing-develop | POST | `/api/dev/tasks/{id}/publish` |
| processing-develop | GET | `/api/dev/tasks/{id}/versions` |
| processing-develop | GET | `/api/dev/tasks/{id}/versions/{versionNo}` |
| processing-develop | GET | `/api/dev/udfs` |
| processing-develop | POST | `/api/dev/udfs` |
| processing-develop | DELETE | `/api/dev/udfs/{id}` |
| processing-develop | POST | `/api/dev/udfs/{id}/execute` |

## 跨产品调用

- DAM `/api/catalog/assets/**`：资产与字段对比

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
