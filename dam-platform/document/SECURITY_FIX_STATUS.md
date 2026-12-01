# 安全修复状态

对应报告：`SECURITY_AUDIT.md`

| ID | 状态 | 修复内容 |
|---|---|---|
| SEC-01 | 已缓解 | 业务服务默认绑定 `127.0.0.1`，已实测监听 127.0.0.1；仍建议防火墙只放行 gateway |
| SEC-02 | 已修复 | 删除默认 AES/凭据密钥；缺失或使用示例值启动失败 |
| SEC-03 | 已修复 | 同一用户名 10 分钟内 5 次失败，锁定 15 分钟，返回 429 |
| SEC-04 | 已修复 | JWT 15 分钟；退出写入 `dam_dpm.sys_token_revocation`，网关每请求走认证 introspection，多实例共享 |
| SEC-05 | 已缓解 | 数据源写操作仅管理员；JDBC 元数据/回环地址已拦截，内网白名单需网络侧配合 |
| SEC-06 | 已修复 | 前端移除默认演示账号和默认密码填充 |
| SEC-07 | 已修复 | 凭据改用 AES-GCM 随机 IV，保留旧 AES-ECB 解密兼容 |
| SEC-08 | 已修复 | 上传限制 10MB、只允许 CSV/XLS/XLSX、最多 10000 行 |
| SEC-09 | 已修复 | 网关默认不再允许 localhost 开发源，必须显式配置正式 Origin |
| SEC-10 | 已修复 | Nginx 增加 CSP、X-Frame-Options、nosniff 等安全头 |
| SEC-11 | 已缓解 | 只读事务/超时/行数/单语句限制；数据库资源组仍建议部署侧配置 |
| SEC-12 | 已修复 | 全局异常处理器对 SQL/JDBC/表结构细节统一脱敏；报表错误已通用化 |
| SEC-13 | 已修复 | 认证服务 RSA 解密失败不再回退明文 |
| SEC-14 | 已缓解 | JDBC 元数据/回环地址已拦截；内网 host allowlist 仍需网络侧配置 |
| SEC-15 | 已修复 | 管理角色收窄为 super_admin/admin，移除 governor |

## 运行验证

```text
缺少 DAM_SECURITY_CRYPTO_SECRET：启动失败
连续错误登录第 6 次：返回 429
mvn clean package：BUILD SUCCESS
```

## 仍建议的生产动作

```text
1. 防火墙只开放 gateway 端口
2. 数据库只允许产品服务网段
3. 显式配置 DAM_SECURITY_CRYPTO_SECRET / DAM_CREDENTIAL_SECRET
4. 显式配置 DAM_CORS_ORIGINS 为正式域名
5. 禁止演示账号进入生产
6. 增加数据库只读账号、资源组和审计
```
