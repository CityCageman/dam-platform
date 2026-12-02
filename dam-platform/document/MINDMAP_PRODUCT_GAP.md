# XMind 数据中台结构 vs 当前产品对比

> 输入：`/Users/ym/Documents/data asset platform/document/数据中台结构.xmind`  
> 导图更新时间：2026-11-16  
> 当前产品依据：`products/*/product.yaml`、`document/PRODUCT_ARCHITECTURE_FULL.md`、实际 Controller/路由  
> 说明：XMind 是**能力域架构**；当前 8 个产品是**交付产品边界**，两者不是一一对应。

---

## 一、导图总体结构

导图共 8 个一级域、189 个叶子能力：

| 一级域 | 叶子能力数 | 二级模块 |
|---|---:|---|
| 数据资产与主数据 | 20 | DAM、MDM |
| 标准与模型 | 15 | STD、MDL |
| 数据工程 | 34 | INT、DEV、SCH、STO |
| 数据治理 | 29 | DQ、LIN、SEC、LIF |
| 指标与分析 | 19 | MET、RPT |
| 数据服务与市场 | 17 | DS、MKT |
| AI 与知识 | 24 | KNO、AI、MGW |
| 平台与运维 | 31 | TC、OPS、SYS、OBS |

---

## 二、当前产品与导图域的关系

| 导图域 | 当前产品 | 当前服务/路由 | 关系判断 |
|---|---|---|---|
| 数据资产与主数据 | DAM | asset-catalog、asset-mdm；`/api/catalog/**`、`/api/mdm/**` | DAM 基本对应，MDM 只有骨架 |
| 标准与模型 | DGP + DPP | governance-standard、processing-model | **被拆到两个产品** |
| 数据工程 | DAP + DPP + DPM | access-integration、processing-develop、platform-scheduler | **被拆到三个产品**，STO 无对应 |
| 数据治理 | DGP | governance-* | 基本对应，少了 STD（在 DGP） |
| 指标与分析 | DAN | analytics-metric、analytics-report | 基本对应 |
| 数据服务与市场 | DSP + DAPP | service-api、app-market | DS 对应 DSP，MKT 只有 DAPP 骨架 |
| AI 与知识 | AI 能力包 | ai-knowledge、ai-workbench、ai-model-gateway | 横切能力，不是产品 |
| 平台与运维 | DPM | platform-* | 基本对应，OBS 无对应 |

### 关键结论

```text
导图是“能力域”视角：
  资产、标准、模型、工程、治理、分析、服务、AI、运维

当前系统是“交付产品”视角：
  DAM、DPM、DAP、DGP、DPP、DSP、DAN、DAPP + AI

因此不能按导图一级域直接替换产品编码。
```

---

## 三、产品级映射

| 当前产品 | 覆盖导图模块 | 覆盖情况 | 主要缺口 |
|---|---|---|---|
| DAM 数据资产与主数据 | DAM、MDM | DAM 较完整，MDM 骨架 | 数据总览、数据地图、数据契约；MDM 全部业务 |
| DPM 数据中台管理 | SCH、TC、OPS、SYS | 部分完整 | OBS 可观测；SYS 租户/组织/通知/审计；SCH 补数/日历/SLA |
| DAP 数据接入 | INT | 基础完整 | CDC、文件、API、消息、增量位点、数据校验、同步监控 |
| DGP 数据治理 | STD、DQ、LIN、SEC、LIF | 覆盖较广，深度不均 | 标准版本/命名规范、质量模板/告警/闭环/报告、血缘版本、行/列权限、生命周期成本 |
| DPP 数据处理 | MDL、DEV | 基础完整 | 主题域/逻辑/物理模型、数仓分层、模型审批、DDL；UDF、资源组、SQL/脚本开发 |
| DSP 数据服务 | DS | 基础完整 | API 版本、配额、限流、SDK/文档 |
| DAN 数据分析 | MET、RPT | 基础完整 | 指标分类/审批/版本/语义模型/血缘；报表设计/自助分析/看板/导出/订阅/血缘 |
| DAPP 数据应用 | MKT（部分） | 骨架 | 数据产品、上架、目录、订阅、审批、计量、计费、评价 |
| AI 能力包 | KNO、AI、MGW | 横切能力，部分 | 知识分类/术语/同步；AI 评测/审核/反馈；模型路由/配额/用量 |

