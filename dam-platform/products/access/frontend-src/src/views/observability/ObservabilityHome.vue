<template>
  <div class="obs-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">可观测与告警</h2>
        <p class="page-desc">DPM 服务监控、任务监控、日志、链路、指标与告警。</p>
      </div>
      <div><el-button size="small" @click="collect">立即采集</el-button><el-button size="small" @click="evaluateAlerts">评估告警</el-button><el-button size="small" @click="collectLogs">采集日志</el-button><el-tag type="success" effect="plain">DPM / OBS</el-tag></div>
    </div>
    <el-row :gutter="16" class="stats">
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.services || 0 }}</b><span>服务</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.taskRuns || 0 }}</b><span>任务运行</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.logs || 0 }}</b><span>日志</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat alert"><b>{{ overview.openAlerts || 0 }}</b><span>未恢复告警</span></div></el-card></el-col>
    </el-row>
    <el-tabs v-model="tab">
      <el-tab-pane label="服务" name="services">
        <el-table :data="services" size="small" border>
          <el-table-column prop="service_name" label="服务" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="latency_ms" label="延迟 ms" />
          <el-table-column prop="error_rate" label="错误率" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="链路" name="traces">
        <el-form inline><el-form-item label="Trace ID"><el-input v-model="traceId" style="width:360px" /></el-form-item><el-form-item><el-button @click="loadTrace">查询</el-button></el-form-item></el-form>
        <el-table :data="traceRows" size="small" border row-key="span_id">
          <el-table-column prop="service_name" label="服务" />
          <el-table-column label="Span"><template #default="{ row }"><span :style="{ paddingLeft: (row.depth || 0) * 18 + 'px' }">{{ row.span_name }}</span></template></el-table-column>
          <el-table-column prop="status" label="状态" />
          <el-table-column label="耗时"><template #default="{ row }"><div class="duration-cell"><el-progress :percentage="pct(row.duration_ms)" :show-text="false" :stroke-width="8" /><span>{{ row.duration_ms }}ms</span></div></template></el-table-column>
          <el-table-column prop="span_id" label="Span ID" show-overflow-tooltip />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="告警规则" name="rules">
        <el-table :data="rules" size="small" border>
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="metric_name" label="指标" />
          <el-table-column prop="operator" label="操作符" />
          <el-table-column prop="threshold" label="阈值" />
          <el-table-column prop="severity" label="级别" />
          <el-table-column prop="enabled" label="启用" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="任务" name="tasks">
        <el-table :data="tasks" size="small" border>
          <el-table-column prop="task_name" label="任务" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="duration_ms" label="耗时 ms" />
          <el-table-column prop="started_at" label="开始时间" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="告警" name="alerts">
        <el-table :data="alerts" size="small" border>
          <el-table-column prop="title" label="标题" />
          <el-table-column prop="severity" label="级别" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="source" label="来源" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button v-if="row.status === 'OPEN'" size="small" @click="resolve(row.id)">恢复</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="日志" name="logs">
        <el-table :data="logs" size="small" border>
          <el-table-column prop="service_name" label="服务" />
          <el-table-column prop="log_level" label="级别" />
          <el-table-column prop="message" label="消息" />
          <el-table-column prop="occurred_at" label="时间" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { observabilityApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('services')
const overview = ref<any>({})
const services = ref<any[]>([])
const tasks = ref<any[]>([])
const logs = ref<any[]>([])
const alerts = ref<any[]>([])
const rules = ref<any[]>([])
const traceId = ref('')
const traceTree = ref<any[]>([])
const traceRows = ref<any[]>([])
const maxDuration = computed(() => Math.max(1, ...traceRows.value.map((x: any) => Number(x.duration_ms) || 0)))
const pct = (v: any) => Math.round((Number(v) || 0) / maxDuration.value * 100)
async function load() {
  const [o, s, t, l, a] = await Promise.all([
    observabilityApi.overview(), observabilityApi.services(), observabilityApi.tasks(), observabilityApi.logs(), observabilityApi.alerts()
  ])
  overview.value = o.data || {}
  services.value = s.data || []
  tasks.value = t.data || []
  logs.value = l.data || []
  alerts.value = a.data || []
  const ar = await observabilityApi.alertRules(); rules.value = ar.data || []
}
function flatten(nodes: any[], depth = 0): any[] { const out: any[] = []; for (const n of nodes || []) { out.push({ ...n, depth }); out.push(...flatten(n.children || [], depth + 1)) } return out }
async function loadTrace() { if (!traceId.value) return; const r = await observabilityApi.traceTree(traceId.value); traceTree.value = r.data || []; traceRows.value = flatten(traceTree.value) }
async function evaluateAlerts() { const r: any = await observabilityApi.evaluateAlerts(); ElMessage.success(`触发 ${r.data?.created || 0} 条告警`); await load() }
async function collectLogs() { const r: any = await observabilityApi.collectLogs(); ElMessage.success(`采集 ${r.data?.collected || 0} 行日志`); await load() }
async function collect() { const r: any = await observabilityApi.collect(); ElMessage.success(`采集 ${r.data?.collected || 0} 个目标`); await load() }
async function resolve(id: number) {
  await observabilityApi.resolveAlert(id)
  ElMessage.success('已恢复')
  await load()
}
onMounted(load)
</script>
<style scoped>
.duration-cell { display:flex; align-items:center; gap:8px; }
.duration-cell .el-progress { flex:1; }
.obs-page { padding: 4px 0; }
.stats { margin-bottom: 16px; }
.stat b { display: block; font-size: 26px; }
.stat span { color: #6b7280; font-size: 12px; }
.alert b { color: #d14343; }
</style>
