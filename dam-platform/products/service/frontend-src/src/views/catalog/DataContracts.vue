<template>
  <div class="contract-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">数据契约</h2>
        <p class="page-desc">资产数据契约定义、版本、发布与归档。</p>
      </div>
      <el-tag type="success" effect="plain">DAM</el-tag>
    </div>
    <el-table :data="contracts" size="small" border>
      <el-table-column prop="contract_code" label="契约编码" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="table_name" label="目标表" />
      <el-table-column prop="version" label="版本" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="owner_name" label="Owner" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button v-if="row.status !== 'PUBLISHED'" size="small" @click="publish(row.id)">发布</el-button>
          <el-button size="small" @click="versions(row.id)">版本</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="versionVisible" title="契约版本" width="640px">
      <el-table :data="versionList" size="small" border>
        <el-table-column prop="version" label="版本" />
        <el-table-column prop="schema_json" label="Schema" show-overflow-tooltip />
        <el-table-column prop="created_at" label="时间" />
      </el-table>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { contractApi } from '@/api'
import { ElMessage } from 'element-plus'
const contracts = ref<any[]>([])
const versionVisible = ref(false)
const versionList = ref<any[]>([])
async function load() { const r = await contractApi.list(); contracts.value = r.data || [] }
async function publish(id: number) { await contractApi.publish(id); ElMessage.success('已发布'); await load() }
async function versions(id: number) { const r = await contractApi.versions(id); versionList.value = r.data || []; versionVisible.value = true }
onMounted(load)
</script>
<style scoped>
.contract-page { padding: 4px 0; }
</style>
