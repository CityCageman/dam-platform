<template>
  <div class="ver-page">
    <div class="page-head">
      <div><h2 class="page-title">标准版本</h2><p class="page-desc">标准快照、发布与版本记录。</p></div>
      <el-tag type="success" effect="plain">DGP / STD</el-tag>
    </div>
    <el-form inline>
      <el-form-item label="标准 ID"><el-input-number v-model="standardId" :min="1" /></el-form-item>
      <el-form-item><el-button @click="load">查询</el-button><el-button type="primary" @click="snapshot">生成快照</el-button></el-form-item>
    </el-form>
    <el-table :data="versions" size="small" border>
      <el-table-column prop="version" label="版本" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="created_at" label="创建时间" />
      <el-table-column prop="published_at" label="发布时间" />
      <el-table-column label="操作"><template #default="{ row }"><el-button v-if="row.status === 'DRAFT'" size="small" @click="approve(row.id)">审批通过</el-button><el-button v-if="row.status === 'DRAFT'" size="small" @click="reject(row.id)">驳回</el-button><el-button v-if="row.status === 'DRAFT'" size="small" @click="publish(row.id)">发布</el-button><el-button size="small" @click="rollback(row.id)">回滚</el-button></template></el-table-column>
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { standardVersionApi } from '@/api'
import { ElMessage } from 'element-plus'
const standardId = ref(1)
const versions = ref<any[]>([])
async function load() { const r = await standardVersionApi.versions(standardId.value); versions.value = r.data || [] }
async function snapshot() { await standardVersionApi.snapshot(standardId.value); ElMessage.success('快照已生成'); await load() }
async function approve(id: number) { await standardVersionApi.approve(standardId.value, id); ElMessage.success('已审批'); await load() }
async function reject(id: number) { await standardVersionApi.reject(standardId.value, id); ElMessage.success('已驳回'); await load() }
async function rollback(id: number) { await standardVersionApi.rollback(standardId.value, id); ElMessage.success('已回滚'); await load() }
async function publish(id: number) { await standardVersionApi.publish(standardId.value, id); ElMessage.success('已发布'); await load() }
onMounted(load)
</script>
<style scoped>
.ver-page { padding: 4px 0; }
</style>
