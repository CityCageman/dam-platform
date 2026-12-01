# 安全漏洞梳理报告

> 版本：1.0  
> 审计方式：静态代码审计 + 当前本地运行验证  
> 范围：`codebase/backend`、`codebase/frontend`、`deploy`、`products`  
> 说明：本文是代码审计，不是渗透测试，也未执行依赖 CVE 扫描。

---

## 一、总体结论

当前系统已经具备：

```text
网关 JWT 校验
BCrypt 密码哈希
RSA 传输加密
报表 SQL 只读限制
部分凭据 AES-GCM 加密
CORS 白名单
无 v-html 注入点
无 Actuator 暴露
```

但仍存在高风险问题，最需要先处理的是：

```text
1. 微服务端口可直接绕过网关访问
2. 默认密钥和演示口令可直接用于生产
3. 登录无失败次数限制
4. JWT 无状态退出不失效
5. 任意登录用户可配置 JDBC 数据源，存在 SSRF/内网访问风险
6. 凭据加密使用 AES-ECB 和默认密钥
```

---

## 二、风险总表

| ID | 等级 | 漏洞 | 主要位置 |
|---|---|---|---|
| SEC-01 | 严重 | 微服务端口绕过网关鉴权 | 所有产品服务 |
| SEC-02 | 高 | 默认密钥可预测 | `CryptoService`、`CredentialCipher` |
| SEC-03 | 高 | 登录无速率限制/锁定 | `AuthService` |
| SEC-04 | 高 | 无状态 JWT 退出不失效 | `SaTokenConfig`、`AuthService` |
| SEC-05 | 高 | 任意登录用户可配置 JDBC 数据源 | `DataAccessController`、catalog discovery |
| SEC-06 | 高 | 演示管理员口令进入前端和部署文档 | `Login.vue`、deploy docs |
| SEC-07 | 中高 | AES-ECB 存储凭据 | `CryptoService`、`AccessCryptoService` |
| SEC-08 | 中高 | 文件导入无大小/类型/行数限制 | `ImportService` |
| SEC-09 | 中 | CORS 允许本地开发源 | `platform-gateway` |
| SEC-10 | 中 | Nginx 缺少安全响应头 | `deploy/nginx.conf` |
| SEC-11 | 中 | 报表/DAG SQL 仅黑名单校验，存在资源消耗风险 | `ReportService`、`ScheduleDagValidator` |
| SEC-12 | 中 | 部分异常信息可能泄露 SQL/内部信息 | `ReportService` 等 |
| SEC-13 | 中 | 登录密码 RSA 解密失败后回退明文 | `AuthService.CryptoService` |
| SEC-14 | 低 | 数据源/JDBC URL 缺少出站白名单 | 数据接入、扫描 |
| SEC-15 | 低 | 共享管理员角色范围过宽 | `AuthSupport` |

---

## 三、漏洞详情

## SEC-01 微服务端口绕过网关鉴权

### 等级

**严重**

### 证据

网关校验：

```java
// platform-gateway/.../SaTokenConfig.java
.addInclude("/**")
.addExclude("/api/auth/login", "/api/auth/public-key", "/favicon.ico")
.setAuth(obj -> SaRouter.match("/api/**", r -> StpUtil.checkLogin()))
```

但大量业务 Controller 没有服务内鉴权，例如：

```java
// asset-catalog/.../CatalogController.java
@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    // 没有 StpUtil.checkLogin()
```

本地运行验证中，直接访问：

```text
http://127.0.0.1:8092/api/catalog/assets/search
```

在未携带 token 的情况下返回了 `200` 和资产数据。

### 影响

只要攻击者能访问服务端口，就可以绕过：

```text
platform-gateway
JWT 校验
角色校验
```

直接读写业务接口。

产品包默认启动的服务监听所有网卡，端口包括：

```text
8092、8106、8084-8093、8095、8097、8103、8104、8107、8108 等
```

