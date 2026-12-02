# 产品化交付确认单

> 核对时间：2026-12-02  
> 核对依据：当前仓库代码、`products/`、`document/`、`docs/`、各服务 `application.yml`、网关配置

## 已生成的产品文档

每个产品目录 `document/products/<CODE>/` 包含：

```text
PRODUCT_DESIGN.md
API.md
openapi.yaml
DEPLOYMENT.md
CONFIGURATION.md
```

产品包构建时会把该目录复制到 `docs/`。

---

## 一、7 项确认结论

| 序号 | 确认项 | 结论 |
|---:|---|---|
| 1 | 所有产品可分开部署 | **部分具备** |
| 2 | 所有产品前端页面单独 | **部分具备** |
| 3 | 产品功能边界清晰 | **基本清晰，仍有运行时依赖** |
| 4 | 产品设计文档齐全 | 基础版，PRD 深化待补 |
| 5 | API 接口文档齐全 | 路径级契约，字段级 schema 待补 |
| 6 | 部署文档齐全 | 每产品基础 runbook 已补齐 |
| 7 | 功能配置文档齐全 | 每产品配置手册已补齐 |

---

## 二、逐项说明

## 1. 所有产品是否可分开部署

### 结论

**工程上可以分产品构建和启动，但还不能说全部生产就绪。**

### 已经具备

```text
products/asset       DAM
products/platform    DPM
products/access      DAP
products/governance  DGP
products/processing  DPP
products/service     DSP
products/analytics   DAN
products/app         DAPP
products/base        BASE
```

每个产品都有：

```text
product.yaml
backend 服务清单
独立数据库实例
数据库 bootstrap
前端源码
前端构建产物
systemd unit
安装/卸载/健康检查/回滚脚本
```

已经实际验证：

```text
8 个产品分别使用自己的数据库启动
DAM 2/2 UP
DPM 5/5 UP
DAP 1/1 UP
DGP 5/5 UP
DPP 2/2 UP
DSP 1/1 UP
DAN 2/2 UP
DAPP 2/2 UP
```

### 仍然不足

```text
1. 产品包需要按最新安全改动重新构建
2. DGP/DPP/DAN/DPM 仍有运行时 API 依赖：
   DGP -> DAM / DPM
   DPP -> DAM
   DAN -> DAM
   DPM -> DAM
3. DAPP 目前是服务骨架，不是完整业务产品
4. 每个产品库仍包含共享 dam_dpm 身份表
5. 正式 Linux systemd 安装未在真实环境验证
```

### 判断

```text
独立构建、独立安装、独立启动：具备
完整功能独立运行：部分具备
DAPP/MDM：未达到完整业务产品
```

---

## 2. 所有产品前端页面是否单独

### 结论

**每个产品有独立源码目录、独立构建产物、独立登录入口和独立首页；但登录页仍复用同一套 Vue 布局。**

### 独立源码

```text
products/asset/frontend-src
products/platform/frontend-src
products/access/frontend-src
products/governance/frontend-src
products/processing/frontend-src
products/service/frontend-src
products/analytics/frontend-src
products/app/frontend-src
```

每个目录都有：

```text
VITE_PRODUCT_CODE
独立 package.json
独立 vite.config.ts
独立 src/
.env.production
```

### 独立构建

```text
codebase/frontend/dist-products/DAM
DPM
DAP
DGP
DPP
DSP
DAN
DAPP
```

### 独立登录和首页

| 产品 | 登录 | 首页 |
|---|---|---|
| DAM | `/login` | `/catalog` |
| DPM | `/login` | `/operations` |
| DAP | `/login` | `/integration` |
| DGP | `/login` | `/quality` |
| DPP | `/login` | `/models` |
| DSP | `/login` | `/data-service` |
| DAN | `/login` | `/reports` |
| DAPP | `/login` | `/app-home` |

### 仍然不足

```text
1. 登录页组件是同一套 Login.vue，按产品注入品牌名，不是完全不同的视觉实现
2. 产品前端源码是同一 monorepo 物化复制，不是独立 Git 仓库
3. 产品包里的前端 dist 需要重新构建到最新
4. DAPP 的 /app-home 目前是简单骨架
```

### 判断

```text
独立产物：有
独立路由白名单：有
独立品牌/首页：有
完全独立前端仓库/remote：尚未
```

---

## 3. 各产品功能边界是否清晰

### 结论

**模块和数据库边界基本清晰，但仍存在运行时 API 依赖和两个骨架产品。**

### 清晰的边界

```text
Maven 产品间直接依赖：0
Java 跨产品 import：0
独立数据库实例：8 个
独立 schema：按产品拆分
产品清单声明 requiresProducts
```

### 产品边界

| 产品 | 服务 | 数据库 |
|---|---|---|
| DAM | asset-catalog、asset-mdm | `dam_asset` |
| DPM | portal、system、task、scheduler、operations | `dam_platform` |
| DAP | access-integration | `dam_access` |
| DGP | standard、quality、security、lifecycle、lineage | `dam_governance` |
| DPP | processing-develop、processing-model | `dam_processing` |
| DSP | service-api | `dam_service` |
| DAN | analytics-metric、analytics-report | `dam_analytics` |
| DAPP | app-studio、app-market | `dam_app` |

### 仍不清晰或未完成

