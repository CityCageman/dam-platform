# DSP API 契约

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

- `/api/data-service/**`
- `/open-api/**`

## 端点清单（30 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| service-api | GET | `/api/data-service/api-keys` |
| service-api | POST | `/api/data-service/api-keys` |
| service-api | POST | `/api/data-service/api-keys/{id}/revoke` |
| service-api | GET | `/api/data-service/apis` |
| service-api | POST | `/api/data-service/apis` |
| service-api | GET | `/api/data-service/apis/{apiId}/quota` |
| service-api | PUT | `/api/data-service/apis/{apiId}/quota` |
| service-api | POST | `/api/data-service/apis/{apiId}/quota/consume` |
| service-api | GET | `/api/data-service/apis/{apiId}/versions` |
| service-api | POST | `/api/data-service/apis/{apiId}/versions` |
| service-api | POST | `/api/data-service/apis/{apiId}/versions/{versionId}/deprecate` |
| service-api | GET | `/api/data-service/apis/{apiId}/versions/{versionId}/diff/{otherVersionId}` |
| service-api | POST | `/api/data-service/apis/{apiId}/versions/{versionId}/publish` |
| service-api | DELETE | `/api/data-service/apis/{id}` |
| service-api | GET | `/api/data-service/apis/{id}` |
| service-api | PUT | `/api/data-service/apis/{id}` |
| service-api | POST | `/api/data-service/apis/{id}/execute` |
| service-api | GET | `/api/data-service/apis/{id}/execute/schema` |
| service-api | POST | `/api/data-service/apis/{id}/offline` |
| service-api | POST | `/api/data-service/apis/{id}/publish` |
| service-api | GET | `/api/data-service/apis/{id}/subscriptions` |
| service-api | POST | `/api/data-service/apis/{id}/subscriptions` |
| service-api | GET | `/api/data-service/sdk` |
| service-api | GET | `/api/data-service/sdk/java` |
| service-api | GET | `/api/data-service/sdk/javascript` |
| service-api | GET | `/api/data-service/status` |
| service-api | GET | `/api/data-service/subscriptions` |
| service-api | POST | `/api/data-service/subscriptions/{id}/status` |
| service-api | POST | `/open-api/v1/{apiCode}` |
| service-api | GET | `/open-api/v1/{apiCode}/schema` |

## 跨产品调用

- 无必需跨产品 API

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
