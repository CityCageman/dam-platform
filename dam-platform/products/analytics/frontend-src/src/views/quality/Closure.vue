<template>
  <div class="closure-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">质量闭环</h2>
        <p class="page-desc">质量告警、整改问题、责任人和关闭记录。</p>
      </div>
      <div><el-button size="small" @click="exportReport">导出 CSV</el-button><el-tag type="warning" effect="plain">DGP / DQ</el-tag></div>
    </div>
    <el-row :gutter="16" class="stats">
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ report.openAlerts || 0 }}</b><span>未关闭告警</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ report.openIssues || 0 }}</b><span>未关闭问题</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ report.resolvedAlerts || 0 }}</b><span>已关闭告警</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ report.closedIssues || 0 }}</b><span>已关闭问题</span></div></el-card></el-col>
    </el-row>
    <el-tabs v-model="tab">
      <el-tab-pane label="质量告警" name="alerts">
        <el-table :data="alerts" size="small" border>
          <el-table-column prop="rule_name" label="规则" />
          <el-table-column prop="message" label="告警内容" show-overflow-tooltip />
          <el-table-column prop="severity" label="级别" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="created_at" label="时间" />
          <el-table-column label="操作"><template #default="{ row }"><el-button v-if="row.status === 'OPEN'" size="small" @click="resolveAlert(row.id)">关闭告警</el-button></template></el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="整改问题" name="issues">
        <el-table :data="issues" size="small" border>
          <el-table-column prop="title" label="问题" />
          <el-table-column prop="assignee" label="责任人" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="created_at" label="创建时间" />
          <el-table-column prop="closed_at" label="关闭时间" />
          <el-table-column label="操作"><template #default="{ row }"><el-button v-if="row.status !== 'CLOSED'" size="small" @click="closeIssue(row.id)">关闭问题</el-button></template></el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { qualityClosureApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('alerts')
const report = ref<any>({})
const alerts = ref<any[]>([])
const issues = ref<any[]>([])
async function load() {
  const [r, a, i] = await Promise.all([qualityClosureApi.report(), qualityClosureApi.alerts(), qualityClosureApi.issues()])
  report.value = r.data || {}
  alerts.value = a.data || []
  issues.value = i.data || []
}
async function exportReport() { const r: any = await qualityClosureApi.exportReport(); const url = URL.createObjectURL(new Blob([r.data])); const a = document.createElement('a'); a.href = url; a.download = 'quality-closure.csv'; a.click(); URL.revokeObjectURL(url) }
async function resolveAlert(id: number) { await qualityClosureApi.resolveAlert(id); ElMessage.success('已关闭'); await load() }
async function closeIssue(id: number) { await qualityClosureApi.closeIssue(id); ElMessage.success('已关闭'); await load() }
onMounted(load)
</script>
<style scoped>
.closure-page { padding: 4px 0; }
.stats { margin-bottom: 16px; }
.stat b { display: block; font-size: 26px; }
.stat span { color: #6b7280; font-size: 12px; }
</style>
