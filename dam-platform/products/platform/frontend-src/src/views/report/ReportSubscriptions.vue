<template>
  <div class="sub-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">报表订阅</h2>
        <p class="page-desc">报表订阅、频率、渠道和启停状态。</p>
      </div>
      <div>
        <el-button size="small" @click="run">立即投递</el-button>
        <el-tag type="success" effect="plain">DAN / RPT</el-tag>
      </div>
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
    <el-card shadow="never" class="log-card">
      <template #header>投递日志</template>
      <el-table :data="logs" size="small" border>
        <el-table-column prop="subscription_id" label="订阅" />
        <el-table-column prop="report_id" label="报表" />
        <el-table-column prop="channel" label="渠道" />
        <el-table-column prop="status" label="状态" />
        <el-table-column prop="message" label="说明" />
        <el-table-column prop="created_at" label="时间" />
      </el-table>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { reportDeliveryApi } from '@/api'
import { ElMessage } from 'element-plus'
const subs = ref<any[]>([])
const logs = ref<any[]>([])
async function load() { const [r, l] = await Promise.all([reportDeliveryApi.allSubscriptions(), reportDeliveryApi.deliveryLogs()]); subs.value = r.data || []; logs.value = l.data || [] }
async function run() { const r: any = await reportDeliveryApi.runSubscriptions(); ElMessage.success(`已处理 ${r.data?.sent || 0} 条`); await load() }
async function toggle(row: any) {
  await reportDeliveryApi.updateStatus(row.id, row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE')
  ElMessage.success('已更新')
  await load()
}
onMounted(load)
</script>
<style scoped>
.sub-page { padding: 4px 0; }
.log-card { margin-top: 16px; }
</style>