---

## 四、导图逐模块对照

### 1. 数据资产与主数据

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| DAM 资产总览 | DAM `/catalog` | 部分 | 有资产列表，无独立总览 |
| DAM 数据地图 | DAM | 缺失 | 无地图页面/接口 |
| DAM 资产目录 | DAM `/catalog` | 已实现 | 资产列表/分类 |
| DAM 技术元数据 | DAM `/metadata`、字段接口 | 已实现 | 元数据与字段 |
| DAM 业务元数据 | DAM 字段/评论/AI 注释 | 部分 | 依赖 AI 注释 |
| DAM 数据源目录 | DAM `/api/catalog/source-systems` | 已实现 | 来源系统管理 |
| DAM 标签体系 | DAM `/tags` | 已实现 | 标签 CRUD/绑定 |
| DAM 资产搜索 | DAM `/assets/search` | 已实现 | 搜索 |
| DAM 资产详情 | DAM `/assets/{id}` | 已实现 | 资产 360 |
| DAM 资产版本 | DAM versions/compare | 已实现 | 版本与对比 |
| DAM 收藏与评价 | DAM favorites/ratings | 已实现 | 收藏/评分 |
| DAM 数据契约 | 无 | 缺失 | 无契约模型/接口 |
| MDM 全部 | asset-mdm | 骨架 | 目前只有状态接口 |

### 2. 标准与模型

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| STD 标准分类 | DGP `/api/standard/**` | 部分 | 标准搜索/详情，无独立分类模型 |
| STD 数据元 | DGP standard values | 部分 | 标准值管理 |
| STD 码表 | DGP standard values | 部分 | 无独立码表域 |
| STD 命名规范 | 无 | 缺失 | 无规则模型 |
| STD 标准映射 | DGP mappings | 已实现 | 映射 |
| STD 标准稽核 | DGP auto-validate/deviations | 已实现 | 稽核/偏差 |
| STD 标准版本 | DGP publish/approve/archive | 部分 | 有状态流转，无版本模型 |
| STD 标准发布 | DGP publish/approve | 已实现 | 发布/审批 |
| MDL 主题域 | DPP processing-model | 缺失 | 模型仅通用模型 |
| MDL 逻辑模型 | DPP processing-model | 部分 | 通用模型/字段 |
| MDL 物理模型 | DPP processing-model | 部分 | 通用模型 |
| MDL 数仓分层 | 无 | 缺失 | 无分层模型 |
| MDL 模型变更 | DPP model update | 部分 | 有更新，无变更单 |
| MDL 模型审批 | DPP publish | 部分 | 发布，无审批流 |
| MDL DDL 管理 | 无 | 缺失 | 无 DDL 生成/执行 |

### 3. 数据工程

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| INT 数据源与连接器 | DAP `/api/access/**` | 已实现 | 数据源/类型/连接测试 |
| INT 批量同步 | DAP integration jobs | 部分 | 任务框架，执行能力有限 |
| INT CDC 实时同步 | 无 | 缺失 | 无 CDC |
| INT 文件接入 | 无 | 缺失 | 无文件接入 |
| INT API 接入 | 无 | 缺失 | 无 API 接入 |
| INT 消息接入 | 无 | 缺失 | 无 MQ 接入 |
| INT 字段映射 | DAP job preview | 部分 | 有预览，无完整映射模型 |
| INT 同步任务 | DAP jobs | 已实现 | 任务 CRUD |
| INT 增量位点 | 无 | 缺失 | 无位点管理 |
| INT 数据校验 | 无 | 缺失 | 无校验规则 |
| INT 同步监控 | DAP runs | 部分 | 运行记录，无告警 |
| DEV SQL 开发 | DPP `/api/dev/**` | 部分 | 任务执行，无 SQL 编辑器 |
| DEV 脚本开发 | DPP task | 部分 | 任务类型有限 |
| DEV 任务编排 | DPP tasks | 部分 | 无 DAG 编排 |
| DEV 开发调试 | DPP execute | 部分 | 直接执行 |
| DEV 版本管理 | DPP versions | 已实现 | 版本列表 |
| DEV 发布管理 | DPP publish/offline | 已实现 | 发布/下线 |
| DEV UDF 管理 | 无 | 缺失 | 无 UDF |
| DEV 资源组 | 无 | 缺失 | 无资源组 |
| SCH 调度计划 | DPM scheduler | 已实现 | job/DAG |
| SCH DAG | DPM scheduler | 已实现 | DAG |
| SCH 任务依赖 | DPM scheduler | 部分 | DAG 顺序 |
| SCH 定时日历 | DPM scheduler | 部分 | 无完整日历 |
| SCH 补数 | 无 | 缺失 | 无补数 |
| SCH 重跑 | DPM scheduler | 部分 | 触发/重跑 |
| SCH 资源组 | 无 | 缺失 | 无资源组 |
| SCH SLA 配置 | DPM operations | 部分 | 有 SLA 工单，不是调度 SLA |
| STO 全部 | 无 | 缺失 | 当前无存储计算产品/服务 |

