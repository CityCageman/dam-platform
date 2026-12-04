<template>
  <div class="storage-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">数据存储与计算</h2>
        <p class="page-desc">DAM 资产存储资源、计算资源、湖仓表、配额与冷热分层。</p>
      </div>
      <el-tag type="success" effect="plain">DAM / STO</el-tag>
    </div>
    <el-row :gutter="16" class="stats">
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.storageResources || 0 }}</b><span>存储资源</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.computeResources || 0 }}</b><span>计算资源</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.lakehouseTables || 0 }}</b><span>湖仓表</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.usedCapacityGb || 0 }}</b><span>已用容量 GB</span></div></el-card></el-col>
    </el-row>
    <el-tabs v-model="tab">
      <el-tab-pane label="存储资源" name="resources">
        <el-table :data="resources" size="small" border><el-table-column prop="name" label="名称" /><el-table-column prop="resource_type" label="类型" /><el-table-column prop="endpoint" label="端点" /><el-table-column prop="capacity_gb" label="容量 GB" /><el-table-column prop="used_gb" label="已用 GB" /><el-table-column prop="status" label="状态" /><el-table-column label="操作"><template #default="{ row }"><el-button v-if="String(row.endpoint || '').startsWith('file:')" size="small" @click="scan(row.id)">扫描容量</el-button></template></el-table-column></el-table>
      </el-tab-pane>
      <el-tab-pane label="计算资源" name="compute">
        <el-table :data="compute" size="small" border><el-table-column prop="name" label="名称" /><el-table-column prop="engine" label="引擎" /><el-table-column prop="queue_name" label="队列" /><el-table-column prop="max_slots" label="最大槽位" /><el-table-column prop="used_slots" label="已用槽位" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="湖仓表" name="tables">
        <el-table :data="tables" size="small" border><el-table-column prop="table_name" label="表名" /><el-table-column prop="database_name" label="库" /><el-table-column prop="storage_format" label="格式" /><el-table-column prop="data_layer" label="分层" /><el-table-column prop="row_count" label="行数" /><el-table-column prop="size_gb" label="大小 GB" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="配额" name="quotas">
        <el-table :data="quotas" size="small" border><el-table-column prop="resource_type" label="类型" /><el-table-column prop="resource_name" label="资源" /><el-table-column prop="quota_gb" label="配额 GB" /><el-table-column prop="used_gb" label="已用 GB" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { storageApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('resources')
const overview = ref<any>({})
const resources = ref<any[]>([])
const compute = ref<any[]>([])
const tables = ref<any[]>([])
const quotas = ref<any[]>([])
async function scan(id: number) { const r = await storageApi.scanResource(id); ElMessage.success(`容量 ${r.data.capacityGb}GB / 已用 ${r.data.usedGb}GB`); const res = await storageApi.resources(); resources.value = res.data || [] }
onMounted(async () => {
  const [o, r, c, t, q] = await Promise.all([
    storageApi.overview(), storageApi.resources(), storageApi.compute(), storageApi.tables(), storageApi.quotas()
  ])
  overview.value = o.data || {}
  resources.value = r.data || []
  compute.value = c.data || []
  tables.value = t.data || []
  quotas.value = q.data || []
})
</script>
<style scoped>
.storage-page { padding: 4px 0; }
.stats { margin-bottom: 16px; }
.stat b { display: block; font-size: 26px; }
.stat span { color: #6b7280; font-size: 12px; }
</style>
