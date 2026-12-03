> 状态：已被 `PRODUCT_BOUNDARY_DRAFT_V0.2.md` 取代；保留作版本记录。

# 产品边界草案 v0.1（待确认）

> 目标：把 XMind 的 23 个模块、189 项能力落到明确的产品、服务、数据库、前端和交付边界。  
> 本版原则：**不新增产品编码**；STO、OBS 先作为现有产品内服务，保留未来独立拆分可能。

---

## 一、建议结论

```text
保留 8 个产品：
DAM、DPM、DAP、DGP、DPP、DSP、DAN、DAPP

保留 BASE：
platform-gateway、platform-auth

AI 继续作为横切能力：
ai-knowledge、ai-workbench、ai-model-gateway
```

### 两个关键决策

```text
STO 数据存储与计算 -> 归 DPP
OBS 可观测与告警 -> 归 DPM
```

### 23 个模块归属

| 模块 | 能力域 | 归属产品 | 归属服务 | 目标 schema | 前端入口 |
|---|---|---|---|---|---|
| DAM 数据资产管理 | 数据资产 | DAM | asset-catalog | `dam_dam` | `/catalog`、`/metadata` |
| MDM 主数据管理 | 数据资产 | DAM | asset-mdm | `dam_mdm`（新增） | `/mdm` |
| STD 数据标准 | 标准与模型 | DGP | governance-standard | `dam_dgp` | `/standard` |
| MDL 数据建模 | 标准与模型 | DPP | processing-model | `dam_dpp` | `/models` |
| INT 数据集成 | 数据工程 | DAP | access-integration | `dam_dap` | `/integration` |
| DEV 数据开发 | 数据工程 | DPP | processing-develop | `dam_dpp` | `/develop` |
| SCH 调度中心 | 数据工程 | DPM | platform-scheduler | `dam_dpm` | `/scheduler` |
| STO 数据存储与计算 | 数据工程 | DPP | processing-storage（新增） | `dam_sto`（新增） | `/storage` |
| DQ 数据质量 | 数据治理 | DGP | governance-quality | `dam_dgp` | `/quality` |
| LIN 数据血缘 | 数据治理 | DGP | governance-lineage | `dam_dgp` | `/lineage` |
| SEC 数据安全 | 数据治理 | DGP | governance-security | `dam_dgp` | `/security` |
| LIF 数据生命周期 | 数据治理 | DGP | governance-lifecycle | `dam_dgp` | `/lifecycle` |
| MET 指标中心 | 指标分析 | DAN | analytics-metric | `dam_dan` | `/metrics` |
| RPT 报表分析 | 指标分析 | DAN | analytics-report | `dam_dan` / `dam_dimension` | `/reports` |
| DS 数据服务 | 服务市场 | DSP | service-api | `dam_dsp` | `/data-service` |
| MKT 数据市场 | 服务市场 | DAPP | app-market | `dam_mkt`（新增） | `/app-market` |
| KNO 知识中心 | AI 与知识 | AI | ai-knowledge | `dam_ai` | `/knowledge` |
| AI AI 工作台 | AI 与知识 | AI | ai-workbench | `dam_ai` | `/agent` |
| MGW 模型网关 | AI 与知识 | AI | ai-model-gateway | 无业务库 | `/agent/models` |
| TC 任务中心 | 平台运维 | DPM | platform-task-center | `dam_dpm` | `/task-center` |
| OPS 运维中心 | 平台运维 | DPM | platform-operations | `dam_dpm` | `/operations` |
| SYS 系统管理 | 平台运维 | DPM/BASE | platform-system、platform-auth | `dam_dpm` | `/system-config` |
| OBS 可观测与告警 | 平台运维 | DPM | platform-observability（新增） | `dam_obs`（新增） | `/observability` |

---

## 二、产品边界定义

## DAM 数据资产与主数据

### 负责

```text
资产目录
资产 360
技术/业务元数据
数据源目录
标签、收藏、评价、版本
数据地图、数据契约
MDM 主数据域、实体、接入、匹配、黄金记录、分发、质量、版本
```

### 不负责

```text
标准/质量/安全/生命周期 -> DGP
数据开发/模型/存储 -> DPP
报表/指标 -> DAN
```

### 对外 API

```text
/api/catalog/**
/api/mdm/**
```

### 数据

```text
dam_asset
  dam_dam
  dam_mdm
  dam_dpm（身份）
```

---

## DPM 数据中台管理

### 负责

```text
门户/产品中心
系统配置、菜单、字典、用户角色入口
调度中心
任务中心
运维中心
可观测与告警 OBS
```

### 不负责

```text
数据开发 -> DPP
数据集成 -> DAP
数据资产 -> DAM
指标/报表 -> DAN
```

### 对外 API

```text
/api/portal/**
/api/catalog/menus/**
/api/scheduler/**
/api/task-center/**
/api/operations/**
/api/observability/**
```

### 数据

```text
dam_platform
  dam_dpm
  dam_obs（新增）
```

### 边界说明

