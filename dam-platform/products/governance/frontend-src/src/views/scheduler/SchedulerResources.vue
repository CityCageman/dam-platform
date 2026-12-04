<template>
  <div class="res-page">
    <div class="page-head">
      <div><h2 class="page-title">调度资源组</h2><p class="page-desc">CPU、内存和并发任务配额。</p></div>
      <el-tag type="success" effect="plain">DPM / SCH</el-tag>
    </div>
    <el-table :data="groups" size="small" border>
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="cpu_limit" label="CPU" />
      <el-table-column prop="memory_gb" label="内存 GB" />
      <el-table-column prop="max_concurrent_tasks" label="最大并发" />
      <el-table-column prop="status" label="状态" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { schedulerResourceApi } from '@/api'
const groups = ref<any[]>([])
onMounted(async () => { const r = await schedulerResourceApi.list(); groups.value = r.data || [] })
</script>
<style scoped>
.res-page { padding: 4px 0; }
</style>
