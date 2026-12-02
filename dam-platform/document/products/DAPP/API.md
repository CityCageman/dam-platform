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

## 端点清单（2 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| app-market | GET | `/api/app-market/status` |
| app-studio | GET | `/api/app-studio/status` |

## 跨产品调用

- 无必需跨产品 API

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
