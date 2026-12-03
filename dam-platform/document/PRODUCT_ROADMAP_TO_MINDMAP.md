# 从当前产品到 XMind 目标架构的工作路线图

> 目标输入：`数据中台结构.xmind`（8 个能力域、189 个叶子能力）  
> 当前基线：8 个交付产品 + AI 能力包  
> 当前缺口：`document/MINDMAP_PRODUCT_GAP.md`

---

## 一、先给结论

实现导图目标，不是“把 8 个产品改个名”，而是要完成四类工作：

```text
1. 定边界：能力域 owner、产品 owner、服务 owner、数据 owner
2. 补能力：STO、OBS、MDM、MKT 从 0/骨架到可用
3. 做深度：现有产品大量能力只是“部分实现”，需要补闭环
4. 做交付：API、前端、部署、测试、文档、运维全部产品化
```

粗略工作量：

```text
当前团队 8-12 人：约 9-12 个月
当前团队 5-6 人：约 15-20 个月
其中 STO/OBS 涉及基础设施选型，不能按普通 CRUD 估算
```

---

## 二、目标能力域与产品归属建议

建议保留现有 8 个产品编码，不新增第 9、第 10 个产品；把导图的 STO、OBS 作为现有产品下的新服务：

| 能力域 | 产品归属 | 新增/补齐服务 |
|---|---|---|
| 数据资产与主数据 | DAM | asset-catalog、asset-mdm 扩展 |
| 标准与模型 | DGP（STD）+ DPP（MDL） | governance-standard、processing-model 扩展 |
| 数据工程 | DAP（INT）+ DPP（DEV）+ DAM（STO）+ DPM（SCH） | access-integration、processing-develop、新增 asset-storage（DAM）、platform-scheduler |
| 数据治理 | DGP | governance-quality/security/lifecycle/lineage 扩展 |
| 指标与分析 | DAN | analytics-metric、analytics-report 扩展 |
| 数据服务与市场 | DSP（DS）+ DAPP（MKT） | service-api、app-market 扩展 |
| AI 与知识 | AI 能力包 | ai-knowledge、ai-workbench、ai-model-gateway 扩展 |
| 平台与运维 | DPM | platform-*、新增 platform-observability |

### 为什么不建议为每个能力域新建产品

```text
导图是能力域，不是交付产品；
STO 和 OBS 更适合作为 DPP/DPM 的内部能力服务；
否则会新增两套前端、网关、认证、数据库和交付包，产品化成本翻倍。
```

如果商业上必须独立售卖，再升级为独立产品编码，但先按“产品内服务”做，保留拆分余地。

---

## 三、工作包分解

## WP0 架构与边界治理

**周期：3-4 周**

### 工作

```text
1. 建立 189 项能力台账
   能力域 / 二级模块 / 叶子能力 / owner 产品 / owner 服务 / 状态 / 目标版本

2. 明确三类边界
   能力域边界
   产品边界
   服务/数据库边界

3. 明确 STO、OBS 归属
   STO -> DAM（确认）
   OBS -> DPM（建议，待确认）

4. 明确跨产品契约
   DAM 资产/元数据 API
   DPM 工单/SLA API
   AI 知识/模型 API

5. 更新旧文档
   PRODUCT_MAP.md 删除 dam-* 旧命名
   产品清单、服务目录、端口表、schema 表同步

6. 定义 Definition of Done
   每个能力必须有：API、页面、权限、数据模型、测试、文档、部署验证
```

### 交付物

```text
capability-ownership.csv
product-service-map.md
product-data-map.md
cross-product-contract.md
product-roadmap.md
```

### 验收

```text
189 个叶子能力 100% 有 owner
没有“无主能力”
没有“一个能力两个产品都声称负责”
```

---

## WP1 平台基础与交付底座

**周期：4-6 周**

### 工作

```text
1. 统一租户/组织模型
   当前只有部门字段，导图要求租户、组织、用户、角色完整模型

2. 统一权限模型
   菜单权限、按钮权限、数据权限、行/列权限
   当前角色判断仍是硬编码角色编码

3. 统一 API 规范
   OpenAPI 字段级 schema
   错误码
   分页/排序/过滤
   幂等
   审计字段

4. 统一网关
   路由、限流、CORS、JWT introspection
   多产品路由聚合

5. 统一前端壳
   产品切换、登录、导航、权限、主题
   各产品独立构建和独立部署

6. 统一可观测基础
   日志、指标、链路、告警规范
   为 OBS 产品提供底座
```

