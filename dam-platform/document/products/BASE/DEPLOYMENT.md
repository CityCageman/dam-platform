# BASE 平台底座 部署手册

## 端口

| 服务 | 端口 |
|---|---:|
| platform-gateway | 8080 |
| platform-auth | 8081 |

## 数据库

```text
dam_base
  dam_dpm
```

## 构建

```bash
bash products/build-product.sh BASE 1.0.0
```

## 安装

```bash
tar -xzf BASE-1.0.0.tar.gz
cd 1.0.0
sudo ./bin/install-product.sh /opt/dam-products/base
```

## 启动

```bash
./bin/start.sh
./bin/health.sh
```

## 必需配置

```text
SA_TOKEN_JWT_SECRET_KEY
DAM_SECURITY_CRYPTO_SECRET
DAM_CREDENTIAL_SECRET
DAM_CORS_ORIGINS
SPRING_DATASOURCE_URL
```

## 验证

```bash
curl http://127.0.0.1:8080/api/auth/public-key
```
