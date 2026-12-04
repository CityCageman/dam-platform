<template>
  <div class="cp-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">位点与数据校验</h2>
        <p class="page-desc">集成任务的增量位点、数据校验记录与状态。</p>
      </div>
      <el-tag type="success" effect="plain">DAP / INT</el-tag>
    </div>
    <el-form inline>
      <el-form-item label="任务 ID"><el-input-number v-model="jobId" :min="1" /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-card shadow="never" class="block">
      <template #header>当前位点</template>
      <pre>{{ checkpoint }}</pre>
    </el-card>
    <el-card shadow="never">
      <template #header>校验记录</template>
      <el-table :data="validations" size="small" border>
        <el-table-column prop="rule_name" label="规则" />
        <el-table-column prop="expected_value" label="期望" />
        <el-table-column prop="actual_value" label="实际" />
        <el-table-column prop="status" label="状态" />
        <el-table-column prop="created_at" label="时间" />
      </el-table>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { integrationCheckpointApi } from '@/api'
const jobId = ref(1)
const checkpoint = ref<any>({})
const validations = ref<any[]>([])
async function load() {
  const [c, v] = await Promise.all([
    integrationCheckpointApi.checkpoint(jobId.value).catch(() => ({ data: {} })),
    integrationCheckpointApi.validations(jobId.value).catch(() => ({ data: [] }))
  ])
  checkpoint.value = c.data || {}
  validations.value = v.data || []
}
onMounted(load)
</script>
<style scoped>
.cp-page { padding: 4px 0; }
.block { margin-bottom: 16px; }
pre { margin: 0; white-space: pre-wrap; }
</style>
