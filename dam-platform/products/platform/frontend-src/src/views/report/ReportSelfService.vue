<template>
  <div class="self-page">
    <div class="page-head">
      <div><h2 class="page-title">自助分析</h2><p class="page-desc">SQL 自助查询与报表血缘。</p></div>
      <el-tag type="success" effect="plain">DAN / RPT</el-tag>
    </div>
    <el-form label-width="100px">
      <el-form-item label="查询名称"><el-input v-model="queryName" placeholder="保存时使用" /></el-form-item>
      <el-form-item label="数据源 ID"><el-input-number v-model="dataSourceId" :min="1" /></el-form-item>
      <el-form-item label="SQL"><el-input v-model="sql" type="textarea" :rows="6" placeholder="SELECT ..." /></el-form-item>
      <el-form-item><el-button type="primary" :loading="loading" @click="run">执行</el-button><el-button @click="saveQuery">保存查询</el-button></el-form-item>
    </el-form>
    <el-select v-model="savedId" placeholder="已保存查询" clearable style="width:240px;margin-bottom:8px" @change="loadSaved"><el-option v-for="q in saved" :key="q.id" :label="q.name" :value="q.id" /></el-select>
    <el-table v-if="columns.length" :data="rows" size="small" border>
      <el-table-column v-for="c in columns" :key="c" :prop="c" :label="c" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { reportSelfServiceApi } from '@/api'
import { ElMessage } from 'element-plus'
const dataSourceId = ref(1)
const loadSavedQueries = async () => { const r = await reportSelfServiceApi.savedQueries(); saved.value = r.data || [] }
const loadSaved = (id: number) => { const q = saved.value.find((x: any) => x.id === id); if (q) { dataSourceId.value = q.data_source_id || 1; sql.value = q.sql_text } }
const saveQuery = async () => { if (!queryName.value) return ElMessage.warning('请输入查询名称'); await reportSelfServiceApi.saveQuery({ name: queryName.value, dataSourceId: dataSourceId.value, sql: sql.value }); ElMessage.success('已保存'); await loadSavedQueries() }
const sql = ref('SELECT 1 AS demo')
const columns = ref<string[]>([])
const rows = ref<any[]>([])
const loading = ref(false)
const saved = ref<any[]>([])
const savedId = ref<number>()
const queryName = ref('')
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
