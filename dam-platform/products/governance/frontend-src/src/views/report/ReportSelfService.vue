<template>
  <div class="self-page">
    <div class="page-head">
      <div><h2 class="page-title">自助分析</h2><p class="page-desc">SQL 自助查询与报表血缘。</p></div>
      <el-tag type="success" effect="plain">DAN / RPT</el-tag>
    </div>
    <el-form label-width="100px">
      <el-form-item label="数据源 ID"><el-input-number v-model="dataSourceId" :min="1" /></el-form-item>
      <el-form-item label="SQL"><el-input v-model="sql" type="textarea" :rows="6" placeholder="SELECT ..." /></el-form-item>
      <el-form-item><el-button type="primary" :loading="loading" @click="run">执行</el-button></el-form-item>
    </el-form>
    <el-table v-if="columns.length" :data="rows" size="small" border>
      <el-table-column v-for="c in columns" :key="c" :prop="c" :label="c" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { ref } from 'vue'
import { reportSelfServiceApi } from '@/api'
import { ElMessage } from 'element-plus'
const dataSourceId = ref(1)
const sql = ref('SELECT 1 AS demo')
const columns = ref<string[]>([])
const rows = ref<any[]>([])
const loading = ref(false)
async function run() {
  loading.value = true
  try {
    const r: any = await reportSelfServiceApi.query({ dataSourceId: dataSourceId.value, sql: sql.value, limit: 500 })
    columns.value = r.data?.columns || []
    rows.value = r.data?.rows || []
  } catch (e: any) { ElMessage.error(e.message || '执行失败') } finally { loading.value = false }
}
</script>
<style scoped>
.self-page { padding: 4px 0; }
</style>