### 4. 数据治理

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| DQ 规则模板 | DGP quality rules | 部分 | 规则 CRUD，无模板 |
| DQ 规则配置 | DGP quality rules | 已实现 | 规则配置 |
| DQ 质量任务 | DGP execute | 已实现 | 规则执行 |
| DQ 检查结果 | DGP checks | 已实现 | 检查历史 |
| DQ 质量评分 | DGP asset summary | 部分 | 有摘要 |
| DQ 质量告警 | 无 | 缺失 | 无告警 |
| DQ 问题闭环 | 无 | 缺失 | 无闭环 |
| DQ 质量报告 | DGP trend/overview | 部分 | 趋势/概览，不是报告 |
| LIN 表级血缘 | DGP lineage | 已实现 | 表级 |
| LIN 字段级血缘 | DGP column-lineage | 已实现 | 字段级 |
| LIN SQL 分析 | DGP parse-sql | 已实现 | SQL 解析 |
| LIN 影响分析 | DGP impact | 已实现 | 影响分析 |
| LIN 链路查询 | DGP graph/hierarchy | 已实现 | 图/层级 |
| LIN 手工补录 | DGP createLineage | 已实现 | 手工创建 |
| LIN 血缘版本 | 无 | 缺失 | 无版本 |
| SEC 分类分级 | DGP classify | 部分 | 自动分类 |
| SEC 敏感识别 | DGP scan-data | 已实现 | 敏感扫描 |
| SEC 脱敏规则 | DGP masking | 已实现 | 脱敏策略/预览 |
| SEC 行级权限 | DGP permissions | 部分 | 通用权限，非行级 |
| SEC 列级权限 | DGP permissions | 部分 | 通用权限，非列级 |
| SEC 访问申请 | DGP access-requests | 已实现 | 申请 |
| SEC 审批 | DGP approve | 已实现 | 审批 |
| SEC 审计 | DGP audit-logs | 已实现 | 审计查询 |
| LIF 保留策略 | DGP lifecycle policies | 已实现 | 策略 |
| LIF 冷热分层 | DGP tiering | 已实现 | 分层执行/分布 |
| LIF 归档 | DGP lifecycle | 部分 | 执行记录，归档细节有限 |
| LIF 销毁 | DGP destructions | 已实现 | 销毁/审批 |
| LIF 执行记录 | DGP executions | 已实现 | 执行记录 |
| LIF 成本分析 | 无 | 缺失 | 无成本 |

### 5. 指标与分析

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| MET 指标分类 | DAN metrics | 部分 | 通用分类 |
| MET 指标定义 | DAN metrics | 已实现 | 指标 CRUD |
| MET 计算公式 | DAN metrics | 部分 | 有定义，无完整公式模型 |
| MET 取数规则 | DAN metrics | 部分 | AI SQL/执行 |
| MET 统计维度 | DAN dimensions | 部分 | 报表维度 |
| MET 时间粒度 | 无 | 缺失 | 无独立时间粒度 |
| MET 指标版本 | 无 | 缺失 | 无版本 |
| MET 指标审批 | 无 | 缺失 | 无审批 |
| MET 指标值 | DAN values | 已实现 | 指标值 |
| MET 语义模型 | 无 | 缺失 | 无语义模型 |
| MET 指标血缘 | 无 | 缺失 | 无指标血缘 |
| RPT 报表目录 | DAN reports | 已实现 | 报表目录 |
| RPT 报表设计 | DAN reports | 部分 | 配置式 |
| RPT 自助分析 | 无 | 缺失 | 无自助分析 |
| RPT 看板 | DAN cards | 部分 | 卡片 |
| RPT 下钻 | DAN drill | 已实现 | 下钻 |
| RPT 导出 | 无 | 缺失 | 无导出 |
| RPT 订阅 | 无 | 缺失 | 无订阅 |
| RPT 报表血缘 | 无 | 缺失 | 无血缘 |

