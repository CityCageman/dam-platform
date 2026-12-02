# BASE 平台底座 配置手册

| 变量 | 说明 |
|---|---|
| `SA_TOKEN_JWT_SECRET_KEY` | 所有服务一致的 JWT 密钥，至少 32 字符 |
| `DAM_SECURITY_CRYPTO_SECRET` | 凭据加密密钥，不能使用默认值 |
| `DAM_CREDENTIAL_SECRET` | 凭据加密密钥，至少 32 字符 |
| `DAM_CORS_ORIGINS` | 正式前端 Origin |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://host:5432/dam_base` |
| `SPRING_DATASOURCE_USERNAME` | 数据库用户 |
| `SPRING_DATASOURCE_PASSWORD` | 数据库口令 |
| `DAM_AUTH_INTROSPECT_URL` | 默认 `http://127.0.0.1:8081/api/auth/introspect` |
| `SERVER_ADDRESS` | gateway 默认对外；auth 默认 127.0.0.1 |

## 安全要求

```text
禁止默认密钥
禁止 localhost CORS
业务服务端口只在内网
网关是唯一公网入口
```
