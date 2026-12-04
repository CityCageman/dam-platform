<template>
  <div class="ops-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">调度运维</h2>
        <p class="page-desc">补数任务、调度日历和调度 SLA。</p>
      </div>
      <el-tag type="success" effect="plain">DPM / SCH</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="补数" name="backfills">
        <el-table :data="backfills" size="small" border>
          <el-table-column prop="job_id" label="任务" />
          <el-table-column prop="start_date" label="开始日期" />
          <el-table-column prop="end_date" label="结束日期" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="created_by" label="创建人" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="调度日历" name="calendars">
        <el-table :data="calendars" size="small" border>
          <el-table-column prop="calendar_code" label="编码" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="timezone" label="时区" />
          <el-table-column prop="workdays" label="工作日" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="SLA" name="sla">
        <el-table :data="sla" size="small" border>
          <el-table-column prop="job_id" label="任务" />
          <el-table-column prop="expected_minutes" label="预期分钟" />
          <el-table-column prop="alert_channel" label="告警渠道" />
          <el-table-column prop="enabled" label="启用" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { schedulerOpsApi } from '@/api'
const tab = ref('backfills')
const backfills = ref<any[]>([])
const calendars = ref<any[]>([])
const sla = ref<any[]>([])
onMounted(async () => {
  const [b, c, s] = await Promise.all([schedulerOpsApi.backfills(), schedulerOpsApi.calendars(), schedulerOpsApi.sla()])
  backfills.value = b.data || []
  calendars.value = c.data || []
  sla.value = s.data || []
})
</script>
<style scoped>
.ops-page { padding: 4px 0; }
</style>
