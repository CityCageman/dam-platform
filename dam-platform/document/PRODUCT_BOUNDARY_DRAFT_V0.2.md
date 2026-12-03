# 产品边界草案 v0.2（按确认意见修订）

> 本版确认三条：
> 1. STO 放 DAM，存储与计算属于资产能力。
> 2. AI 不作为独立产品，但作为每个产品的基础能力。
> 3. 认证、角色、用户作为所有产品底座，不单独拆产品。

---

## 一、修订后的总体结构

```text
8 个产品：
DAM、DPM、DAP、DGP、DPP、DSP、DAN、DAPP

2 个基础运行时（不是产品）：
platform-base：网关、认证、用户、角色、菜单、字典
ai-base：模型网关、知识中心、AI 工作台

AI 不占产品编码，但所有产品都可使用。
BASE 不占产品编码，但所有产品部署都必须带平台底座。
```

### 关键变化

| 项目 | v0.1 | v0.2 |
|---|---|---|
| STO | 归 DPP | **归 DAM** |
| AI | 横切能力 | **所有产品的基础能力层** |
| BASE | 平台底座产品 | **基础运行时，不是产品** |
| DAM 服务 | asset-catalog、asset-mdm | 增加 `asset-storage` |
| DPP 服务 | 建模、开发、存储 | 只保留建模、开发 |
| 产品数量 | 8 + BASE | **8 个产品 + 2 个基础运行时** |

---

## 二、23 个模块归属（修订版）

| 模块 | 归属产品/基础层 | 服务 | schema | 前端 |
|---|---|---|---|---|
| DAM 数据资产管理 | DAM | asset-catalog | `dam_dam` | `/catalog`、`/metadata` |
| MDM 主数据管理 | DAM | asset-mdm | `dam_mdm`（新增） | `/mdm` |
| STO 数据存储与计算 | **DAM** | **asset-storage（新增）** | **`dam_sto`（新增）** | `/storage` |
| STD 数据标准 | DGP | governance-standard | `dam_dgp` | `/standard` |
| MDL 数据建模 | DPP | processing-model | `dam_dpp` | `/models` |
| INT 数据集成 | DAP | access-integration | `dam_dap` | `/integration` |
| DEV 数据开发 | DPP | processing-develop | `dam_dpp` | `/develop` |
| SCH 调度中心 | DPM | platform-scheduler | `dam_dpm` | `/scheduler` |
| DQ 数据质量 | DGP | governance-quality | `dam_dgp` | `/quality` |
| LIN 数据血缘 | DGP | governance-lineage | `dam_dgp` | `/lineage` |
| SEC 数据安全 | DGP | governance-security | `dam_dgp` | `/security` |
| LIF 数据生命周期 | DGP | governance-lifecycle | `dam_dgp` | `/lifecycle` |
| MET 指标中心 | DAN | analytics-metric | `dam_dan` | `/metrics` |
| RPT 报表分析 | DAN | analytics-report | `dam_dan`、`dam_dimension` | `/reports` |
| DS 数据服务 | DSP | service-api | `dam_dsp` | `/data-service` |
| MKT 数据市场 | DAPP | app-market | `dam_mkt`（新增） | `/app-market` |
| KNO 知识中心 | **ai-base** | ai-knowledge | `dam_ai` | 所有产品可调用 |
| AI AI 工作台 | **ai-base** | ai-workbench | `dam_ai` | 所有产品可调用 |
| MGW 模型网关 | **ai-base** | ai-model-gateway | 无业务库 | 所有产品可调用 |
| TC 任务中心 | DPM | platform-task-center | `dam_dpm` | `/task-center` |
| OPS 运维中心 | DPM | platform-operations | `dam_dpm` | `/operations` |
| SYS 系统管理 | **platform-base** | platform-auth、platform-system | `dam_dpm` | `/system-config` |
| OBS 可观测与告警 | DPM | platform-observability（新增） | `dam_obs`（新增） | `/observability` |

---

## 三、产品边界

## DAM 数据资产与主数据（含 STO）

### 负责

```text
资产目录、资产 360、技术/业务元数据
数据源目录、标签、收藏、评价、版本
数据地图、数据契约
MDM 主数据
STO 数据存储与计算
```

### STO 具体范围

```text
存储资源
计算资源
湖仓表
分区管理
小文件治理
冷热分层
资源配额
```

### 不负责

```text
标准/质量/安全/生命周期 -> DGP
数据开发/模型 -> DPP
调度 -> DPM
指标/报表 -> DAN
```

### 服务与数据

