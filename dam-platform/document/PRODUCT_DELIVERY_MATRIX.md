# 产品独立交付矩阵

- 产品文档中心：`document/products/README.md`
- 总体架构：`document/PRODUCT_ARCHITECTURE_FULL.md`

> 版本：1.0.0  
> 依据：`products/*/product.yaml`、`products/build-product.sh`、`products/build-delivery.sh`

## 1. 交付模式

```text
standalone：产品包含自己的服务 + platform-auth + platform-gateway
suite：主产品包 + 递归依赖产品包，作为一个交付套件
```

所有产品包都包含：

```text
docs/
jars/
frontend/
frontend-src/
db/bootstrap.sql
deploy/gateway-routes.yaml
systemd/
bin/
```

## 2. 产品矩阵

| 产品 | 交付模式 | 依赖产品 | 独立包 | 交付套件 |
|---|---|---|---|---|
| DAM 数据资产（含 MDM/STO） | standalone | 无 | `products/asset/dist/DAM-1.0.0.tar.gz` | 不需要 |
| DPM 数据中台管理 | suite | DAM | `products/platform/dist/DPM-1.0.0.tar.gz` | `DPM-suite-1.0.0.tar.gz` |
| DAP 数据接入 | standalone | 无 | `products/access/dist/DAP-1.0.0.tar.gz` | 不需要 |
| DGP 数据治理 | suite | DAM、DPM | `products/governance/dist/DGP-1.0.0.tar.gz` | `DGP-suite-1.0.0.tar.gz` |
| DPP 数据处理（MDL/DEV） | suite | DAM | `products/processing/dist/DPP-1.0.0.tar.gz` | `DPP-suite-1.0.0.tar.gz` |
| DSP 数据服务 | standalone | 无 | `products/service/dist/DSP-1.0.0.tar.gz` | 不需要 |
| DAN 数据分析 | suite | DAM | `products/analytics/dist/DAN-1.0.0.tar.gz` | `DAN-suite-1.0.0.tar.gz` |
| DAPP 数据应用 | standalone | 无 | `products/app/dist/DAPP-1.0.0.tar.gz` | 不需要 |
| BASE 平台基础运行时（非产品） | standalone | 无 | `products/base/dist/BASE-1.0.0.tar.gz` | 不需要 |

## 3. 依赖套件内容

```text
DPM suite = DPM + DAM
DPP suite = DPP + DAM
DAN suite = DAN + DAM
DGP suite = DGP + DAM + DPM
```

套件位于：

```text
products/platform/dist/DPM-suite-1.0.0.tar.gz
products/processing/dist/DPP-suite-1.0.0.tar.gz
products/analytics/dist/DAN-suite-1.0.0.tar.gz
products/governance/dist/DGP-suite-1.0.0.tar.gz
```

套件内的每个包仍然使用独立数据库实例。

## 4. 安装顺序

```text
DPM：DAM -> DPM
DPP：DAM -> DPP
DAN：DAM -> DAN
DGP：DAM -> DPM -> DGP
```

## 5. 独立部署命令

```bash
# 主产品包
tar -xzf DAM-1.0.0.tar.gz
sudo ./1.0.0/bin/install-product.sh /opt/dam-products/asset

# 依赖产品包与主产品包分别安装
# 套件解压后 packages/ 内按顺序安装
```

## 6. 端口与网关

每个 standalone 包包含 gateway/auth，默认：

```text
gateway 8080
auth    8081
```

同一台机器部署多个 standalone 包会发生端口冲突。生产选择：

```text
方案 A：每个产品独立主机/容器
方案 B：共享 BASE 网关和认证，产品使用 STANDALONE=0 构建
```

套件是交付单元，不等于“所有包可以装在同一台机器且只启动一个网关”。

## 7. 跨产品连接

依赖产品部署在不同主机时，必须显式设置：

```text
DAM_ROUTE_AUTH
DAM_ROUTE_CATALOG
DAM_ROUTE_MDM
DAM_ROUTE_OPERATIONS
DAM_ROUTE_TASK_CENTER
DAM_ROUTE_QUALITY
DAM_ROUTE_LINEAGE
DAM_ASSET_CATALOG_URL
DAM_OPERATIONS_URL
DAM_TASK_CENTER_URL
```

产品包启动脚本只直连**本包内服务**；跨包路由需要使用环境变量覆盖。

## 8. 当前验证

已完成：

```text
8 个产品 standalone 包 + BASE 基础运行时构建成功
8 个产品 + BASE 基础运行时的 docs 打入包
bootstrap.sql 包含 sys_token_revocation
DAM 包实际解压安装
DAM 包内 auth/asset-catalog/gateway 可启动
gateway /api/auth/public-key 200
未登录 /api/catalog 返回 401
```

未完成：

```text
8 个产品全部在真实 Linux 主机安装启动
跨主机 suite 部署
DAPP/MDM 完整业务验收
```

## 9. 独立交付结论

```text
每个产品有独立包：是
每个产品有独立数据库：是
每个产品有文档：基础版是
依赖产品有交付套件：是
所有产品在单机同时启动：否，需要共享 BASE 或分主机
所有产品业务完整：否，DAPP/MDM 仍是骨架
```