### 6. 数据服务与市场

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| DS 数据 API 定义 | DSP apis | 已实现 | API 定义 |
| DS API 发布 | DSP publish/offline | 已实现 | 发布/下线 |
| DS API 版本 | 无 | 缺失 | 无版本 |
| DS 订阅申请 | DSP subscriptions | 已实现 | 订阅 |
| DS 配额 | 无 | 缺失 | 无配额 |
| DS 限流 | 无 | 缺失 | 无限流 |
| DS 鉴权 | DSP API Key | 已实现 | Key 鉴权 |
| DS 调用审计 | DSP logs | 部分 | 调用日志 |
| DS SDK/文档 | 无 | 缺失 | 无 SDK/文档 |
| MKT 数据产品 | DAPP | 骨架 | 无业务 |
| MKT 产品上架 | DAPP | 骨架 | 无业务 |
| MKT 产品目录 | DAPP | 骨架 | 无业务 |
| MKT 订阅 | DAPP | 骨架 | 无业务 |
| MKT 审批 | DAPP | 骨架 | 无业务 |
| MKT 计量 | DAPP | 骨架 | 无业务 |
| MKT 计费 | DAPP | 骨架 | 无业务 |
| MKT 评价 | DAPP | 骨架 | 无业务 |

### 7. AI 与知识

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| KNO 知识分类 | ai-knowledge | 部分 | 现有知识服务 |
| KNO 业务术语 | ai-knowledge | 部分 | 需补术语模型 |
| KNO 指标解释 | ai-knowledge | 部分 | 可结合指标 |
| KNO 标准说明 | ai-knowledge | 部分 | 需结合 DGP |
| KNO 案例 | ai-knowledge | 部分 | 需补案例 |
| KNO 变更记录 | ai-knowledge | 部分 | 需补 |
| KNO 同义词 | ai-knowledge | 部分 | 需补 |
| KNO WeKnora 同步 | ai-knowledge | 部分 | 有 WeKnora 客户端 |
| AI 对话 | ai-workbench | 已实现 | 工作台 |
| AI 任务 | ai-workbench | 已实现 | 任务 |
| AI Prompt 模板 | ai-workbench | 部分 | 需补 |
| AI RAG | ai-knowledge | 部分 | 知识检索 |
| AI 报表生成 | ai-workbench/analytics | 部分 | 已有接口 |
| AI 报表下钻 | ai-workbench/analytics | 部分 | 已有接口 |
| AI 审核 | 无 | 缺失 | 无审核 |
| AI 反馈 | 无 | 缺失 | 无反馈 |
| AI 评测 | 无 | 缺失 | 无评测 |
| MGW 模型供应商 | ai-model-gateway | 部分 | 需补 |
| MGW 模型路由 | ai-model-gateway | 部分 | 需补 |
| MGW API Key | ai-model-gateway | 部分 | 需补 |
| MGW 流式输出 | ai-model-gateway | 部分 | 需补 |
| MGW 限流 | ai-model-gateway | 部分 | 需补 |
| MGW 重试 | ai-model-gateway | 部分 | 需补 |
| MGW Token 用量 | ai-model-gateway | 部分 | 需补 |

### 8. 平台与运维