```text
SCH 放 DPM，因为调度是平台运行能力；
DEV 放 DPP，因为开发任务是数据工程能力。
```

---

## DAP 数据接入

### 负责

```text
数据源与连接器
批量同步
CDC/文件/API/消息接入
字段映射、同步任务、增量位点、校验、监控
```

### 不负责

```text
数据开发编排 -> DPP
调度执行 -> DPM
```

### 对外 API

```text
/api/access/**
/api/integration/**
```

### 数据

```text
dam_access
  dam_dap
  dam_dpm
```

---

## DGP 数据治理

### 负责

```text
STD 数据标准
DQ 数据质量
LIN 数据血缘
SEC 数据安全
LIF 数据生命周期
```

### 不负责

```text
MDL 数据建模 -> DPP
资产目录 -> DAM
指标/报表 -> DAN
```

### 对外 API

```text
/api/standard/**
/api/quality/**
/api/lineage/**
/api/security/**
/api/lifecycle/**
```

### 数据

```text
dam_governance
  dam_dgp
  dam_dpm
```

### 边界说明

```text
STD 放 DGP，质量/安全也依赖标准；
MDL 放 DPP，模型更贴近数据开发。
```

---

## DPP 数据处理

### 负责

```text
MDL 数据建模
DEV 数据开发
STO 数据存储与计算
```

### 不负责

```text
INT 数据接入 -> DAP
SCH 调度 -> DPM
DQ/SEC/LIF -> DGP
```

### 对外 API

```text
/api/dev/**
/api/catalog/models/**
/api/storage/**
```

### 数据

```text
dam_processing
  dam_dpp
  dam_sto（新增）
  dam_dpm
```

### 边界说明

```text
STO 放 DPP，因为存储/计算直接服务开发与模型；
如果引入独立湖仓平台，STO 只做资源/表/配额管理，不重做计算引擎。
```

---

## DSP 数据服务

### 负责

```text
数据 API 定义
API 发布/下线/版本
订阅
配额、限流、鉴权
调用审计
SDK/文档
```

### 不负责

```text
数据市场 -> DAPP
数据开发 -> DPP
```

### 对外 API

```text
/api/data-service/**
/open-api/**
```

### 数据

```text
dam_service
  dam_dsp
  dam_dpm
```

---

## DAN 数据分析

### 负责

```text
MET 指标中心
RPT 报表分析
```

### 不负责

```text
数据资产 -> DAM
数据开发 -> DPP
```

### 对外 API

```text
/api/metrics/**
/api/catalog/reports/**
/api/catalog/internal/ai/**
```

### 数据

```text
dam_analytics
  dam_dan
  dam_dimension
  dam_dpm
```

---

## DAPP 数据应用

### 负责

```text
MKT 数据市场
数据产品、上架、目录
订阅、审批、计量、计费、评价
应用开发/应用市场
```

### 不负责

```text
DS 数据 API 运行 -> DSP
数据资产 -> DAM
```

### 对外 API

```text
/api/app-market/**
/api/app-studio/**
```

### 数据

```text
dam_app
  dam_dapp
  dam_mkt（新增）
  dam_dpm
```

---

## BASE 平台底座

### 负责

```text
platform-gateway
platform-auth
JWT、登录、用户、角色、菜单
统一入口、CORS、路由
共享身份 schema dam_dpm
```

### 不负责

```text
任何业务能力
任何业务数据库
```

---

## AI 能力包

### 负责

```text
KNO 知识中心
AI 工作台
MGW 模型网关
```

### 不负责

```text
不单独占产品位
不直接拥有业务产品数据库
通过 API 为 DAM/DGP/DAN/DAPP 提供能力
```

---

## 三、能力域与产品映射

```text
数据资产与主数据
  DAM -> DAM
  MDM -> DAM

标准与模型
  STD -> DGP
  MDL -> DPP

数据工程
  INT -> DAP
  DEV -> DPP
  SCH -> DPM
  STO -> DPP

数据治理
  DQ -> DGP
  LIN -> DGP
  SEC -> DGP
  LIF -> DGP

指标与分析
  MET -> DAN
  RPT -> DAN

数据服务与市场
  DS -> DSP
  MKT -> DAPP

AI 与知识
  KNO -> AI
  AI -> AI
  MGW -> AI

平台与运维
  TC -> DPM
  OPS -> DPM
  SYS -> DPM/BASE
  OBS -> DPM
```

---

## 四、跨产品 API 边界

原则：

```text
产品之间不直接访问数据库；
只通过 HTTP API；
调用方带 token；
被调用方做权限和数据范围校验。
```

### 必需依赖

```text
DGP -> DAM
DGP -> DPM
DPP -> DAM
DAN -> DAM
DPM -> DAM
DAPP -> DSP
```

### 新增依赖

```text
STO -> DPP 内部
OBS -> DPM 内部
MKT -> DSP（数据产品/API 订阅）
```

### 跨产品 API 清单

