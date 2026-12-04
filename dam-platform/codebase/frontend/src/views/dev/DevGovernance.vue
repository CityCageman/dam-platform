<template>
  <div class="dev-gov">
    <div class="page-head">
      <div><h2 class="page-title">开发治理</h2><p class="page-desc">UDF 和资源组。</p></div>
      <el-tag type="success" effect="plain">DPP / DEV</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="UDF" name="udf">
        <el-table :data="udfs" size="small" border><el-table-column prop="name" label="名称" /><el-table-column prop="language" label="语言" /><el-table-column prop="class_name" label="类" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="资源组" name="groups">
        <el-table :data="groups" size="small" border><el-table-column prop="name" label="名称" /><el-table-column prop="cpu_cores" label="CPU" /><el-table-column prop="memory_gb" label="内存 GB" /><el-table-column prop="max_tasks" label="最大任务" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { devAssetsApi } from '@/api'
const tab = ref('udf')
const udfs = ref<any[]>([])
const groups = ref<any[]>([])
onMounted(async () => {
  const [u, g] = await Promise.all([devAssetsApi.udfs(), devAssetsApi.groups()])
  udfs.value = u.data || []
  groups.value = g.data || []
})
</script>
<style scoped>
.dev-gov { padding: 4px 0; }
</style>
