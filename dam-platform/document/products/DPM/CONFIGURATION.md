# DPM 数据中台管理 配置手册

## 1. 通用必填

| 变量 | 说明 | 必填 |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://host:5432/dam_platform` | 是 |
| `SPRING_DATASOURCE_USERNAME` | 数据库用户 | 是 |
| `SPRING_DATASOURCE_PASSWORD` | 数据库口令 | 是 |
| `SA_TOKEN_JWT_SECRET_KEY` | JWT 签名密钥，所有服务一致 | 是 |
| `DAM_SECURITY_CRYPTO_SECRET` | 凭据加密密钥，不得使用默认值 | 是 |
| `DAM_CREDENTIAL_SECRET` | 凭据加密密钥，至少 32 字符 | 是 |
| `DAM_CORS_ORIGINS` | 正式前端 Origin | 是 |
| `SERVER_ADDRESS` | 默认 `127.0.0.1`；分布式部署时按网络方案调整 | 否 |

## 2. 本产品服务

| 服务 | 端口 | 作用 |
|---|---:|---|
| platform-portal | 8091 | 数据中台管理服务 |
| platform-system | 8104 | 数据中台管理服务 |
| platform-task-center | 8099 | 数据中台管理服务 |
| platform-scheduler | 8096 | 数据中台管理服务 |
| platform-operations | 8088 | 数据中台管理服务 |
| platform-observability | 8110 | 数据中台管理服务 |

## 3. 运行时依赖

必需：DAM  
可选：无

相关 URL：

```text
DAM_ASSET_CATALOG_URL=http://127.0.0.1:8092
DAM_OPERATIONS_URL=http://127.0.0.1:8088
DAM_TASK_CENTER_URL=http://127.0.0.1:8099
DAM_QUALITY_URL=http://127.0.0.1:8085
DAM_LINEAGE_URL=http://127.0.0.1:8093
```

## 4. 安全配置

```text
SA_TOKEN_JWT_SECRET_KEY=<随机 32+ 字符>
DAM_SECURITY_CRYPTO_SECRET=<随机 32+ 字符>
DAM_CREDENTIAL_SECRET=<随机 32+ 字符>
DAM_CORS_ORIGINS=https://<正式域名>
```

禁止：

```text
默认密钥
演示口令
localhost CORS
业务端口对公网开放
```

## 5. 功能配置

```text
Nacos 可选：
  SPRING_CLOUD_NACOS_DISCOVERY_ENABLED
  SPRING_CLOUD_NACOS_CONFIG_ENABLED
  NACOS_SERVER_ADDR

上传：
  spring.servlet.multipart.max-file-size=10MB
  spring.servlet.multipart.max-request-size=12MB
```

## 6. 数据库配置

```text
实例：dam_platform
schema：dam_dpm, dam_obs
身份表：dam_dpm
```

## 7. 配置验收

- [ ] 密钥不是示例值
- [ ] CORS 只包含正式域名
- [ ] 数据库连接使用独立账号
- [ ] 业务端口只在内网
- [ ] 产品健康检查 UP