如果服务器安全组或防火墙没有限制，这些端口在局域网内可直接访问。

### 修复

优先级最高，建议同时做：

```text
1. 生产环境只暴露 gateway 端口，业务端口绑定 127.0.0.1 或内网网段
2. Docker/systemd 网络策略限制只允许 gateway 访问
3. 在每个服务增加内部签名头校验，或统一 Spring Security 过滤器
4. 禁止业务端口进入公网/办公网
```

不能只依赖“网关会校验”。

---

## SEC-02 默认密钥可预测

### 等级

**高**

### 证据

```java
// platform-common/.../crypto/CryptoService.java
public CryptoService(
    @Value("${dam.security.crypto.secret:dam-platform-crypto-secret-2026}") String secret)
```

```java
// platform-common/.../security/CredentialCipher.java
@Value("${dam.security.credential-secret:${DAM_CREDENTIAL_SECRET:dam-dev-credential-secret-change-me}}")
```

部署示例也保留：

```text
DAM_SECURITY_CRYPTO_SECRET=dam-platform-crypto-secret-2026
DAM_CREDENTIAL_SECRET=ChangeMe_Credential_Secret_At_Least_32_Chars
```

### 影响

如果生产未显式设置：

```text
数据源密码
第三方凭据
部分加密字段
```

可以使用公开默认密钥解密。

### 修复

```text
1. 删除代码中的默认 fallback
2. 启动时如果密钥缺失或等于示例值，直接失败
3. 每个环境使用独立密钥
4. 凭据密钥轮换方案
```

---

## SEC-03 登录无速率限制/账号锁定

### 等级

**高**

### 证据

`AuthController.login` 直接调用 `AuthService.login`：

```java
@PostMapping("/login")
public Result<Map<String, Object>> login(@RequestBody LoginRequest req) {
    return authService.login(req);
}
```

`AuthService` 没有：

```text
失败次数记录
IP 限流
账号锁定
验证码
延迟
```

### 影响

可对 `admin`、`governor` 等账号进行在线密码爆破。

### 修复

```text
1. 按 IP + 用户名双维度限流
2. 连续失败 N 次锁定/延迟
3. 管理账号强制强密码
4. 高风险环境增加验证码/MFA
5. 记录登录审计日志
```

---

## SEC-04 无状态 JWT 退出不失效

### 等级

**高**

### 证据

```java
// platform-common/.../config/SaTokenConfig.java
/**
 * Stateless 模式下 logout 不会立即使已签发 token 失效（无状态），token 到期自然失效；
 */
return new StpLogicJwtForStateless();
```

```java
// AuthService.logout
public Result<Void> logout() {
    StpUtil.logout();
    return Result.success();
}
```

JWT 有效期：

```yaml
sa-token:
  timeout: 86400
```

### 影响

用户点击退出后，旧 token 在最长 24 小时内仍然有效。

如果 token 被 XSS、日志、代理或本地存储窃取，退出不能止损。

### 修复

```text
1. 缩短 access token 有效期
2. 增加 refresh token / 黑名单
3. 重要操作要求二次校验
4. 前端 token 改为 HttpOnly Cookie 时同步做 CSRF 防护
```

---

## SEC-05 任意登录用户可配置 JDBC 数据源

### 等级

**高**

### 证据

`DataAccessController` 只校验登录：

```java
private static void requireLogin() {
    StpUtil.checkLogin();
}
```

新增数据源和连接测试接口允许传入：

```text
jdbcUrl
username
password
```

`CatalogController` 的数据源扫描/连接测试也没有看到管理员角色校验。

### 影响

已登录的普通用户可以让服务端连接：

```text
内网数据库
云元数据地址
任意可达 JDBC 服务
```

形成 SSRF/内网探测/凭据滥用。

### 修复

```text
1. 数据源配置只允许管理员
2. JDBC 主机/端口白名单
3. 禁止内网元数据地址、回环地址、169.254 等
4. 连接测试与保存分离审计
5. 服务端出站网络策略
```

