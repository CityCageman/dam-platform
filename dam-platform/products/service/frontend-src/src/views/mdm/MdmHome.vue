<template>
  <div class="mdm-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">主数据管理</h2>
        <p class="page-desc">主数据域、实体、来源、匹配规则、黄金记录与分发。</p>
      </div>
      <el-tag type="success" effect="plain">DAM / MDM</el-tag>
    </div>
    <el-row :gutter="16" class="stats">
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.domains || 0 }}</b><span>主数据域</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.entities || 0 }}</b><span>实体</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.goldenRecords || 0 }}</b><span>黄金记录</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.distributions || 0 }}</b><span>分发任务</span></div></el-card></el-col>
    </el-row>
    <el-tabs v-model="tab">
      <el-tab-pane label="主数据域" name="domains">
        <el-table :data="domains" size="small" border>
          <el-table-column prop="code" label="编码" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="实体" name="entities">
        <el-table :data="entities" size="small" border>
          <el-table-column prop="code" label="编码" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="table_name" label="物理表" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="黄金记录" name="golden">
        <el-table :data="goldenRecords" size="small" border>
          <el-table-column prop="business_key" label="业务主键" />
          <el-table-column prop="data_json" label="合并数据" show-overflow-tooltip />
          <el-table-column prop="version" label="版本" />
          <el-table-column prop="updated_at" label="更新时间" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="来源" name="sources">
        <el-table :data="sources" size="small" border>
          <el-table-column prop="source_system" label="来源系统" />
          <el-table-column prop="source_table" label="来源表" />
          <el-table-column prop="match_keys" label="匹配键" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="分发" name="distributions">
        <el-table :data="distributions" size="small" border>
          <el-table-column prop="golden_record_id" label="黄金记录" />
          <el-table-column prop="target_system" label="目标系统" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="created_at" label="时间" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { mdmApi } from '@/api'
const tab = ref('domains')
const overview = ref<any>({})
const domains = ref<any[]>([])
const entities = ref<any[]>([])
const goldenRecords = ref<any[]>([])
const sources = ref<any[]>([])
const distributions = ref<any[]>([])
onMounted(async () => {
  const [o, d, e, g, s, dist] = await Promise.all([
    mdmApi.overview(), mdmApi.domains(), mdmApi.entities(), mdmApi.goldenRecords(), mdmApi.sources(), mdmApi.distributions()
  ])
  overview.value = o.data || {}
  domains.value = d.data || []
  entities.value = e.data || []
  goldenRecords.value = g.data || []
  sources.value = s.data || []
  distributions.value = dist.data || []
})
</script>
<style scoped>
.mdm-page { padding: 4px 0; }
.stats { margin-bottom: 16px; }
.stat b { display: block; font-size: 26px; }
.stat span { color: #6b7280; font-size: 12px; }
</style>
