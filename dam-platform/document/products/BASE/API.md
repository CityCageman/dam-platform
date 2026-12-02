# BASE API 契约

Base URL：`http://gateway:8080`

## 认证

```http
POST /api/auth/login
GET  /api/auth/public-key
GET  /api/auth/introspect
POST /api/auth/logout
GET  /api/auth/me
```

## 管理

```text
/api/auth/users/**
/api/auth/roles/**
/api/auth/menus
```

## 统一响应

```json
{"code":200,"message":"success","data":{}}
```

## 鉴权

除 `/api/auth/login`、`/api/auth/public-key` 外，网关要求请求头：

```http
token: <JWT>
```

> 详细产品路由见 `document/products/<CODE>/API.md`。
