# DAP API 契约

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

- `/api/integration/**`
- `/api/access/**`

## 端点清单（35 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| access-integration | GET | `/api/access/data-source-types` |
| access-integration | GET | `/api/access/data-sources` |
| access-integration | POST | `/api/access/data-sources` |
| access-integration | PUT | `/api/access/data-sources` |
| access-integration | POST | `/api/access/data-sources/test-connection` |
| access-integration | DELETE | `/api/access/data-sources/{id}` |
| access-integration | GET | `/api/access/data-sources/{id}` |
| access-integration | PUT | `/api/access/data-sources/{id}` |
| access-integration | GET | `/api/access/public-key` |
| access-integration | GET | `/api/integration/cdc/subscriptions` |
| access-integration | POST | `/api/integration/cdc/subscriptions` |
| access-integration | POST | `/api/integration/cdc/subscriptions/{id}/status` |
| access-integration | GET | `/api/integration/checkpoints` |
| access-integration | GET | `/api/integration/connectors` |
| access-integration | GET | `/api/integration/jobs` |
| access-integration | POST | `/api/integration/jobs` |
| access-integration | DELETE | `/api/integration/jobs/{id}` |
| access-integration | GET | `/api/integration/jobs/{id}` |
| access-integration | PUT | `/api/integration/jobs/{id}` |
| access-integration | POST | `/api/integration/jobs/{id}/preview` |
| access-integration | GET | `/api/integration/jobs/{id}/runs` |
| access-integration | POST | `/api/integration/jobs/{id}/status` |
| access-integration | POST | `/api/integration/jobs/{id}/test-connection` |
| access-integration | POST | `/api/integration/jobs/{id}/trigger` |
| access-integration | GET | `/api/integration/jobs/{jobId}/checkpoint` |
| access-integration | PUT | `/api/integration/jobs/{jobId}/checkpoint` |
| access-integration | GET | `/api/integration/jobs/{jobId}/validations` |
| access-integration | POST | `/api/integration/jobs/{jobId}/validations` |
| access-integration | GET | `/api/integration/messages` |
| access-integration | POST | `/api/integration/messages` |
| access-integration | POST | `/api/integration/messages/{id}/status` |
| access-integration | GET | `/api/integration/runs/{runId}` |
| access-integration | POST | `/api/integration/runs/{runId}/retry` |
| access-integration | GET | `/api/integration/status` |
| access-integration | POST | `/api/integration/validations/{id}/status` |

## 跨产品调用

- 无必需跨产品 API

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
