<template>
  <div class="model-gov">
    <div class="page-head">
      <div><h2 class="page-title">模型治理</h2><p class="page-desc">主题域、数仓分层和模型 DDL。</p></div>
      <el-tag type="success" effect="plain">DPP / MDL</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="主题域" name="domains">
        <el-table :data="domains" size="small" border><el-table-column prop="code" label="编码" /><el-table-column prop="name" label="名称" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="数仓分层" name="layers">
        <el-table :data="layers" size="small" border><el-table-column prop="code" label="编码" /><el-table-column prop="name" label="名称" /><el-table-column prop="layer_level" label="层级" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="DDL" name="ddl">
        <el-form inline><el-form-item label="模型 ID"><el-input-number v-model="modelId" :min="1" /></el-form-item><el-form-item><el-button @click="loadDdl">查询</el-button><el-button type="primary" @click="generateDdl">生成 DDL</el-button><el-button @click="approveModel">审批通过</el-button><el-button @click="rejectModel">驳回</el-button></el-form-item></el-form>
        <pre>{{ ddl }}</pre>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { modelGovernanceApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('domains')
const domains = ref<any[]>([])
const layers = ref<any[]>([])
const modelId = ref(1)
const ddl = ref<any>({})
async function approveModel() { await modelGovernanceApi.approveModel(modelId.value); ElMessage.success('模型已审批'); }
async function rejectModel() { await modelGovernanceApi.rejectModel(modelId.value); ElMessage.success('模型已驳回'); }
async function generateDdl() { const r = await modelGovernanceApi.generateDdl(modelId.value); ddl.value = r.data || {}; ElMessage.success('DDL 已生成') }
async function loadDdl() { const r = await modelGovernanceApi.ddl(modelId.value); ddl.value = r.data || {} }
onMounted(async () => {
  const [d, l] = await Promise.all([modelGovernanceApi.domains(), modelGovernanceApi.layers()])
  domains.value = d.data || []
  layers.value = l.data || []
})
</script>
<style scoped>
.model-gov { padding: 4px 0; }
pre { white-space: pre-wrap; }
</style>
