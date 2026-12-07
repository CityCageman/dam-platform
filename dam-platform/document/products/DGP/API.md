# DGP API 契约

Base URL：`/api`（经网关）

## 鉴权

```http
token: <JWT>
```

登录接口：`POST /api/auth/login`。除登录/公钥外，网关要求 token。

## 统一响应

```json
{"code":200,"message":"success","data":{}}
```

## 网关路由

- `/api/standard/**`
- `/api/quality/**`
- `/api/security/**`
- `/api/lifecycle/**`
- `/api/lineage/**`

## 端点清单（129 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| governance-lifecycle | GET | `/api/lifecycle/cost-forecast` |
| governance-lifecycle | GET | `/api/lifecycle/cost-summary` |
| governance-lifecycle | GET | `/api/lifecycle/costs` |
| governance-lifecycle | POST | `/api/lifecycle/costs` |
| governance-lifecycle | GET | `/api/lifecycle/destructions` |
| governance-lifecycle | POST | `/api/lifecycle/destructions` |
| governance-lifecycle | PUT | `/api/lifecycle/destructions/{id}/approve` |
| governance-lifecycle | GET | `/api/lifecycle/execution-records` |
| governance-lifecycle | GET | `/api/lifecycle/executions` |
| governance-lifecycle | GET | `/api/lifecycle/policies` |
| governance-lifecycle | POST | `/api/lifecycle/policies` |
| governance-lifecycle | PUT | `/api/lifecycle/policies` |
| governance-lifecycle | GET | `/api/lifecycle/policies/{id}/candidates` |
| governance-lifecycle | POST | `/api/lifecycle/policies/{id}/execute` |
| governance-lifecycle | GET | `/api/lifecycle/tiering/distribution` |
| governance-lifecycle | POST | `/api/lifecycle/tiering/execute` |
| governance-lineage | POST | `/api/lineage` |
| governance-lineage | POST | `/api/lineage/ai-lineage` |
| governance-lineage | GET | `/api/lineage/calc-dependency` |
| governance-lineage | GET | `/api/lineage/column-lineage` |
| governance-lineage | POST | `/api/lineage/column-lineage` |
| governance-lineage | GET | `/api/lineage/fields` |
| governance-lineage | GET | `/api/lineage/fields/page` |
| governance-lineage | POST | `/api/lineage/fk-lineage` |
| governance-lineage | GET | `/api/lineage/graph/{assetId:\}` |
| governance-lineage | GET | `/api/lineage/hierarchy` |
| governance-lineage | GET | `/api/lineage/impact/{assetId:\}` |
| governance-lineage | POST | `/api/lineage/ingest` |
| governance-lineage | GET | `/api/lineage/page/{nodeId:\}` |
| governance-lineage | POST | `/api/lineage/parse-sql` |
| governance-lineage | GET | `/api/lineage/report-parsers` |
| governance-lineage | POST | `/api/lineage/report-sql` |
| governance-lineage | GET | `/api/lineage/search` |
| governance-lineage | GET | `/api/lineage/sources` |
| governance-lineage | POST | `/api/lineage/sources` |
| governance-lineage | PUT | `/api/lineage/sources` |
| governance-lineage | DELETE | `/api/lineage/sources/{id}` |
| governance-lineage | GET | `/api/lineage/versions` |
| governance-lineage | POST | `/api/lineage/versions` |
| governance-lineage | GET | `/api/lineage/versions/{id}` |
| governance-lineage | GET | `/api/lineage/versions/{id}/diff/{otherId}` |
| governance-lineage | GET | `/api/lineage/{assetId:\}` |
| governance-lineage | DELETE | `/api/lineage/{id}` |
| governance-quality | GET | `/api/quality/alerts` |
| governance-quality | POST | `/api/quality/alerts` |
| governance-quality | POST | `/api/quality/alerts/{id}/resolve` |
| governance-quality | GET | `/api/quality/assets/{tableId}/summary` |
| governance-quality | GET | `/api/quality/checks/{ruleId}` |
| governance-quality | GET | `/api/quality/closure-report` |
| governance-quality | GET | `/api/quality/closure-report/export` |
| governance-quality | GET | `/api/quality/issues` |
| governance-quality | POST | `/api/quality/issues` |
| governance-quality | GET | `/api/quality/issues/overdue` |
| governance-quality | POST | `/api/quality/issues/{id}/assign` |
| governance-quality | POST | `/api/quality/issues/{id}/close` |
| governance-quality | GET | `/api/quality/overview` |
| governance-quality | GET | `/api/quality/rule-templates` |
| governance-quality | POST | `/api/quality/rule-templates` |
| governance-quality | GET | `/api/quality/rule-templates/{id}/apply` |
| governance-quality | POST | `/api/quality/rule-templates/{id}/instantiate` |
| governance-quality | POST | `/api/quality/rules` |
| governance-quality | PUT | `/api/quality/rules` |
| governance-quality | POST | `/api/quality/rules/execute-all` |
| governance-quality | GET | `/api/quality/rules/search` |
| governance-quality | DELETE | `/api/quality/rules/{id}` |
| governance-quality | POST | `/api/quality/rules/{ruleId}/execute` |
| governance-quality | GET | `/api/quality/sla-config` |
| governance-quality | PUT | `/api/quality/sla-config/{severity}` |
| governance-quality | POST | `/api/quality/sla/run` |
| governance-quality | GET | `/api/quality/trend` |
| governance-security | GET | `/api/security/access-requests` |
| governance-security | POST | `/api/security/access-requests` |
| governance-security | POST | `/api/security/access-requests/{id}/approve` |
| governance-security | GET | `/api/security/audit-logs` |
| governance-security | GET | `/api/security/check-permission` |
| governance-security | POST | `/api/security/classify` |
| governance-security | GET | `/api/security/data-policies` |
| governance-security | POST | `/api/security/data-policies` |
| governance-security | POST | `/api/security/data-policies/apply` |
| governance-security | DELETE | `/api/security/data-policies/{id}` |
| governance-security | PUT | `/api/security/data-policies/{id}` |
| governance-security | GET | `/api/security/masking-policies` |
| governance-security | POST | `/api/security/masking-policies` |
| governance-security | GET | `/api/security/masking/algorithms` |
| governance-security | POST | `/api/security/masking/preview` |
| governance-security | GET | `/api/security/pending-requests` |
| governance-security | GET | `/api/security/permissions` |
| governance-security | POST | `/api/security/permissions` |
| governance-security | PUT | `/api/security/permissions` |
| governance-security | DELETE | `/api/security/permissions/{id}` |
| governance-security | POST | `/api/security/scan-data` |
| governance-security | GET | `/api/security/sensitive-rules` |
| governance-security | POST | `/api/security/sensitive-rules` |
| governance-standard | POST | `/api/standard` |
| governance-standard | POST | `/api/standard/auto-validate` |
| governance-standard | GET | `/api/standard/categories` |
| governance-standard | POST | `/api/standard/categories` |
| governance-standard | DELETE | `/api/standard/categories/{id}` |
| governance-standard | PUT | `/api/standard/categories/{id}` |
| governance-standard | GET | `/api/standard/coverage` |
| governance-standard | GET | `/api/standard/deviations` |
| governance-standard | PUT | `/api/standard/deviations/{id}/resolve` |
| governance-standard | POST | `/api/standard/mappings` |
| governance-standard | DELETE | `/api/standard/mappings/{id}` |
| governance-standard | GET | `/api/standard/naming-rules` |
| governance-standard | POST | `/api/standard/naming-rules` |
| governance-standard | POST | `/api/standard/naming-rules/audit` |
| governance-standard | POST | `/api/standard/naming-rules/validate` |
| governance-standard | DELETE | `/api/standard/naming-rules/{id}` |
| governance-standard | GET | `/api/standard/search` |
| governance-standard | POST | `/api/standard/values` |
| governance-standard | DELETE | `/api/standard/values/{id}` |
| governance-standard | PUT | `/api/standard/values/{id}` |
| governance-standard | DELETE | `/api/standard/{id}` |
| governance-standard | GET | `/api/standard/{id}` |
| governance-standard | PUT | `/api/standard/{id}` |
| governance-standard | POST | `/api/standard/{id}/approve` |
| governance-standard | POST | `/api/standard/{id}/archive` |
| governance-standard | POST | `/api/standard/{id}/publish` |
| governance-standard | GET | `/api/standard/{standardId}/versions` |
| governance-standard | POST | `/api/standard/{standardId}/versions` |
| governance-standard | GET | `/api/standard/{standardId}/versions/pending-approvals` |
| governance-standard | POST | `/api/standard/{standardId}/versions/{versionId}/approve` |
| governance-standard | GET | `/api/standard/{standardId}/versions/{versionId}/diff/{otherVersionId}` |
| governance-standard | POST | `/api/standard/{standardId}/versions/{versionId}/publish` |
| governance-standard | POST | `/api/standard/{standardId}/versions/{versionId}/reject` |
| governance-standard | POST | `/api/standard/{standardId}/versions/{versionId}/rollback` |
| governance-standard | GET | `/api/standard/{stdId}/mappings` |
| governance-standard | GET | `/api/standard/{stdId}/values` |

## 跨产品调用

- DAM `/api/catalog/lineage-data/**`：血缘表/字段查询
- DAM `/api/catalog/assets/**`：资产读取
- DPM `/api/operations/tickets`：整改工单

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
