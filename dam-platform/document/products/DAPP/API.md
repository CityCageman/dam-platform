# DAPP API 契约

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

- `/api/app-studio/**`
- `/api/app-market/**`

## 端点清单（37 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| app-market | GET | `/api/app-market/bills` |
| app-market | POST | `/api/app-market/bills/generate` |
| app-market | GET | `/api/app-market/bills/reconciliation` |
| app-market | POST | `/api/app-market/bills/{id}/invoice` |
| app-market | POST | `/api/app-market/bills/{id}/pay` |
| app-market | POST | `/api/app-market/bills/{id}/pay-intent` |
| app-market | POST | `/api/app-market/bills/{id}/refund` |
| app-market | GET | `/api/app-market/invoices` |
| app-market | GET | `/api/app-market/metering` |
| app-market | POST | `/api/app-market/metering` |
| app-market | GET | `/api/app-market/overview` |
| app-market | POST | `/api/app-market/payments/callback` |
| app-market | DELETE | `/api/app-market/payments/nonces` |
| app-market | GET | `/api/app-market/products` |
| app-market | POST | `/api/app-market/products` |
| app-market | DELETE | `/api/app-market/products/{id}` |
| app-market | PUT | `/api/app-market/products/{id}` |
| app-market | POST | `/api/app-market/products/{id}/offline` |
| app-market | POST | `/api/app-market/products/{id}/publish` |
| app-market | GET | `/api/app-market/ratings` |
| app-market | POST | `/api/app-market/ratings` |
| app-market | GET | `/api/app-market/refunds` |
| app-market | GET | `/api/app-market/status` |
| app-market | GET | `/api/app-market/subscriptions` |
| app-market | POST | `/api/app-market/subscriptions` |
| app-market | POST | `/api/app-market/subscriptions/{id}/approve` |
| app-market | POST | `/api/app-market/subscriptions/{id}/reject` |
| app-studio | GET | `/api/app-studio/apps` |
| app-studio | POST | `/api/app-studio/apps` |
| app-studio | DELETE | `/api/app-studio/apps/{id}` |
| app-studio | PUT | `/api/app-studio/apps/{id}` |
| app-studio | POST | `/api/app-studio/apps/{id}/offline` |
| app-studio | POST | `/api/app-studio/apps/{id}/publish` |
| app-studio | GET | `/api/app-studio/apps/{id}/versions` |
| app-studio | POST | `/api/app-studio/apps/{id}/versions/{versionId}/rollback` |
| app-studio | GET | `/api/app-studio/overview` |
| app-studio | GET | `/api/app-studio/status` |

## 跨产品调用

- 无必需跨产品 API

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
