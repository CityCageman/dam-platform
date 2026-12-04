# 数据中台 189 项能力清单

> 来源：`/Users/ym/Documents/data asset platform/document/数据中台结构.xmind`  
> 叶子能力：**189 项**  
> 当前状态为按现有代码/路由的静态判断，不等同于正式验收。

## 汇总

| 能力域 | 能力数 |
|---|---:|
| 数据资产与主数据 | 20 |
| 标准与模型 | 15 |
| 数据工程 | 34 |
| 数据治理 | 29 |
| 指标与分析 | 19 |
| 数据服务与市场 | 17 |
| AI与知识 | 24 |
| 平台与运维 | 31 |

| 状态 | 数量 |
|---|---:|
| 已实现 | 45 |
| 部分实现 | 144 |
| 骨架 | 0 |
| 缺失 | 0 |

## 明细

| 序号 | 能力域 | 模块 | 能力项 | 状态 | 当前产品 | 当前服务 | 当前落点 | 建议阶段 |
|---:|---|---|---|---|---|---|---|---|
| 1 | 数据资产与主数据 | DAM-数据资产管理 | 资产总览 | 部分实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 2 | 数据资产与主数据 | DAM-数据资产管理 | 数据地图 | 部分实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 3 | 数据资产与主数据 | DAM-数据资产管理 | 资产目录 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 4 | 数据资产与主数据 | DAM-数据资产管理 | 技术元数据 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 5 | 数据资产与主数据 | DAM-数据资产管理 | 业务元数据 | 部分实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 6 | 数据资产与主数据 | DAM-数据资产管理 | 数据源目录 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 7 | 数据资产与主数据 | DAM-数据资产管理 | 标签体系 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 8 | 数据资产与主数据 | DAM-数据资产管理 | 资产搜索 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 9 | 数据资产与主数据 | DAM-数据资产管理 | 资产详情 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 10 | 数据资产与主数据 | DAM-数据资产管理 | 资产版本 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 11 | 数据资产与主数据 | DAM-数据资产管理 | 收藏与评价 | 已实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 12 | 数据资产与主数据 | DAM-数据资产管理 | 数据契约 | 部分实现 | DAM | `asset-catalog` | `/api/catalog/**` | P1 |
| 13 | 数据资产与主数据 | MDM-主数据管理 | 主数据域 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 14 | 数据资产与主数据 | MDM-主数据管理 | 实体模型 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 15 | 数据资产与主数据 | MDM-主数据管理 | 主数据接入 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 16 | 数据资产与主数据 | MDM-主数据管理 | 匹配与合并 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 17 | 数据资产与主数据 | MDM-主数据管理 | 黄金记录 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 18 | 数据资产与主数据 | MDM-主数据管理 | 主数据分发 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 19 | 数据资产与主数据 | MDM-主数据管理 | 主数据质量 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 20 | 数据资产与主数据 | MDM-主数据管理 | 主数据版本 | 部分实现 | DAM | `asset-mdm` | `/api/mdm/**` | P1 |
| 21 | 标准与模型 | STD-数据标准 | 标准分类 | 部分实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 22 | 标准与模型 | STD-数据标准 | 数据元 | 部分实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 23 | 标准与模型 | STD-数据标准 | 码表 | 部分实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 24 | 标准与模型 | STD-数据标准 | 命名规范 | 部分实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 25 | 标准与模型 | STD-数据标准 | 标准映射 | 已实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 26 | 标准与模型 | STD-数据标准 | 标准稽核 | 已实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 27 | 标准与模型 | STD-数据标准 | 标准版本 | 部分实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 28 | 标准与模型 | STD-数据标准 | 标准发布 | 已实现 | DGP | `governance-standard` | `/api/standard/**` | P2 |
| 29 | 标准与模型 | MDL-数据建模 | 主题域 | 部分实现 | DPP | `processing-model` | `/api/catalog/models/**` | P2 |
| 30 | 标准与模型 | MDL-数据建模 | 逻辑模型 | 部分实现 | DPP | `processing-model` | `/api/catalog/models/**` | P2 |
| 31 | 标准与模型 | MDL-数据建模 | 物理模型 | 部分实现 | DPP | `processing-model` | `/api/catalog/models/**` | P2 |
| 32 | 标准与模型 | MDL-数据建模 | 数仓分层 | 部分实现 | DPP | `processing-model` | `/api/catalog/models/**` | P2 |
| 33 | 标准与模型 | MDL-数据建模 | 模型变更 | 部分实现 | DPP | `processing-model` | `/api/catalog/models/**` | P2 |
| 34 | 标准与模型 | MDL-数据建模 | 模型审批 | 部分实现 | DPP | `processing-model` | `/api/catalog/models/**` | P2 |
| 35 | 标准与模型 | MDL-数据建模 | DDL管理 | 部分实现 | DPP | `processing-model` | `/api/catalog/models/**` | P2 |
| 36 | 数据工程 | INT-数据集成 | 数据源与连接器 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 37 | 数据工程 | INT-数据集成 | 批量同步 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 38 | 数据工程 | INT-数据集成 | CDC实时同步 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 39 | 数据工程 | INT-数据集成 | 文件接入 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 40 | 数据工程 | INT-数据集成 | API接入 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 41 | 数据工程 | INT-数据集成 | 消息接入 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 42 | 数据工程 | INT-数据集成 | 字段映射 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 43 | 数据工程 | INT-数据集成 | 同步任务 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 44 | 数据工程 | INT-数据集成 | 增量位点 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 45 | 数据工程 | INT-数据集成 | 数据校验 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 46 | 数据工程 | INT-数据集成 | 同步监控 | 部分实现 | DAP | `access-integration` | `/api/integration/**` | P1 |
| 47 | 数据工程 | DEV-数据开发 | SQL开发 | 部分实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 48 | 数据工程 | DEV-数据开发 | 脚本开发 | 部分实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 49 | 数据工程 | DEV-数据开发 | 任务编排 | 部分实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 50 | 数据工程 | DEV-数据开发 | 开发调试 | 部分实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 51 | 数据工程 | DEV-数据开发 | 版本管理 | 已实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 52 | 数据工程 | DEV-数据开发 | 发布管理 | 已实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 53 | 数据工程 | DEV-数据开发 | UDF管理 | 部分实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 54 | 数据工程 | DEV-数据开发 | 资源组 | 部分实现 | DPP | `processing-develop` | `/api/dev/**` | P2 |
| 55 | 数据工程 | SCH-调度中心 | 调度计划 | 已实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 56 | 数据工程 | SCH-调度中心 | DAG | 已实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 57 | 数据工程 | SCH-调度中心 | 任务依赖 | 部分实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 58 | 数据工程 | SCH-调度中心 | 定时日历 | 部分实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 59 | 数据工程 | SCH-调度中心 | 补数 | 部分实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 60 | 数据工程 | SCH-调度中心 | 重跑 | 部分实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 61 | 数据工程 | SCH-调度中心 | 资源组 | 部分实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 62 | 数据工程 | SCH-调度中心 | SLA配置 | 部分实现 | DPM | `platform-scheduler` | `/api/scheduler/**` | P2 |
| 63 | 数据工程 | STO-数据存储与计算 | 存储资源 | 部分实现 | DAM | `asset-storage（新增）` | `/api/storage/**` | P1 |
| 64 | 数据工程 | STO-数据存储与计算 | 计算资源 | 部分实现 | DAM | `asset-storage（新增）` | `/api/storage/**` | P1 |
| 65 | 数据工程 | STO-数据存储与计算 | 湖仓表 | 部分实现 | DAM | `asset-storage（新增）` | `/api/storage/**` | P1 |
| 66 | 数据工程 | STO-数据存储与计算 | 分区管理 | 部分实现 | DAM | `asset-storage（新增）` | `/api/storage/**` | P1 |
| 67 | 数据工程 | STO-数据存储与计算 | 小文件治理 | 部分实现 | DAM | `asset-storage（新增）` | `/api/storage/**` | P1 |
| 68 | 数据工程 | STO-数据存储与计算 | 冷热分层 | 部分实现 | DAM | `asset-storage（新增）` | `/api/storage/**` | P1 |
| 69 | 数据工程 | STO-数据存储与计算 | 资源配额 | 部分实现 | DAM | `asset-storage（新增）` | `/api/storage/**` | P1 |
| 70 | 数据治理 | DQ-数据质量 | 规则模版 | 部分实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 71 | 数据治理 | DQ-数据质量 | 规则配置 | 已实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 72 | 数据治理 | DQ-数据质量 | 质量任务 | 已实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 73 | 数据治理 | DQ-数据质量 | 检查结果 | 已实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 74 | 数据治理 | DQ-数据质量 | 质量评分 | 部分实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 75 | 数据治理 | DQ-数据质量 | 质量告警 | 部分实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 76 | 数据治理 | DQ-数据质量 | 问题闭环 | 部分实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 77 | 数据治理 | DQ-数据质量 | 质量报告 | 部分实现 | DGP | `governance-quality` | `/api/quality/**` | P2 |
| 78 | 数据治理 | LIN-数据血缘 | 表级血缘 | 部分实现 | DGP | `governance-lineage` | `/api/lineage/**` | P2 |
| 79 | 数据治理 | LIN-数据血缘 | 字段级血缘 | 部分实现 | DGP | `governance-lineage` | `/api/lineage/**` | P2 |
| 80 | 数据治理 | LIN-数据血缘 | SQL分析 | 部分实现 | DGP | `governance-lineage` | `/api/lineage/**` | P2 |
| 81 | 数据治理 | LIN-数据血缘 | 影响分析 | 部分实现 | DGP | `governance-lineage` | `/api/lineage/**` | P2 |
| 82 | 数据治理 | LIN-数据血缘 | 链路查询 | 部分实现 | DGP | `governance-lineage` | `/api/lineage/**` | P2 |
| 83 | 数据治理 | LIN-数据血缘 | 手工补录 | 部分实现 | DGP | `governance-lineage` | `/api/lineage/**` | P2 |
| 84 | 数据治理 | LIN-数据血缘 | 血缘版本 | 部分实现 | DGP | `governance-lineage` | `/api/lineage/**` | P2 |
| 85 | 数据治理 | SEC-数据安全 | 分类分级 | 部分实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 86 | 数据治理 | SEC-数据安全 | 敏感识别 | 已实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 87 | 数据治理 | SEC-数据安全 | 脱敏规则 | 已实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 88 | 数据治理 | SEC-数据安全 | 行级权限 | 部分实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 89 | 数据治理 | SEC-数据安全 | 列级权限 | 部分实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 90 | 数据治理 | SEC-数据安全 | 访问申请 | 已实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 91 | 数据治理 | SEC-数据安全 | 审批 | 已实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 92 | 数据治理 | SEC-数据安全 | 审计 | 已实现 | DGP | `governance-security` | `/api/security/**` | P2 |
| 93 | 数据治理 | LIF-数据生命周期 | 保留策略 | 部分实现 | DGP | `governance-lifecycle` | `/api/lifecycle/**` | P2 |
| 94 | 数据治理 | LIF-数据生命周期 | 冷热分层 | 部分实现 | DGP | `governance-lifecycle` | `/api/lifecycle/**` | P2 |
| 95 | 数据治理 | LIF-数据生命周期 | 归档 | 部分实现 | DGP | `governance-lifecycle` | `/api/lifecycle/**` | P2 |
| 96 | 数据治理 | LIF-数据生命周期 | 销毁 | 部分实现 | DGP | `governance-lifecycle` | `/api/lifecycle/**` | P2 |
| 97 | 数据治理 | LIF-数据生命周期 | 执行记录 | 部分实现 | DGP | `governance-lifecycle` | `/api/lifecycle/**` | P2 |
| 98 | 数据治理 | LIF-数据生命周期 | 成本分析 | 部分实现 | DGP | `governance-lifecycle` | `/api/lifecycle/**` | P2 |
| 99 | 指标与分析 | MET-指标中心 | 指标分类 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 100 | 指标与分析 | MET-指标中心 | 指标定义 | 已实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 101 | 指标与分析 | MET-指标中心 | 计算公式 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 102 | 指标与分析 | MET-指标中心 | 取数规则 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 103 | 指标与分析 | MET-指标中心 | 统计维度 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 104 | 指标与分析 | MET-指标中心 | 时间粒度 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 105 | 指标与分析 | MET-指标中心 | 指标版本 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 106 | 指标与分析 | MET-指标中心 | 指标审批 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 107 | 指标与分析 | MET-指标中心 | 指标值 | 已实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 108 | 指标与分析 | MET-指标中心 | 语义模型 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 109 | 指标与分析 | MET-指标中心 | 指标血缘 | 部分实现 | DAN | `analytics-metric` | `/api/metrics/**` | P3 |
| 110 | 指标与分析 | RPT-报表分析 | 报表目录 | 已实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 111 | 指标与分析 | RPT-报表分析 | 报表设计 | 部分实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 112 | 指标与分析 | RPT-报表分析 | 自助分析 | 部分实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 113 | 指标与分析 | RPT-报表分析 | 看板 | 部分实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 114 | 指标与分析 | RPT-报表分析 | 下钻 | 已实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 115 | 指标与分析 | RPT-报表分析 | 导出 | 部分实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 116 | 指标与分析 | RPT-报表分析 | 订阅 | 部分实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 117 | 指标与分析 | RPT-报表分析 | 报表血缘 | 部分实现 | DAN | `analytics-report` | `/api/catalog/reports/**` | P3 |
| 118 | 数据服务与市场 | DS-数据服务 | 数据API定义 | 已实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 119 | 数据服务与市场 | DS-数据服务 | API发布 | 已实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 120 | 数据服务与市场 | DS-数据服务 | API版本 | 部分实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 121 | 数据服务与市场 | DS-数据服务 | 订阅申请 | 已实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 122 | 数据服务与市场 | DS-数据服务 | 配额 | 部分实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 123 | 数据服务与市场 | DS-数据服务 | 限流 | 部分实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 124 | 数据服务与市场 | DS-数据服务 | 鉴权 | 已实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 125 | 数据服务与市场 | DS-数据服务 | 调用审计 | 部分实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 126 | 数据服务与市场 | DS-数据服务 | SDK/文档 | 部分实现 | DSP | `service-api` | `/api/data-service/**` | P2 |
| 127 | 数据服务与市场 | MKT-数据市场 | 数据产品 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 128 | 数据服务与市场 | MKT-数据市场 | 产品上架 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 129 | 数据服务与市场 | MKT-数据市场 | 产品目录 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 130 | 数据服务与市场 | MKT-数据市场 | 订阅 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 131 | 数据服务与市场 | MKT-数据市场 | 审批 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 132 | 数据服务与市场 | MKT-数据市场 | 计量 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 133 | 数据服务与市场 | MKT-数据市场 | 计费 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 134 | 数据服务与市场 | MKT-数据市场 | 评价 | 部分实现 | DAPP | `app-market` | `/api/app-market/**` | P1 |
| 135 | AI与知识 | KNO-知识中心 | 知识分类 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 136 | AI与知识 | KNO-知识中心 | 业务术语 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 137 | AI与知识 | KNO-知识中心 | 指标解释 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 138 | AI与知识 | KNO-知识中心 | 标准说明 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 139 | AI与知识 | KNO-知识中心 | 案例 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 140 | AI与知识 | KNO-知识中心 | 变更记录 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 141 | AI与知识 | KNO-知识中心 | 同义词 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 142 | AI与知识 | KNO-知识中心 | WeKnora 同步 | 部分实现 | ai-base（基础层） | `ai-knowledge` | `/api/knowledge/**` | P3 |
| 143 | AI与知识 | AI-AI工作台 | 对话 | 已实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 144 | AI与知识 | AI-AI工作台 | AI任务 | 已实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 145 | AI与知识 | AI-AI工作台 | Prompt 模板 | 部分实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 146 | AI与知识 | AI-AI工作台 | RAG | 部分实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 147 | AI与知识 | AI-AI工作台 | 报表生成 | 部分实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 148 | AI与知识 | AI-AI工作台 | 报表下钻 | 部分实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 149 | AI与知识 | AI-AI工作台 | 审核 | 部分实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 150 | AI与知识 | AI-AI工作台 | 反馈 | 部分实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 151 | AI与知识 | AI-AI工作台 | AI评测 | 部分实现 | ai-base（基础层） | `ai-workbench` | `/api/ai-workbench/**` | P3 |
| 152 | AI与知识 | MGW-模型网关 | 模型供应商 | 部分实现 | ai-base（基础层） | `ai-model-gateway` | `/api/model-gateway/**` | P3 |
| 153 | AI与知识 | MGW-模型网关 | 模型路由 | 部分实现 | ai-base（基础层） | `ai-model-gateway` | `/api/model-gateway/**` | P3 |
| 154 | AI与知识 | MGW-模型网关 | API Key | 部分实现 | ai-base（基础层） | `ai-model-gateway` | `/api/model-gateway/**` | P3 |
| 155 | AI与知识 | MGW-模型网关 | 流式输出 | 部分实现 | ai-base（基础层） | `ai-model-gateway` | `/api/model-gateway/**` | P3 |
| 156 | AI与知识 | MGW-模型网关 | 限流 | 部分实现 | ai-base（基础层） | `ai-model-gateway` | `/api/model-gateway/**` | P3 |
| 157 | AI与知识 | MGW-模型网关 | 重试 | 部分实现 | ai-base（基础层） | `ai-model-gateway` | `/api/model-gateway/**` | P3 |
| 158 | AI与知识 | MGW-模型网关 | Token 用量 | 部分实现 | ai-base（基础层） | `ai-model-gateway` | `/api/model-gateway/**` | P3 |
| 159 | 平台与运维 | TC-任务中心 | 任务实例 | 已实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 160 | 平台与运维 | TC-任务中心 | 任务状态 | 已实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 161 | 平台与运维 | TC-任务中心 | 任务日志 | 已实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 162 | 平台与运维 | TC-任务中心 | 重试 | 已实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 163 | 平台与运维 | TC-任务中心 | 取消 | 已实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 164 | 平台与运维 | TC-任务中心 | 任务依赖 | 部分实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 165 | 平台与运维 | TC-任务中心 | 任务日历 | 部分实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 166 | 平台与运维 | TC-任务中心 | 告警 | 部分实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 167 | 平台与运维 | TC-任务中心 | SLA | 部分实现 | DPM | `platform-task-center` | `/api/task-center/**` | P2 |
| 168 | 平台与运维 | OPS-运维中心 | 运维总览 | 已实现 | DPM | `platform-operations` | `/api/operations/**` | P2 |
| 169 | 平台与运维 | OPS-运维中心 | 告警 | 部分实现 | DPM | `platform-operations` | `/api/operations/**` | P2 |
| 170 | 平台与运维 | OPS-运维中心 | 工单 | 已实现 | DPM | `platform-operations` | `/api/operations/**` | P2 |
| 171 | 平台与运维 | OPS-运维中心 | SLA | 已实现 | DPM | `platform-operations` | `/api/operations/**` | P2 |
| 172 | 平台与运维 | OPS-运维中心 | 值班 | 部分实现 | DPM | `platform-operations` | `/api/operations/**` | P2 |
| 173 | 平台与运维 | OPS-运维中心 | 运营分析 | 部分实现 | DPM | `platform-operations` | `/api/operations/**` | P2 |
| 174 | 平台与运维 | OPS-运维中心 | 成本 | 部分实现 | DPM | `platform-operations` | `/api/operations/**` | P2 |
| 175 | 平台与运维 | SYS-系统管理 | 用户 | 已实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 176 | 平台与运维 | SYS-系统管理 | 角色 | 已实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 177 | 平台与运维 | SYS-系统管理 | 租户 | 部分实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 178 | 平台与运维 | SYS-系统管理 | 组织 | 部分实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 179 | 平台与运维 | SYS-系统管理 | 菜单 | 已实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 180 | 平台与运维 | SYS-系统管理 | 字典 | 已实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 181 | 平台与运维 | SYS-系统管理 | 参数 | 部分实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 182 | 平台与运维 | SYS-系统管理 | 通知 | 部分实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 183 | 平台与运维 | SYS-系统管理 | 审计 | 部分实现 | DPM | `platform-system/platform-auth` | `/api/auth/**、/api/catalog/menus/**` | P1 |
| 184 | 平台与运维 | OBS-可观测与告警 | 服务监控 | 部分实现 | DPM（建议） | `platform-observability（新增）` | `无` | P1 |
| 185 | 平台与运维 | OBS-可观测与告警 | 任务监控 | 部分实现 | DPM（建议） | `platform-observability（新增）` | `无` | P1 |
| 186 | 平台与运维 | OBS-可观测与告警 | 日志 | 部分实现 | DPM（建议） | `platform-observability（新增）` | `无` | P1 |
| 187 | 平台与运维 | OBS-可观测与告警 | 链路 | 部分实现 | DPM（建议） | `platform-observability（新增）` | `无` | P1 |
| 188 | 平台与运维 | OBS-可观测与告警 | 指标 | 部分实现 | DPM（建议） | `platform-observability（新增）` | `无` | P1 |
| 189 | 平台与运维 | OBS-可观测与告警 | 告警 | 部分实现 | DPM（建议） | `platform-observability（新增）` | `无` | P1 |

## 字段说明

```text
当前状态：已实现 / 部分实现 / 骨架 / 缺失
当前产品：当前实际承载的产品
当前服务：当前实际服务，或建议新增服务
建议阶段：P1 先补 / P2 核心闭环 / P3 深度能力
```
