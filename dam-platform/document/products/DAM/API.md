# DAM API 契约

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

- `/api/catalog/**`
- `/api/mdm/**`
- `/api/storage/**`

## 端点清单（198 个）

| 服务 | 方法 | 路径 |
|---|---|---|
| asset-catalog | POST | `/api/catalog/assets` |
| asset-catalog | PUT | `/api/catalog/assets` |
| asset-catalog | POST | `/api/catalog/assets/ai-classify` |
| asset-catalog | POST | `/api/catalog/assets/ai-classify/async` |
| asset-catalog | POST | `/api/catalog/assets/exact-count/{assetId}` |
| asset-catalog | POST | `/api/catalog/assets/import/csv` |
| asset-catalog | POST | `/api/catalog/assets/import/excel` |
| asset-catalog | POST | `/api/catalog/assets/recalc-security` |
| asset-catalog | POST | `/api/catalog/assets/refresh-counts` |
| asset-catalog | GET | `/api/catalog/assets/search` |
| asset-catalog | GET | `/api/catalog/assets/{assetId}/categories` |
| asset-catalog | PUT | `/api/catalog/assets/{assetId}/categories` |
| asset-catalog | GET | `/api/catalog/assets/{assetId}/fields` |
| asset-catalog | GET | `/api/catalog/assets/{assetId}/ratings` |
| asset-catalog | GET | `/api/catalog/assets/{assetId}/tags` |
| asset-catalog | POST | `/api/catalog/assets/{assetId}/tags` |
| asset-catalog | DELETE | `/api/catalog/assets/{assetId}/tags/{tagId}` |
| asset-catalog | GET | `/api/catalog/assets/{assetId}/versions` |
| asset-catalog | GET | `/api/catalog/assets/{assetId}/versions/compare` |
| asset-catalog | DELETE | `/api/catalog/assets/{id}` |
| asset-catalog | GET | `/api/catalog/assets/{id}` |
| asset-catalog | GET | `/api/catalog/assets/{id}/360` |
| asset-catalog | GET | `/api/catalog/business-metadata/summary` |
| asset-catalog | GET | `/api/catalog/categories` |
| asset-catalog | POST | `/api/catalog/categories` |
| asset-catalog | PUT | `/api/catalog/categories` |
| asset-catalog | DELETE | `/api/catalog/categories/{id}` |
| asset-catalog | GET | `/api/catalog/category-domains` |
| asset-catalog | GET | `/api/catalog/category-domains/all` |
| asset-catalog | GET | `/api/catalog/category-types` |
| asset-catalog | GET | `/api/catalog/collections` |
| asset-catalog | POST | `/api/catalog/collections` |
| asset-catalog | GET | `/api/catalog/collections/compare/{idA}/{idB}` |
| asset-catalog | GET | `/api/catalog/collections/{id}` |
| asset-catalog | POST | `/api/catalog/config` |
| asset-catalog | PUT | `/api/catalog/config` |
| asset-catalog | GET | `/api/catalog/config/{configType}` |
| asset-catalog | GET | `/api/catalog/config/{configType}/tree` |
| asset-catalog | DELETE | `/api/catalog/config/{id}` |
| asset-catalog | GET | `/api/catalog/contracts` |
| asset-catalog | POST | `/api/catalog/contracts` |
| asset-catalog | GET | `/api/catalog/contracts/{id}` |
| asset-catalog | PUT | `/api/catalog/contracts/{id}` |
| asset-catalog | POST | `/api/catalog/contracts/{id}/archive` |
| asset-catalog | POST | `/api/catalog/contracts/{id}/publish` |
| asset-catalog | POST | `/api/catalog/contracts/{id}/validate` |
| asset-catalog | GET | `/api/catalog/contracts/{id}/versions` |
| asset-catalog | GET | `/api/catalog/data-map` |
| asset-catalog | POST | `/api/catalog/data-map/edges` |
| asset-catalog | PUT | `/api/catalog/data-map/layout/{assetId}` |
| asset-catalog | GET | `/api/catalog/dict-types` |
| asset-catalog | GET | `/api/catalog/dict-types/page` |
| asset-catalog | POST | `/api/catalog/dict/data` |
| asset-catalog | PUT | `/api/catalog/dict/data` |
| asset-catalog | DELETE | `/api/catalog/dict/data/{id}` |
| asset-catalog | POST | `/api/catalog/dict/type` |
| asset-catalog | PUT | `/api/catalog/dict/type` |
| asset-catalog | DELETE | `/api/catalog/dict/type/{id}` |
| asset-catalog | GET | `/api/catalog/dict/{typeCode}` |
| asset-catalog | GET | `/api/catalog/dict/{typeCode}/all` |
| asset-catalog | GET | `/api/catalog/dict/{typeCode}/page` |
| asset-catalog | GET | `/api/catalog/discovery/public-key` |
| asset-catalog | POST | `/api/catalog/discovery/register` |
| asset-catalog | POST | `/api/catalog/discovery/scan` |
| asset-catalog | POST | `/api/catalog/discovery/schemas` |
| asset-catalog | POST | `/api/catalog/discovery/sync-fields` |
| asset-catalog | POST | `/api/catalog/discovery/sync-fields/confirm` |
| asset-catalog | GET | `/api/catalog/favorites` |
| asset-catalog | DELETE | `/api/catalog/favorites/{assetId}` |
| asset-catalog | POST | `/api/catalog/favorites/{assetId}` |
| asset-catalog | PUT | `/api/catalog/fields` |
| asset-catalog | GET | `/api/catalog/fields/comment-dict` |
| asset-catalog | POST | `/api/catalog/internal/ai/annotate` |
| asset-catalog | POST | `/api/catalog/internal/ai/apply-annotation` |
| asset-catalog | POST | `/api/catalog/internal/ai/apply-classification` |
| asset-catalog | POST | `/api/catalog/internal/ai/classify` |
| asset-catalog | GET | `/api/catalog/lineage-data/search-columns` |
| asset-catalog | GET | `/api/catalog/lineage-data/search-tables` |
| asset-catalog | GET | `/api/catalog/lineage-data/source-systems` |
| asset-catalog | GET | `/api/catalog/lineage-data/table-layers` |
| asset-catalog | GET | `/api/catalog/lineage-data/table-name/{id}` |
| asset-catalog | POST | `/api/catalog/lineage/ai-recognize` |
| asset-catalog | POST | `/api/catalog/lineage/ai-recognize-tables` |
| asset-catalog | POST | `/api/catalog/metadata/ai-annotate` |
| asset-catalog | POST | `/api/catalog/metadata/ai-annotate/async` |
| asset-catalog | GET | `/api/catalog/metadata/business/{assetId}` |
| asset-catalog | GET | `/api/catalog/metadata/data-source-schema-stats` |
| asset-catalog | GET | `/api/catalog/metadata/data-sources` |
| asset-catalog | POST | `/api/catalog/metadata/ext` |
| asset-catalog | POST | `/api/catalog/metadata/ext/batch` |
| asset-catalog | DELETE | `/api/catalog/metadata/ext/{id}` |
| asset-catalog | GET | `/api/catalog/metadata/layer-overview` |
| asset-catalog | POST | `/api/catalog/metadata/management` |
| asset-catalog | GET | `/api/catalog/metadata/related/{assetId}` |
| asset-catalog | GET | `/api/catalog/metadata/schemas` |
| asset-catalog | GET | `/api/catalog/metadata/tables` |
| asset-catalog | GET | `/api/catalog/metadata/tables/{tableId}` |
| asset-catalog | POST | `/api/catalog/metadata/tables/{tableId}/ai-annotate` |
| asset-catalog | GET | `/api/catalog/metadata/technical/{assetId}` |
| asset-catalog | GET | `/api/catalog/navigation` |
| asset-catalog | GET | `/api/catalog/overview` |
| asset-catalog | POST | `/api/catalog/ratings` |
| asset-catalog | POST | `/api/catalog/report-data/asset-categories` |
| asset-catalog | GET | `/api/catalog/report-data/asset-categories/{assetId}` |
| asset-catalog | GET | `/api/catalog/report-data/asset-category-paths` |
| asset-catalog | GET | `/api/catalog/report-data/asset-comments` |
| asset-catalog | GET | `/api/catalog/report-data/asset-domain-ids/{assetId}` |
| asset-catalog | GET | `/api/catalog/report-data/asset-ids-for-domains` |
| asset-catalog | GET | `/api/catalog/report-data/assets` |
| asset-catalog | POST | `/api/catalog/report-data/assets/upsert` |
| asset-catalog | GET | `/api/catalog/report-data/assets/{id}` |
| asset-catalog | POST | `/api/catalog/report-data/assets/{id}/delete` |
| asset-catalog | GET | `/api/catalog/report-data/category-by-code` |
| asset-catalog | GET | `/api/catalog/report-data/data-source/{id}` |
| asset-catalog | GET | `/api/catalog/report-data/domains` |
| asset-catalog | POST | `/api/catalog/report-data/knowledge/search` |
| asset-catalog | GET | `/api/catalog/report-data/metrics` |
| asset-catalog | GET | `/api/catalog/report-data/tables` |
| asset-catalog | GET | `/api/catalog/report-data/visible-domains` |
| asset-catalog | GET | `/api/catalog/roles` |
| asset-catalog | GET | `/api/catalog/roles/{roleId}/subject-domains` |
| asset-catalog | GET | `/api/catalog/scan-jobs` |
| asset-catalog | GET | `/api/catalog/scan-jobs/{id}` |
| asset-catalog | GET | `/api/catalog/source-systems` |
| asset-catalog | POST | `/api/catalog/source-systems` |
| asset-catalog | PUT | `/api/catalog/source-systems` |
| asset-catalog | DELETE | `/api/catalog/source-systems/{id}` |
| asset-catalog | GET | `/api/catalog/tags` |
| asset-catalog | POST | `/api/catalog/tags` |
| asset-catalog | DELETE | `/api/catalog/tags/{id}` |
| asset-mdm | GET | `/api/mdm/distributions` |
| asset-mdm | POST | `/api/mdm/distributions` |
| asset-mdm | GET | `/api/mdm/domains` |
| asset-mdm | POST | `/api/mdm/domains` |
| asset-mdm | DELETE | `/api/mdm/domains/{id}` |
| asset-mdm | PUT | `/api/mdm/domains/{id}` |
| asset-mdm | GET | `/api/mdm/entities` |
| asset-mdm | POST | `/api/mdm/entities` |
| asset-mdm | DELETE | `/api/mdm/entities/{id}` |
| asset-mdm | PUT | `/api/mdm/entities/{id}` |
| asset-mdm | GET | `/api/mdm/golden-records` |
| asset-mdm | POST | `/api/mdm/golden-records` |
| asset-mdm | POST | `/api/mdm/golden-records/merge` |
| asset-mdm | PUT | `/api/mdm/golden-records/{id}` |
| asset-mdm | GET | `/api/mdm/golden-records/{id}/versions` |
| asset-mdm | POST | `/api/mdm/match` |
| asset-mdm | GET | `/api/mdm/match-rules` |
| asset-mdm | POST | `/api/mdm/match-rules` |
| asset-mdm | DELETE | `/api/mdm/match-rules/{id}` |
| asset-mdm | GET | `/api/mdm/overview` |
| asset-mdm | GET | `/api/mdm/quality/overview` |
| asset-mdm | GET | `/api/mdm/review-queue` |
| asset-mdm | POST | `/api/mdm/review-queue/{id}/decide` |
| asset-mdm | GET | `/api/mdm/sources` |
| asset-mdm | POST | `/api/mdm/sources` |
| asset-mdm | DELETE | `/api/mdm/sources/{id}` |
| asset-mdm | PUT | `/api/mdm/sources/{id}` |
| asset-mdm | GET | `/api/mdm/status` |
| asset-storage | GET | `/api/storage/compute` |
| asset-storage | POST | `/api/storage/compute` |
| asset-storage | GET | `/api/storage/compute-resources` |
| asset-storage | POST | `/api/storage/compute-resources` |
| asset-storage | DELETE | `/api/storage/compute-resources/{id}` |
| asset-storage | PUT | `/api/storage/compute-resources/{id}` |
| asset-storage | DELETE | `/api/storage/compute/{id}` |
| asset-storage | PUT | `/api/storage/compute/{id}` |
| asset-storage | GET | `/api/storage/file-scans` |
| asset-storage | POST | `/api/storage/file-scans` |
| asset-storage | GET | `/api/storage/lakehouse/tables` |
| asset-storage | POST | `/api/storage/lakehouse/tables` |
| asset-storage | DELETE | `/api/storage/lakehouse/tables/{id}` |
| asset-storage | PUT | `/api/storage/lakehouse/tables/{id}` |
| asset-storage | GET | `/api/storage/lakehouse/tables/{id}/partitions` |
| asset-storage | POST | `/api/storage/lakehouse/tables/{id}/scan` |
| asset-storage | POST | `/api/storage/lakehouse/tables/{id}/small-files/archive` |
| asset-storage | PUT | `/api/storage/lakehouse/tables/{id}/tier` |
| asset-storage | GET | `/api/storage/overview` |
| asset-storage | GET | `/api/storage/quotas` |
| asset-storage | POST | `/api/storage/quotas` |
| asset-storage | PUT | `/api/storage/quotas/{id}` |
| asset-storage | GET | `/api/storage/resources` |
| asset-storage | POST | `/api/storage/resources` |
| asset-storage | DELETE | `/api/storage/resources/{id}` |
| asset-storage | PUT | `/api/storage/resources/{id}` |
| asset-storage | POST | `/api/storage/resources/{id}/scan` |
| asset-storage | GET | `/api/storage/resources/{resourceId}/quota` |
| asset-storage | PUT | `/api/storage/resources/{resourceId}/quota` |
| asset-storage | POST | `/api/storage/resources/{resourceId}/quota/check` |
| asset-storage | GET | `/api/storage/status` |
| asset-storage | GET | `/api/storage/tables` |
| asset-storage | POST | `/api/storage/tables` |
| asset-storage | DELETE | `/api/storage/tables/{id}` |
| asset-storage | PUT | `/api/storage/tables/{id}` |
| asset-storage | GET | `/api/storage/tables/{id}/partitions` |
| asset-storage | POST | `/api/storage/tables/{id}/partitions` |
| asset-storage | POST | `/api/storage/tiering/execute` |
| asset-storage | GET | `/api/storage/tiering/policies` |
| asset-storage | POST | `/api/storage/tiering/policies` |

## 跨产品调用

- 无必需跨产品 API

> `openapi.yaml` 是路径级契约骨架；请求/响应字段需在后续版本补全。