```text
asset-catalog     8092
asset-mdm         8106
asset-storage     新增端口（建议 8109）

dam_asset
  dam_dam
  dam_mdm
  dam_sto
  dam_dpm（身份）
```

### API 与前端

```text
/api/catalog/**
/api/mdm/**
/api/storage/**
/catalog、/metadata、/mdm、/storage
```

---

## DPM 数据中台管理

### 负责

```text
门户、产品中心
系统配置入口、菜单、字典
调度中心
任务中心
运维中心
可观测与告警 OBS
```

### 不负责

```text
STO -> DAM
DEV -> DPP
INT -> DAP
资产 -> DAM
指标/报表 -> DAN
```

### 服务与数据

```text
platform-portal        8091
platform-system        8104
platform-task-center   8099
platform-scheduler     8096
platform-operations    8088
platform-observability 新增（建议 8110）

dam_platform
  dam_dpm
  dam_obs
```

### API 与前端

```text
/api/portal/**
/api/catalog/menus/**
/api/scheduler/**
/api/task-center/**
/api/operations/**
/api/observability/**
/operations、/scheduler、/task-center、/system-config、/observability
```

---

## DAP 数据接入

### 负责

```text
数据源与连接器
批量同步
CDC、文件、API、消息接入
字段映射、同步任务、增量位点、校验、监控
```

### 不负责

```text
数据开发/调度 -> DPP/DPM
```

### 服务与数据

```text
access-integration 8095

dam_access
  dam_dap
  dam_dpm
```

### API 与前端

```text
/api/access/**
/api/integration/**
/integration、/data-sources
```

---

## DGP 数据治理

### 负责

```text
STD 标准
DQ 质量
LIN 血缘
SEC 安全
LIF 生命周期
```

### 不负责

```text
MDL 建模 -> DPP
资产目录 -> DAM
```

### 服务与数据

```text
governance-standard  8084
governance-quality   8085
governance-security  8086
governance-lifecycle 8087
governance-lineage   8093

dam_governance
  dam_dgp
  dam_dpm
```

### API 与前端

```text
/api/standard/**
/api/quality/**
/api/security/**
/api/lifecycle/**
/api/lineage/**
/standard、/quality、/security、/lifecycle、/lineage
```

---

## DPP 数据处理（只保留建模和开发）

### 负责

```text
MDL 数据建模
DEV 数据开发
```

### 不负责

```text
STO 存储计算 -> DAM
INT 接入 -> DAP
SCH 调度 -> DPM
```

### 服务与数据

```text
processing-develop 8100
processing-model   8105

dam_processing
  dam_dpp
  dam_dpm
```

### API 与前端

```text
/api/dev/**
/api/catalog/models/**
/models、/develop
```

---

## DSP 数据服务

### 负责

```text
数据 API 定义/发布/版本
订阅
配额、限流、鉴权
调用审计
SDK/文档
```

### 不负责

```text
数据市场 -> DAPP
```

### 服务与数据

```text
service-api 8097

dam_service
  dam_dsp
  dam_dpm
```

### API 与前端

```text
/api/data-service/**
/open-api/**
/data-service
```

---

## DAN 数据分析

### 负责

```text
MET 指标
RPT 报表
```

### 不负责

```text
资产 -> DAM
开发 -> DPP
```

### 服务与数据

```text
analytics-metric 8094
analytics-report 8103

dam_analytics
  dam_dan
  dam_dimension
  dam_dpm
```

### API 与前端

```text
/api/metrics/**
/api/catalog/reports/**
/api/catalog/internal/ai/**
/metrics、/reports
```

---

## DAPP 数据应用

### 负责

```text
MKT 数据市场
数据产品、上架、目录、订阅、审批、计量、计费、评价
应用开发/应用市场
```

### 不负责

```text
DS 数据 API 运行 -> DSP
```

### 服务与数据

```text
app-studio 8107
app-market 8108

dam_app
  dam_dapp
  dam_mkt
  dam_dpm
```

### API 与前端

```text
/api/app-studio/**
/api/app-market/**
/app-home、/app-market
```

---

## 四、platform-base（基础运行时，不是产品）

### 负责

```text
platform-gateway
platform-auth
登录、JWT、用户、角色、菜单、字典
统一入口、CORS、路由
dam_dpm 身份 schema
```

### 不负责

```text
任何业务能力
任何业务数据库
```

### 部署原则

```text
每个产品部署必须带 platform-base
standalone 产品包默认包含 gateway/auth
共享模式使用一份 platform-base
不出现 BASE 产品编码
不提供 BASE 独立产品首页
```

---

## 五、ai-base（基础能力层，不是产品）

