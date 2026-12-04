<template>
  <div class="sql-page">
    <div class="page-head">
      <div><h2 class="page-title">SQL 编辑器</h2><p class="page-desc">复用已发布任务的只读数据源执行临时 SQL。</p></div>
      <el-tag type="success" effect="plain">DPP / DEV</el-tag>
    </div>
    <el-form inline>
      <el-form-item label="任务 ID"><el-input-number v-model="taskId" :min="1" /></el-form-item>
      <el-form-item><el-button type="primary" :loading="running" @click="run">执行</el-button></el-form-item>
    </el-form>
    <el-input v-model="sql" type="textarea" :rows="8" placeholder="SELECT ..." />
    <el-table v-if="columns.length" :data="rows" size="small" border style="margin-top:12px">
      <el-table-column v-for="c in columns" :key="c.name" :prop="c.name" :label="c.name" />
    </el-table>
    <div v-if="elapsed" class="muted">行数：{{ rows.length }}，耗时：{{ elapsed }}ms</div>
  </div>
</template>
<script setup lang="ts">
import { ref } from 'vue'
import { devApi } from '@/api'
import { ElMessage } from 'element-plus'
const taskId = ref(1)
const sql = ref('SELECT 1 AS demo')
const columns = ref<any[]>([])
const rows = ref<any[]>([])
const elapsed = ref(0)
const running = ref(false)
async function run() {
  running.value = true
  try {
    const r: any = await devApi.executeSql(taskId.value, sql.value)
    columns.value = r.data?.columns || []
    rows.value = r.data?.rows || []
    elapsed.value = r.data?.elapsedMs || 0
  } catch (e: any) { ElMessage.error(e.message || '执行失败') } finally { running.value = false }
}
</script>
<style scoped>
.sql-page { padding: 4px 0; }
.muted { margin-top: 8px; color: #6b7280; }
</style>
