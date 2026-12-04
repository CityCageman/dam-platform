# DPM 数据中台管理 产品设计

## 1. 产品定位

门户、系统配置、任务中心、调度与运维。

产品代码：`DPM`  
前端首页：`/operations`  
数据库：`dam_platform`  
运行时依赖：DAM  
可选依赖：无

## 2. 目标用户

- 平台管理员
- 运维人员
- 任务调度员
- 业务主管

## 3. 功能范围

- 产品中心/门户
- 系统菜单与配置
- 租户管理
- 系统通知
- 任务中心
- 任务日历
- 任务告警
- 调度 DAG
- 补数任务
- 调度日历
- 调度 SLA
- 调度资源组
- 运维工单、SLA、资产价值
- 运维值班
- 运维告警
- 运维成本
- 可观测与告警（基础 CRUD/查询）

## 4. 前端页面

```text
/login
/operations
```

产品前端路由白名单由 `src/config/product.ts` 控制，未授权路径会回到产品首页。

## 5. 后端服务

| 服务 | 端口 |
|---|---:|
| platform-portal | 8091 |
| platform-system | 8104 |
| platform-task-center | 8099 |
| platform-scheduler | 8096 |
| platform-operations | 8088 |
| platform-observability | 8110 |

## 6. 主要业务流程

1. 用户登录，获得 JWT。
2. 通过网关访问本产品 API。
3. 业务服务读写本产品数据库。
4. 需要其他产品能力时，通过 HTTP API 调用，不直接访问对方数据库。
5. 产品首页展示本产品核心工作台。

## 7. 功能边界

本产品负责：

```text
门户、系统配置、任务中心、调度与运维
```

不负责：

```text
其他产品的数据库
其他产品的前端页面
其他产品的业务写操作
```

## 8. 验收标准

- [ ] 产品可独立构建、安装、启动。
- [ ] 产品数据库只包含本产品 schema 和 `dam_dpm`。
- [ ] `/login` 可登录，登录后进入 `/operations`。
- [ ] 产品 API 经网关可访问，未登录返回 401。
- [ ] 直接访问业务端口默认不可从外部访问。
- [ ] 产品健康检查通过。

## 9. 已知限制

- 依赖 DAM 资产统计 API
- platform-observability 已有服务/任务/日志/链路/指标/告警基础接口，采集与告警执行待补
- 系统配置管理角色收敛为 super_admin/admin

## 10. 关联文档

- [API 契约](API.md)
- [部署手册](DEPLOYMENT.md)
- [配置手册](CONFIGURATION.md)