| 调用方 | 被调用方 | 用途 |
|---|---|---|
| DGP lineage | DAM | 表/字段/来源系统 |
| DGP quality | DAM | 质量目标表名 |
| DGP quality/lifecycle | DPM | 整改工单 |
| DPP model | DAM | 资产/字段对比 |
| DAN report | DAM | 报表数据源、资产、指标、知识 |
| DPM operations | DAM | 资产统计 |
| DAPP market | DSP | 数据 API/订阅 |
| AI knowledge | DAM/DGP | 元数据/标准知识 |

---

## 五、数据边界

### 数据库隔离

```text
一个产品一个数据库实例
产品内按 schema 隔离
不允许跨产品直接 SQL
```

### 目标数据库

| 产品 | 数据库 | schema |
|---|---|---|
| DAM | `dam_asset` | `dam_dam`、`dam_mdm`、`dam_dpm` |
| DPM | `dam_platform` | `dam_dpm`、`dam_obs` |
| DAP | `dam_access` | `dam_dap`、`dam_dpm` |
| DGP | `dam_governance` | `dam_dgp`、`dam_dpm` |
| DPP | `dam_processing` | `dam_dpp`、`dam_sto`、`dam_dpm` |
| DSP | `dam_service` | `dam_dsp`、`dam_dpm` |
| DAN | `dam_analytics` | `dam_dan`、`dam_dimension`、`dam_dpm` |
| DAPP | `dam_app` | `dam_dapp`、`dam_mkt`、`dam_dpm` |
| BASE | `dam_base` | `dam_dpm` |

### 特殊说明

```text
dam_dpm 是共享身份/配置 schema，复制到每个产品库。
这是当前实现的妥协，不是最终理想边界。
后续如果要彻底解耦，需要把认证/权限做成独立服务，
产品库不再保留 dam_dpm。
```

---

## 六、前端边界

```text
每个产品独立 frontend-src
每个产品独立 dist
每个产品独立 /login、首页、路由白名单
共享 BASE 壳和登录组件
不允许产品前端直接 import 另一个产品的页面
```

### 前端路由

| 产品 | 首页 | 新增/保留 |
|---|---|---|
| DAM | `/catalog` | `/catalog`、`/metadata`、`/mdm` |
| DPM | `/operations` | `/operations`、`/scheduler`、`/task-center`、`/system-config`、`/observability` |
| DAP | `/integration` | `/integration`、`/data-sources` |
| DGP | `/quality` | `/standard`、`/quality`、`/security`、`/lifecycle`、`/lineage` |
| DPP | `/models` | `/models`、`/develop`、`/storage` |
| DSP | `/data-service` | `/data-service` |
| DAN | `/reports` | `/metrics`、`/reports` |
| DAPP | `/app-home` | `/app-home`、`/app-market` |
| AI | 不作为产品首页 | `/agent`、`/knowledge` |

---

## 七、交付边界

### standalone

```text
产品自己的服务
platform-auth
platform-gateway
产品前端
产品数据库
```

### suite

```text
DPM = DPM + DAM
DPP = DPP + DAM
DAN = DAN + DAM
DGP = DGP + DAM + DPM
```

### 同机部署

```text
多个 standalone 包同机会争抢 8080/8081
解决：分主机、容器隔离，或共享 BASE + STANDALONE=0
```

---

## 八、明确不负责

```text
DAM 不负责标准/质量/安全/生命周期
DPM 不负责数据开发和数据资产
DAP 不负责调度和数据开发
DGP 不负责数据建模和资产目录
DPP 不负责数据接入和调度
DSP 不负责数据市场
DAN 不负责数据资产和开发
DAPP 不负责数据 API 运行
BASE 不负责业务能力
AI 不直接拥有业务库
```

---

## 九、待你确认的 8 个决策

| # | 决策 | 推荐 | 备选 |
|---:|---|---|---|
| 1 | STO 归谁 | **DPP** | 新独立产品 / DAP |
| 2 | OBS 归谁 | **DPM** | BASE / 新独立产品 |
| 3 | STD 归谁 | **DGP** | DPP / 新独立产品 |
| 4 | SCH 归谁 | **DPM** | DPP |
| 5 | MDM 归谁 | **DAM** | 独立产品 |
| 6 | MKT 归谁 | **DAPP** | DSP |
| 7 | AI 是否独立产品 | **否，横切能力** | 独立 AI 产品 |
| 8 | dam_dpm 身份表 | **继续复制到产品库** | 认证中心统一，产品库去掉 |

---

## 十、确认后的直接动作

```text
确认 1：更新 product.yaml
确认 2：更新服务目录、端口、数据库 schema
确认 3：更新前端路由和产品首页
确认 4：更新产品文档/API/部署/配置
确认 5：STO/OBS/MDM/MKT 进入实施排期
```

---

## 十一、本版边界一句话

```text
DAM 管资产与主数据；
DGP 管标准、质量、安全、生命周期、血缘；
DAP 管接入；
DPP 管建模、开发、存储计算；
DPM 管调度、任务、运维、系统、可观测；
DSP 管数据 API；
DAN 管指标与报表；
DAPP 管数据市场与应用；
BASE 管认证与网关；
AI 横切提供知识、工作台、模型网关。
```
