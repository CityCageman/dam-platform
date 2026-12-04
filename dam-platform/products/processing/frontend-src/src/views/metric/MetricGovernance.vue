<template>
  <div class="gov-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">指标治理</h2>
        <p class="page-desc">指标版本、审批和指标血缘。</p>
      </div>
      <el-tag type="success" effect="plain">DAN / MET</el-tag>
    </div>
    <el-form inline>
      <el-form-item label="指标 ID"><el-input-number v-model="metricId" :min="1" /></el-form-item>
      <el-form-item><el-button type="primary" @click="loadVersions">查看版本</el-button></el-form-item>
    </el-form>
    <el-tabs v-model="tab">
      <el-tab-pane label="版本" name="versions">
        <el-table :data="versions" size="small" border>
          <el-table-column prop="version" label="版本" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="definition_json" label="定义" show-overflow-tooltip />
          <el-table-column prop="created_at" label="创建时间" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button v-if="row.status === 'DRAFT'" size="small" @click="approve(row.id)">通过</el-button>
              <el-button v-if="row.status === 'DRAFT'" size="small" @click="reject(row.id)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="待审批" name="pending">
        <el-table :data="pending" size="small" border>
          <el-table-column prop="metric_id" label="指标" />
          <el-table-column prop="version_id" label="版本 ID" />
          <el-table-column prop="comment" label="说明" />
          <el-table-column prop="created_at" label="提交时间" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="血缘" name="lineage">
        <el-table :data="lineage" size="small" border>
          <el-table-column prop="source_type" label="来源类型" />
          <el-table-column prop="source_id" label="来源 ID" />
          <el-table-column prop="source_name" label="来源名称" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { metricGovernanceApi } from '@/api'
import { ElMessage } from 'element-plus'
const metricId = ref(1)
const tab = ref('versions')
const versions = ref<any[]>([])
const pending = ref<any[]>([])
const lineage = ref<any[]>([])
async function loadVersions() {
  const [v, l] = await Promise.all([metricGovernanceApi.versions(metricId.value), metricGovernanceApi.lineage(metricId.value)])
  versions.value = v.data || []
  lineage.value = l.data || []
}
async function loadPending() { const r = await metricGovernanceApi.pending(); pending.value = r.data || [] }
async function approve(id: number) { await metricGovernanceApi.approve(id); ElMessage.success('已通过'); await loadVersions(); await loadPending() }
async function reject(id: number) { await metricGovernanceApi.reject(id); ElMessage.success('已驳回'); await loadVersions(); await loadPending() }
onMounted(async () => { await loadVersions(); await loadPending() })
</script>
<style scoped>
.gov-page { padding: 4px 0; }
</style>
