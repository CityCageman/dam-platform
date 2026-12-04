<template>
  <div class="ops-gov">
    <div class="page-head">
      <div>
        <h2 class="page-title">运维治理</h2>
        <p class="page-desc">值班、告警和成本分析。</p>
      </div>
      <el-tag type="success" effect="plain">DPM / OPS</el-tag>
    </div>
    <el-row :gutter="16" class="stats">
      <el-col :md="8"><el-card shadow="never"><div class="stat"><b>{{ summary.totalCost || 0 }}</b><span>总成本</span></div></el-card></el-col>
      <el-col :md="8"><el-card shadow="never"><div class="stat"><b>{{ alerts.length }}</b><span>告警</span></div></el-card></el-col>
      <el-col :md="8"><el-card shadow="never"><div class="stat"><b>{{ oncall.length }}</b><span>值班记录</span></div></el-card></el-col>
    </el-row>
    <el-tabs v-model="tab">
      <el-tab-pane label="值班" name="oncall">
        <el-table :data="oncall" size="small" border>
          <el-table-column prop="team_name" label="团队" />
          <el-table-column prop="person_name" label="人员" />
          <el-table-column prop="start_time" label="开始" />
          <el-table-column prop="end_time" label="结束" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="告警" name="alerts">
        <el-table :data="alerts" size="small" border>
          <el-table-column prop="title" label="标题" />
          <el-table-column prop="severity" label="级别" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="source" label="来源" />
          <el-table-column label="操作"><template #default="{ row }"><el-button v-if="row.status === 'OPEN'" size="small" @click="resolve(row.id)">关闭</el-button></template></el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="成本" name="costs">
        <el-table :data="costs" size="small" border>
          <el-table-column prop="resource_type" label="资源" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="period" label="周期" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { operationsGovernanceApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('oncall')
const oncall = ref<any[]>([])
const alerts = ref<any[]>([])
const costs = ref<any[]>([])
const summary = ref<any>({})
async function load() {
  const [o, a, c, s] = await Promise.all([operationsGovernanceApi.oncall(), operationsGovernanceApi.alerts(), operationsGovernanceApi.costs(), operationsGovernanceApi.costSummary()])
  oncall.value = o.data || []
  alerts.value = a.data || []
  costs.value = c.data || []
  summary.value = s.data || {}
}
async function resolve(id: number) { await operationsGovernanceApi.resolveAlert(id); ElMessage.success('已关闭'); await load() }
onMounted(load)
</script>
<style scoped>
.ops-gov { padding: 4px 0; }
.stats { margin-bottom: 16px; }
.stat b { display: block; font-size: 26px; }
.stat span { color: #6b7280; font-size: 12px; }
</style>
