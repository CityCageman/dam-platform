<template>
  <div class="sem-page">
    <div class="page-head">
      <div><h2 class="page-title">指标语义</h2><p class="page-desc">时间粒度和语义模型。</p></div>
      <el-tag type="success" effect="plain">DAN / MET</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="时间粒度" name="grains">
        <el-table :data="grains" size="small" border><el-table-column prop="code" label="编码" /><el-table-column prop="name" label="名称" /><el-table-column prop="expression" label="表达式" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="语义模型" name="models">
        <el-table :data="models" size="small" border><el-table-column prop="name" label="名称" /><el-table-column prop="description" label="描述" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { metricSemanticApi } from '@/api'
const tab = ref('grains')
const grains = ref<any[]>([])
const models = ref<any[]>([])
onMounted(async () => {
  const [g, m] = await Promise.all([metricSemanticApi.grains(), metricSemanticApi.models()])
  grains.value = g.data || []
  models.value = m.data || []
})
</script>
<style scoped>
.sem-page { padding: 4px 0; }
</style>