---

## SEC-06 演示管理员口令进入前端和部署文档

### 等级

**高**

### 证据

登录页默认值：

```ts
const form = reactive({ username: 'admin', password: 'Dam@2026' })
```

演示账号列表也展示：

```text
admin / Dam@2026
governor / Dam@2026
data_ops / Dam@2026
```

部署文档中保留：

```text
登录页会显示并默认填充 admin/admin123 等
```

### 影响

若生产直接使用产品包，攻击者可以尝试默认账号。

### 修复

```text
1. 生产构建移除 demo 账号和默认填充
2. 首次启动强制设置管理员密码
3. 部署后立即禁用/修改演示账号
4. 前端不返回任何默认密码提示
```

---

## SEC-07 AES-ECB 存储凭据

### 等级

**中高**

### 证据

```java
private static final String AES_TRANSFORMATION = "AES/ECB/PKCS5Padding";
```

`AccessCryptoService` 也使用同类 AES 模式。

### 影响

ECB 模式：

```text
相同明文得到相同密文
无随机 IV
可进行块重放/模式分析
```

结合默认密钥，风险更高。

### 修复

```text
1. 使用 AES-GCM（已有 CredentialCipher 可复用）
2. 每条密文随机 nonce/IV
3. 密钥由 KMS/Secret Manager 管理
4. 旧 ECB 数据做迁移
```

---

## SEC-08 文件导入无明确限制

### 等级

**中高**

### 证据

`ImportService` 直接读取：

```java
BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))
Workbook workbook = new XSSFWorkbook(file.getInputStream())
```

没有：

```text
文件大小限制
扩展名/MIME 白名单
最大行数
最大字段数
解压后大小限制
```

### 影响

```text
大文件 DoS
Excel 压缩炸弹
超长行/字段耗尽内存
```

Spring Boot 默认 multipart 限制只能部分缓解，不能替代业务限制。

### 修复

```text
1. 明确 max-file-size / max-request-size
2. 只允许 .csv/.xlsx/.xls
3. 限制行数、列数、单元格长度
4. POI ZipSecureFile 设置
5. 上传文件不落盘、不执行
```

---

## SEC-09 CORS 允许本地开发源

### 等级

**中**

### 证据

```yaml
allowedOriginPatterns:
  - ${DAM_CORS_ORIGINS:http://localhost:5173}
  - http://127.0.0.1:3000
  - http://localhost:3000
```

### 影响

生产如果未覆盖 `DAM_CORS_ORIGINS`，仍允许本地开发地址。

### 修复

```text
生产只配置正式域名
不允许 localhost/127.0.0.1
```

---

## SEC-10 Nginx 缺少安全响应头

### 等级

**中**

### 证据

`deploy/nginx.conf` 和 `nginx.frontend.template` 只配置缓存，没有：

```text
Strict-Transport-Security
Content-Security-Policy
X-Content-Type-Options
X-Frame-Options
Referrer-Policy
Permissions-Policy
```

### 影响

```text
点击劫持
MIME 嗅探
XSS 缓解不足
```

### 修复

增加安全响应头，并配合 HTTPS。

---

## SEC-11 报表/DAG SQL 黑名单的剩余风险

### 等级

**中**

### 证据

`ReportService`：

```text
SAFE_SQL_PATTERN 只允许 SELECT/WITH
DANGEROUS_SQL_PATTERN 禁止写关键字
连接 setReadOnly(true)
QueryTimeout 60
MaxRows 500
```

`ScheduleDagValidator` 也限制 SELECT/WITH、单语句、只读事务。

这是正向设计，但仍存在：

```text
SELECT pg_sleep(...) 资源消耗
大表扫描
函数调用副作用
数据库连接耗尽
```

### 修复

```text
1. 只允许只读数据库账号
2. 语句级超时/资源组
3. 查询白名单视图
4. 禁止系统函数/扩展函数
5. 限制单用户并发查询
```

