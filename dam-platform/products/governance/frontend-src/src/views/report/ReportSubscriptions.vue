<template>
  <div class="sub-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">报表订阅</h2>
        <p class="page-desc">报表订阅、频率、渠道和启停状态。</p>
      </div>
      <el-tag type="success" effect="plain">DAN / RPT</el-tag>
    </div>
    <el-table :data="subs" size="small" border>
      <el-table-column prop="report_id" label="报表" />
      <el-table-column prop="subscriber" label="订阅方" />
      <el-table-column prop="frequency" label="频率" />
      <el-table-column prop="channel" label="渠道" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button size="small" @click="toggle(row)">{{ row.status === 'ACTIVE' ? '停用' : '启用' }}</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { reportDeliveryApi } from '@/api'
import { ElMessage } from 'element-plus'
const subs = ref<any[]>([])
async function load() { const r = await reportDeliveryApi.allSubscriptions(); subs.value = r.data || [] }
async function toggle(row: any) {
  await reportDeliveryApi.updateStatus(row.id, row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE')
  ElMessage.success('已更新')
  await load()
}
onMounted(load)
</script>
<style scoped>
.sub-page { padding: 4px 0; }
</style>