```text
DAPP：服务骨架，业务功能未实现
asset-mdm：只有状态接口，主数据业务未实现
DGP lineage：nodeMeta 为空实现，部分层级按表名前缀推断
产品间运行时依赖：
  DGP -> DAM / DPM
  DPP -> DAM
  DAN -> DAM
  DPM -> DAM
共享身份：每个产品库都有 dam_dpm
```

### 判断

```text
代码模块边界：清晰
数据库边界：基本清晰
业务功能边界：部分清晰
DAPP/MDM/lineage：未完成
```

---

## 4. 各产品产品设计文档是否齐全

### 结论

**不齐全。**

### 已有文档

```text
document/PRODUCT_ARCHITECTURE_FULL.md
document/PRODUCT_DEPLOYMENT_ARCHITECTURE.md
document/PRODUCT_DEPLOYMENT_SOLUTION.md
document/PRODUCT_MAP.md
document/ROLE_ENTITLEMENT.md
document/SCHEMA_CONTRACT.md
document/NAMING_CONVENTION.md
document/产品化重构方案.md
document/数据库表结构清单.md
document/元数据管理模块表结构清单.md
document/SECURITY_AUDIT.md
document/SECURITY_FIX_STATUS.md
```

### 缺失

```text
每个产品一份 PRD：
  目标用户
  业务场景
  功能清单
  页面流程
  角色权限
  验收标准
  非功能需求

每个产品一份功能设计：
  领域模型
  状态机
  关键流程
  API 契约
  数据模型

每个产品一份发布说明
```

### 判断

```text
总体架构文档：有
单产品完整产品设计文档：没有
```

---

## 5. 各产品 API 接口文档是否齐全

### 结论

**不齐全。**

### 已有

```text
document/PRODUCT_ARCHITECTURE_FULL.md
  包含网关路由表和产品 API 路由概览

service-api 内部有 OpenAPI 相关代码
根 POM 有 knife4j 版本管理
```

### 缺失

```text
每个产品独立 OpenAPI/Swagger 文档
每个接口的请求参数/响应结构/错误码
鉴权要求
分页/排序/过滤说明
示例请求/响应
内部服务 API 文档
版本变更记录
```

### 当前接口规模

```text
Controller 数量：41 个
网关路由：覆盖 8 个产品
```

仅靠 `PRODUCT_ARCHITECTURE_FULL` 的路由表，不能作为完整 API 契约使用。

### 判断

```text
路由级 API 概览：有
接口级完整 API 文档：没有
```

---

## 6. 各产品部署文档是否齐全

### 结论

**部分具备，通用部署说明有，逐产品手册不齐全。**

### 已有

```text
products/README.md
document/PRODUCT_ARCHITECTURE_FULL.md
document/PRODUCT_DEPLOYMENT_ARCHITECTURE.md
document/PRODUCT_DEPLOYMENT_SOLUTION.md
deploy/部署操作文档.md
deploy/生产部署方案_2台_麒麟V10.md
deploy/systemd/env.conf.example
deploy/.env.example
products/build-product.sh
products/build-frontend.sh
```

### 每个产品包内已有

```text
bin/install-product.sh
bin/start.sh
bin/stop.sh
bin/health.sh
bin/migrate.sh
bin/bootstrap-db.sh
bin/create-db.sh
bin/serve-frontend.sh
bin/install-systemd.sh
bin/uninstall-systemd.sh
bin/rollback.sh
bin/uninstall.sh
```

### 缺失

```text
每个产品一份独立部署手册：
  服务器要求
  端口清单
  数据库实例创建
  初始化管理员
  Nginx 配置
  systemd 安装
  升级步骤
  回滚步骤
  卸载步骤
  验证命令
  常见故障
```

### 判断

```text
通用部署文档：有
每产品独立 runbook：不完整
```

---

## 7. 各产品功能配置文档是否齐全

### 结论

**不齐全。**

### 已有

```text
application.yml 各服务配置
deploy/.env.example
deploy/systemd/env.conf.example
PRODUCT_ARCHITECTURE_FULL 配置项章节
product.yaml 服务/数据库/路由清单
```

### 缺失

```text
每个产品的完整配置表：
  必填/可选
  默认值
  安全要求
  示例
  是否可热更新

每个产品的功能开关说明
每个产品的角色/权限配置说明
每个产品的数据库初始化/演示数据说明
每个产品的第三方依赖配置说明
```

### 判断

```text
零散配置项：有
产品级配置手册：没有
```

---

## 三、最终矩阵

| 项目 | 状态 | 是否可对外说“完成” |
|---|---|---|
| 分产品部署 | 部分 | 否 |
| 独立前端页面 | 部分 | 否 |
| 功能边界 | 基本 | 基本可以 |
| 产品设计文档 | 缺失 | 否 |
| API 接口文档 | 缺失 | 否 |
| 部署文档 | 部分 | 否 |
| 功能配置文档 | 缺失 | 否 |

---

## 四、建议补齐顺序

### P0

```text
1. 重新构建 8 个产品包，确保最新安全改动进入包
2. 为每个产品补一份部署 runbook
3. 生成每个产品的 OpenAPI 文档
```

### P1

```text
4. 为每个产品补 PRD/功能设计/验收标准
5. 为每个产品补配置手册
6. 补 DAPP 和 asset-mdm 的真实功能
```

### P2

```text
7. 把前端源码拆成真正独立仓库或 Module Federation remote
8. 消除 DGP/DPP/DAN/DPM 对 DAM 的运行时依赖
9. 把 dam_dpm 身份表从产品库进一步下沉/共享化
```