---

## SEC-12 异常信息泄露

### 等级

**中**

### 证据

报表执行异常直接拼接：

```java
throw new BusinessException("SQL 执行失败: " + e.getMessage());
```

其他服务也有类似 `e.getMessage()` 返回前端。

### 影响

可能泄露：

```text
表名
SQL 片段
数据库版本
连接地址
```

### 修复

```text
客户端只返回通用错误码
详细异常只写服务端日志
日志脱敏
```

---

## SEC-13 RSA 解密失败回退明文

### 等级

**中**

### 证据

```java
catch (Exception e) {
    log.warn("RSA 解密失败(可能为明文直传): {}", e.getMessage());
    return encrypted;
}
```

### 影响

服务端允许明文密码直传，前提是攻击者能观察传输层或前端改写请求。

在 HTTPS 正确启用时风险降低；在 HTTP 内网部署时风险升高。

### 修复

```text
1. 生产强制 HTTPS
2. 禁止明文密码路径
3. 登录接口只接受 RSA 密文
```

---

## SEC-14 数据源/JDBC URL 出站白名单缺失

### 等级

**低到中**

### 证据

数据接入、资产扫描、DAG 节点都允许配置 JDBC URL。

部分代码只限制 PostgreSQL 类型，没有限制目标网络。

### 影响

```text
内网横向访问
连接探测
数据库凭据滥用
```

### 修复

```text
服务端出站防火墙
JDBC host allowlist
禁止 loopback/link-local/metadata
```

---

## SEC-15 管理角色范围偏宽

### 等级

**低到中**

### 证据

```java
ADMIN_ROLE_CODES = Set.of("super_admin", "admin", "governor");
```

`governor` 拥有系统配置管理权限。

### 影响

数据管家可能拥有超出职责的用户/角色管理权限。

### 修复

```text
按权限点拆分：
user:manage
role:manage
menu:manage
config:manage
```

---

## 四、已有正向控制

这些不是漏洞，但应保留并加强：

```text
网关统一 JWT 校验
登录接口白名单
BCrypt 密码哈希
RSA 传输加密
报表 SQL 只读事务 + 超时 + 行数上限
DAG SQL 只读事务 + 单语句校验
无 v-html 使用
无 Actuator 暴露
CORS 不是通配 *
```

---

## 五、修复优先级

### P0，立即处理

```text
SEC-01 业务端口绕过网关
SEC-02 默认密钥
SEC-06 演示管理员口令
```

### P1，本轮发布前

```text
SEC-03 登录限流
SEC-04 JWT 退出失效
SEC-05 JDBC 数据源权限
SEC-07 AES-ECB
```

### P2，下一轮

```text
SEC-08 上传限制
SEC-09 CORS 生产收敛
SEC-10 Nginx 安全头
SEC-11 SQL 资源限制
SEC-12 异常脱敏
SEC-13 禁明文密码
```

### P3，持续治理

```text
SEC-14 出站白名单
SEC-15 权限点拆分
依赖 CVE 扫描
密钥轮换
安全审计日志
```

---

## 六、建议的验收标准

```text
1. 业务端口从外部不可直接访问
2. 默认 secret/口令缺失时启动失败
3. 登录失败 5 次触发限流/锁定
4. 退出后旧 token 在服务端失效
5. 只有管理员可新增/测试 JDBC 数据源
6. 凭据使用 AES-GCM 且密钥不在代码中
7. 上传限制明确且可验证
8. 生产 CORS 只允许正式域名
9. Nginx 返回完整安全响应头
10. 错误响应不包含 SQL/堆栈/数据库地址
```

---

## 七、审计限制

本次没有执行：

```text
自动化 SAST/DAST
依赖 CVE 扫描
真实渗透测试
生产网络边界测试
```

因此本报告是“代码和当前本地运行层面的已知风险”，不能替代正式安全测评。