### 验收

```text
新增一个产品只需要：服务 + 前端 + 产品清单 + 数据库，不需要改网关核心代码
```

---

## WP2 DAM + MDM

**周期：MDM 8-10 周，DAM 深化 4-6 周**

### DAM 补齐

```text
资产总览
数据地图
数据契约
业务元数据
数据源目录增强
资产搜索/详情/版本/收藏/评价已有，补完整闭环
```

### MDM 从骨架到可用

```text
主数据域
实体模型
主数据接入
匹配与合并
黄金记录
主数据分发
主数据质量
主数据版本
```

### 技术工作

```text
新增/扩展表：
  dam_dam.mdm_domain
  dam_dam.mdm_entity
  dam_dam.mdm_entity_field
  dam_dam.mdm_source
  dam_dam.mdm_match_rule
  dam_dam.mdm_golden_record
  dam_dam.mdm_distribution
  dam_dam.mdm_version

新增服务/接口：
  asset-mdm 从状态接口扩展为完整 CRUD + 匹配 + 合并 + 分发

前端：
  /mdm
  /mdm/domains
  /mdm/entities
  /mdm/matching
  /mdm/golden-records
  /mdm/distribution
```

### 验收场景

```text
从两个来源系统接入同一患者/科室主数据
匹配出重复记录
合并生成黄金记录
分发到下游
保留版本和变更记录
```

---

## WP3 DAP 数据接入

**周期：6-8 周**

### 补齐

```text
CDC 实时同步
文件接入
API 接入
消息接入
字段映射
增量位点
数据校验
同步监控/告警
```

### 技术工作

```text
连接器 SPI：
  connector-jdbc
  connector-file
  connector-api
  connector-mq
  connector-cdc

新增表：
  dam_dap.integration_connector
  dam_dap.integration_mapping
  dam_dap.integration_checkpoint
  dam_dap.integration_validation
  dam_dap.integration_alert

服务：
  access-integration 扩展，必要时拆 integration-cdc / integration-file
```

### 验收

```text
至少完成 JDBC 批量 + 文件 + API 三类接入闭环；
CDC 若依赖 Debezium/Flink，需要单独做技术选型。
```

---

## WP4 DPP 数据工程

**周期：10-12 周**

### MDL 模型体系

```text
主题域
逻辑模型
物理模型
数仓分层
模型变更
模型审批
DDL 管理
```

### DEV 开发能力

```text
SQL 开发
脚本开发
任务编排
开发调试
版本管理
发布管理
UDF 管理
资源组
```

### STO 存储与计算

```text
存储资源
计算资源
湖仓表
分区管理
小文件治理
冷热分层
资源配额
```

### 关键技术决策

```text
STO 不是 CRUD：
  需要决定底层是 Spark / Trino / Flink / Doris / Iceberg / Hive 中的哪些
  还是只做元数据管理和外部引擎接入
```

### 验收

```text
建主题域 -> 建逻辑模型 -> 生成物理模型/DDL -> 开发 SQL -> 调度执行 -> 产出湖仓表
```

---

## WP5 DGP 数据治理

**周期：8-10 周**

### 补齐

```text
STD：
  标准分类、数据元、码表、命名规范、标准版本

DQ：
  规则模板、质量告警、问题闭环、质量报告

LIN：
  血缘版本、链路查询增强

SEC：
  行级权限、列级权限、审批闭环

LIF：
  成本分析
```

### 验收

```text
一条质量规则失败 -> 告警 -> 生成整改工单 -> 闭环 -> 质量报告可查
```

---

## WP6 DAN 指标与分析

**周期：8-10 周**

### MET

```text
指标分类
指标版本
指标审批
语义模型
指标血缘
时间粒度
取数规则
```

### RPT

```text
报表设计
自助分析
看板
导出
订阅
报表血缘
```

### 验收

```text
指标定义 -> 审批 -> 发布 -> 报表引用 -> 下钻 -> 订阅推送 -> 血缘可追溯
```

---

## WP7 DSP + DAPP

**周期：DSP 4-6 周，DAPP 8-10 周**

### DSP

```text
API 版本
配额
限流
SDK/文档
调用审计增强
```

### DAPP

