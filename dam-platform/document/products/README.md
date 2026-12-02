# 产品文档中心

本目录按产品提供四类文档：

```text
PRODUCT_DESIGN.md   产品设计/PRD/验收
API.md              API 契约与端点清单
openapi.yaml        OpenAPI 3.0 骨架
DEPLOYMENT.md       独立部署 runbook
CONFIGURATION.md    配置手册
```

| 产品 | 目录 | 服务 | 数据库 |
|---|---|---|---|
| DAM 数据资产与主数据 | `DAM` | asset-catalog, asset-mdm | `dam_asset` |
| DPM 数据中台管理 | `DPM` | platform-portal, platform-system, platform-task-center, platform-scheduler, platform-operations | `dam_platform` |
| DAP 数据接入 | `DAP` | access-integration | `dam_access` |
| DGP 数据治理 | `DGP` | governance-standard, governance-quality, governance-security, governance-lifecycle, governance-lineage | `dam_governance` |
| DPP 数据处理 | `DPP` | processing-develop, processing-model | `dam_processing` |
| DSP 数据服务 | `DSP` | service-api | `dam_service` |
| DAN 数据分析 | `DAN` | analytics-metric, analytics-report | `dam_analytics` |
| DAPP 数据应用 | `DAPP` | app-studio, app-market | `dam_app` |
| BASE 平台底座 | `BASE` | platform-gateway, platform-auth | `dam_base` |

> 这些文档基于当前仓库代码和 `product.yaml` 生成；部署前仍需按实际环境填写密钥、域名和数据库口令。
