# DPM 数据中台管理 部署手册

## 1. 前置条件

```text
Linux x86_64
JDK 21
PostgreSQL 14+
Nginx（前端托管/反向代理）
```

## 2. 端口

| 服务 | 端口 |
|---|---:|
| platform-portal | 8091 |
| platform-system | 8104 |
| platform-task-center | 8099 |
| platform-scheduler | 8096 |
| platform-operations | 8088 |
| platform-observability | 8110 |
| gateway（standalone 包含） | 8080 |
| auth（standalone 包含） | 8081 |

生产只对公网开放 gateway/Nginx，业务端口绑定内网或 127.0.0.1。

## 3. 数据库

```text
数据库实例：dam_platform
schema：dam_dpm, dam_obs
```

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:5432/dam_platform'
export SPRING_DATASOURCE_USERNAME=dam
export SPRING_DATASOURCE_PASSWORD='<强口令>'
```

## 4. 构建

```bash
bash products/build-product.sh DPM 1.0.0
```

默认 standalone，包含本产品服务、platform-auth、platform-gateway、前端、数据库 bootstrap。

## 5. 解压安装

```bash
tar -xzf DPM-1.0.0.tar.gz
cd 1.0.0
sudo ./bin/install-product.sh /opt/dam-products/platform
```

## 6. 初始化数据库

```bash
sudo -u postgres createdb dam_platform
export SPRING_DATASOURCE_URL='jdbc:postgresql://127.0.0.1:5432/dam_platform'
export SPRING_DATASOURCE_USERNAME=dam
export SPRING_DATASOURCE_PASSWORD='<强口令>'
./bin/bootstrap-db.sh
```

首次管理员必须单独初始化，不能使用演示账号。

## 7. 启动与健康检查

```bash
./bin/start.sh
./bin/health.sh
```

## 8. 前端

```bash
./bin/serve-frontend.sh
```

或 Nginx：

```nginx
location / {
    root /opt/dam-products/platform/current/frontend;
    try_files $uri $uri/ /index.html;
}
location /api/ {
    proxy_pass http://127.0.0.1:8080;
}
```

必须配置：

```text
DAM_CORS_ORIGINS=https://<正式域名>
```

## 9. systemd

```bash
sudo ./bin/install-systemd.sh
```

## 10. 升级/回滚/卸载

```bash
./bin/migrate.sh
./bin/rollback.sh
./bin/uninstall.sh
```

卸载不删除数据库；删除数据库需单独审批。

## 11. 验证清单

- [ ] `bin/health.sh` 全部 UP
- [ ] `GET /api/auth/public-key` 200
- [ ] 登录后访问 `/operations` 页面
- [ ] 未登录访问受保护 API 返回 401
- [ ] 业务端口不对公网开放
- [ ] 数据库仅包含 `dam_platform` 对应 schema + `dam_dpm`