### 负责

```text
KNO 知识中心
AI 工作台
MGW 模型网关
```

### 服务

```text
ai-model-gateway 8089
ai-workbench     8090
ai-knowledge     8098
```

### 对所有产品的提供方式

```text
DAM、DPM、DAP、DGP、DPP、DSP、DAN、DAPP 都可以调用：
  /api/model-gateway/**
  /api/ai-workbench/**
  /api/knowledge/**

每个产品前端都有统一 AI 入口。
AI 不作为产品出现在产品目录中。
```

### 部署方式建议

```text
默认：一个环境部署一份 ai-base，所有产品共享
单产品离线交付：standalone 包可选 BUNDLE_AI=1 捆绑 ai-base
不新增 AI 产品编码、AI 产品数据库、AI 产品目录
```

> 这里需要你确认：AI 是“共享一份基础能力”，还是“每个 standalone 产品包必须内置一份 AI 服务”。当前建议默认共享，离线包可选捆绑。

---

## 六、能力域到产品映射（修订版）

```text
数据资产与主数据
  DAM -> DAM
  MDM -> DAM
  STO -> DAM

标准与模型
  STD -> DGP
  MDL -> DPP

数据工程
  INT -> DAP
  DEV -> DPP
  SCH -> DPM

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
  KNO -> ai-base
  AI -> ai-base
  MGW -> ai-base

平台与运维
  TC -> DPM
  OPS -> DPM
  SYS -> platform-base
  OBS -> DPM
```

---

## 七、跨产品 API

```text
DGP -> DAM
DGP -> DPM
DPP -> DAM
DAN -> DAM
DPM -> DAM
DAPP -> DSP
所有产品 -> ai-base
```

`DAM` 现在新增：

```text
STO 对外 API：/api/storage/**
资产、元数据、主数据 API 不变
```

---

## 八、数据边界

| 产品/基础层 | 数据库 | schema |
|---|---|---|
| DAM | `dam_asset` | `dam_dam`、`dam_mdm`、`dam_sto`、`dam_dpm` |
| DPM | `dam_platform` | `dam_dpm`、`dam_obs` |
| DAP | `dam_access` | `dam_dap`、`dam_dpm` |
| DGP | `dam_governance` | `dam_dgp`、`dam_dpm` |
| DPP | `dam_processing` | `dam_dpp`、`dam_dpm` |
| DSP | `dam_service` | `dam_dsp`、`dam_dpm` |
| DAN | `dam_analytics` | `dam_dan`、`dam_dimension`、`dam_dpm` |
| DAPP | `dam_app` | `dam_dapp`、`dam_mkt`、`dam_dpm` |
| platform-base | `dam_base` | `dam_dpm` |
| ai-base | `dam_ai` 或共享库 | `dam_ai` |

---

## 九、交付边界

### 产品包

```text
DAM：含 asset-catalog、asset-mdm、asset-storage、platform-base
DPM：含平台服务、OBS、platform-base
DAP：含 access-integration、platform-base
DGP：含治理服务、platform-base
DPP：含 processing-develop、processing-model、platform-base
DSP：含 service-api、platform-base
DAN：含 analytics-metric、analytics-report、platform-base
DAPP：含 app-studio、app-market、platform-base
```

### 交付套件

```text
DPM suite = DPM + DAM
DPP suite = DPP + DAM
DAN suite = DAN + DAM
DGP suite = DGP + DAM + DPM
```

### AI

```text
共享 ai-base：所有产品共用
离线 standalone：可选 BUNDLE_AI=1
```

---

## 十、本版一句话

```text
DAM 管资产、主数据、存储与计算；
DGP 管标准、质量、安全、生命周期、血缘；
DAP 管接入；
DPP 管建模和开发；
DPM 管调度、任务、运维、系统、可观测；
DSP 管数据 API；
DAN 管指标与报表；
DAPP 管数据市场与应用；
platform-base 管认证、用户、角色、网关；
ai-base 为所有产品提供知识、工作台、模型网关。
```

---

## 十一、还需要你确认

| # | 决策 | 当前建议 |
|---:|---|---|
| 1 | OBS 归 DPM | 确认/改 |
| 2 | STD 归 DGP | 确认/改 |
| 3 | SCH 归 DPM | 确认/改 |
| 4 | MDM 归 DAM | 确认/改 |
| 5 | MKT 归 DAPP | 确认/改 |
| 6 | `dam_dpm` 继续复制到产品库 | 确认/改 |
| 7 | AI 基础能力默认共享，离线包可选捆绑 | 确认/改 |