```text
数据产品
产品上架
产品目录
订阅
审批
计量
计费
评价
应用开发
应用市场
```

### 验收

```text
数据 API 发布 -> 上架数据市场 -> 用户订阅 -> 审批 -> 调用计量 -> 账单/评价
```

---

## WP8 DPM 平台与运维 + OBS

**周期：8-10 周**

### DPM 补齐

```text
调度补数
调度日历
调度 SLA
任务告警
值班
运营成本
租户/组织/通知/系统审计
```

### OBS 新建

```text
服务监控
任务监控
日志
链路
指标
告警
```

### 技术选型

```text
方案 A：Prometheus + Grafana + Loki + Tempo
方案 B：现有云监控/APM 接入
方案 C：自研 OBS 页面 + 对接外部监控
```

### 验收

```text
服务 DOWN、任务失败、慢 SQL、告警通知、值班响应形成闭环
```

---

## WP9 AI 与知识

**周期：6-8 周**

```text
知识分类/术语/同义词/案例/变更记录
AI Prompt 模板
AI 审核/反馈/评测
模型供应商/路由/API Key/流式/限流/重试/Token 用量
```

### 验收

```text
选择模型 -> 路由 -> 调用 -> 用量统计 -> 评测 -> 反馈
```

---

## WP10 产品化与交付

**周期：持续，最后 8 周集中收口**

```text
1. 每个产品独立仓库或 Module Federation remote
2. 每个产品独立前端、独立菜单、独立首页
3. 每个产品独立数据库、独立部署、独立升级
4. 每个产品 OpenAPI 字段级文档
5. 每个产品 PRD/验收/运维手册
6. 真实 Linux systemd 安装验证
7. 多产品共享 BASE 或分主机部署
8. CI/CD、自动化测试、安全扫描
```

---

## 四、阶段排期

| 阶段 | 内容 | 周期 | 关键产出 |
|---|---|---|---|
| P0 | 边界治理 | 3-4 周 | 189 项能力 owner、产品/服务/数据映射 |
| P1 | 基础与骨架补齐 | 8-10 周 | 租户权限、API 规范、MDM/MKT 骨架转 MVP |
| P2 | 数据工程与治理 | 12-16 周 | DAP/DPP/DGP 核心闭环 |
| P3 | 分析与服务市场 | 8-10 周 | DAN/DSP/DAPP |
| P4 | 平台运维与 OBS | 6-8 周 | DPM/OBS |
| P5 | 产品化收口 | 8 周 | 独立交付、文档、真实环境验证 |

### 团队建议

```text
架构/产品：2 人
后端：4-6 人
前端：2-3 人
数据/平台：2-3 人
测试/运维：2 人
合计：10-14 人
```

---

## 五、优先级

### P0 必须做

```text
能力台账和 owner
租户/权限
MDM MVP
DAPP 市场 MVP
STO/OBS 技术选型
API 字段级文档
独立部署验证
```

### P1 核心闭环

```text
DAP 文件/API 接入
DGP 质量告警/闭环
DPP 模型/DDL
DAN 指标版本/报表订阅
DSP 配额/限流
```

### P2 深度能力

```text
CDC
湖仓/资源组
成本分析
AI 评测
多租户
```

---

## 六、每项工作的统一验收标准

每个能力必须同时具备：

```text
1. 产品归属
2. 服务实现
3. 数据库 schema/表
4. API + OpenAPI 字段级契约
5. 前端页面/路由
6. 权限点
7. 审计日志
8. 单元/集成测试
9. 部署手册
10. 产品设计/验收文档
```

缺一项，不算“完成”。

---

## 七、最先启动的 10 件事

```text
1. 建 189 项能力台账
2. 定 STO/OBS 归属
3. 定租户/组织/权限模型
4. 定 MDM MVP 范围
5. 定 DAPP 市场 MVP 范围
6. 定 STO 技术选型
7. 定 OBS 技术选型
8. 定 API/错误码/分页规范
9. 选定第一个纵向切片：建议 MDM 或数据市场
10. 建立产品交付 Definition of Done
```

---

## 八、结论

```text
当前不是“差一些页面”，而是：
  2 个能力域缺失
  2 个产品骨架
  多个产品核心能力部分实现
  文档、API、部署仍需产品化

建议先做 3-4 周边界治理，再按 MDM/市场/接入/治理/分析/平台分阶段推进；
不要一开始同时铺开 189 项能力。
```
