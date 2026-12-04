<template>
  <div class="ops-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">任务运维</h2>
        <p class="page-desc">任务日历与任务告警。</p>
      </div>
      <el-tag type="success" effect="plain">DPM / TC</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="任务日历" name="calendars">
        <el-table :data="calendars" size="small" border>
          <el-table-column prop="calendar_code" label="编码" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="timezone" label="时区" />
          <el-table-column prop="workdays" label="工作日" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="任务告警" name="alerts">
        <el-table :data="alerts" size="small" border>
          <el-table-column prop="task_name" label="任务" />
          <el-table-column prop="severity" label="级别" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="message" label="消息" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button v-if="row.status === 'OPEN'" size="small" @click="resolve(row.id)">关闭</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { taskOpsApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('calendars')
const calendars = ref<any[]>([])
const alerts = ref<any[]>([])
async function load() {
  const [c, a] = await Promise.all([taskOpsApi.calendars(), taskOpsApi.alerts()])
  calendars.value = c.data || []
  alerts.value = a.data || []
}
async function resolve(id: number) { await taskOpsApi.resolveAlert(id); ElMessage.success('已关闭'); await load() }
onMounted(load)
</script>
<style scoped>
.ops-page { padding: 4px 0; }
</style>