| 导图模块 | 当前落点 | 状态 | 说明 |
|---|---|---|---|
| TC 任务实例 | DPM task-center | 已实现 | 实例 |
| TC 任务状态 | DPM task-center | 已实现 | 状态 |
| TC 任务日志 | DPM task-center | 已实现 | 日志 |
| TC 重试 | DPM task-center | 已实现 | 重试 |
| TC 取消 | DPM task-center | 已实现 | 取消 |
| TC 任务依赖 | DPM task-center | 部分 | DAG/依赖有限 |
| TC 任务日历 | 无 | 缺失 | 无日历 |
| TC 告警 | 无 | 缺失 | 无告警 |
| TC SLA | DPM operations | 部分 | 工单 SLA，不是任务 SLA |
| OPS 运维总览 | DPM operations | 已实现 | dashboard |
| OPS 告警 | 无 | 缺失 | 无告警中心 |
| OPS 工单 | DPM operations | 已实现 | 工单 |
| OPS SLA | DPM operations | 已实现 | SLA |
| OPS 值班 | 无 | 缺失 | 无值班 |
| OPS 运营分析 | DPM usage-stats | 部分 | 使用统计 |
| OPS 成本 | 无 | 缺失 | 无成本 |
| SYS 用户 | platform-auth/system | 已实现 | 用户 |
| SYS 角色 | platform-auth/system | 已实现 | 角色 |
| SYS 租户 | 无 | 缺失 | 无租户 |
| SYS 组织 | 部分 | 部分 | 部门字段 |
| SYS 菜单 | platform-system | 已实现 | 菜单 |
| SYS 字典 | platform-system/common | 已实现 | 字典 |
| SYS 参数 | platform-system | 部分 | 配置 |
| SYS 通知 | 无 | 缺失 | 无通知 |
| SYS 审计 | 部分 | 部分 | 安全审计，不是系统审计 |
| OBS 服务监控 | 无 | 缺失 | 无 |
| OBS 任务监控 | 无 | 缺失 | 无 |
| OBS 日志 | 无 | 缺失 | 无 |
| OBS 链路 | 无 | 缺失 | 无 |
| OBS 指标 | 无 | 缺失 | 无 |
| OBS 告警 | 无 | 缺失 | 无 |

---

## 五、结构性差异

### 1. 导图按能力域，产品按交付边界

```text
导图：标准与模型
  STD -> 当前 DGP
  MDL -> 当前 DPP

导图：数据工程
  INT -> 当前 DAP
  DEV -> 当前 DPP
  SCH -> 当前 DPM
  STO -> 当前无
```

这不是简单改名，需要明确“能力域 owner”和“产品 owner”两张表。

### 2. 两个明确缺失域

```text
STO 数据存储与计算
OBS 可观测与告警
```

当前没有任何产品或服务承接。

### 3. 两个骨架产品

```text
MDM 主数据管理 -> asset-mdm 只有状态接口
MKT 数据市场 -> app-market 只有状态接口
```

### 4. 文档与实际产品边界不一致

`document/PRODUCT_MAP.md` 仍出现：

```text
dam-catalog
dam-quality
dam-lineage
dam_metadata
```

这些是旧模块命名，不是当前产品名/服务名。该文档需要更新，否则会和新产品文档冲突。

---

## 六、建议

### P0：先定边界

1. 保留 8 个交付产品编码，不按导图一级域重命名。
2. 增加“能力域 -> 产品 -> 服务”映射表。
3. 明确 STO、OBS 归属：
   - STO 归 DPP 还是新独立产品；
   - OBS 归 DPM 还是 BASE。
4. 更新 `PRODUCT_MAP.md`，删除旧 `dam-*` 命名。

### P1：补产品缺口

```text
DAM：数据契约、总览、数据地图
MDM：主数据域、实体、匹配合并、黄金记录、分发
DGP：质量告警/闭环/报告、标准版本、行/列权限、血缘版本、成本
DAP：CDC、文件/API/消息、增量位点、数据校验
DPP：主题域、逻辑/物理模型、审批、DDL、UDF、资源组
DAN：指标版本/审批/语义/血缘、报表设计/自助/导出/订阅
DSP：API 版本、配额、限流、SDK/文档
DAPP：数据市场/应用市场真实业务
DPM：OBS、调度补数/日历/SLA、值班/成本
```

### P2：交付

```text
STO 和 OBS 如果确认要做，需要新增服务、数据库 schema、端口、产品清单和文档。
否则应在产品范围中明确声明“不在本期范围”，避免导图与交付物不一致。
```

---

## 七、结论

```text
导图覆盖 8 个能力域、189 个叶子能力。
当前产品基本覆盖 DAM、DGP、DAN、DSP 的主干；
DAP、DPP 是基础版；
DPM 覆盖平台运维主干；
DAPP 和 MDM 仍是骨架；
STO、OBS 没有对应产品/服务。
```

最关键的不是“产品数量对不上”，而是：

```text
能力域 owner 与产品 owner 没有形成一张正式映射表；
导图里的 189 个能力，当前只对主干做了实现，深度和闭环仍有明显缺口。
```
