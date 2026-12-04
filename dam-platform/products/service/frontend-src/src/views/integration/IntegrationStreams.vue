<template>
  <div class="stream-page">
    <div class="page-head">
      <div><h2 class="page-title">CDC 与消息</h2><p class="page-desc">CDC 订阅和消息接入记录。</p></div>
      <el-tag type="success" effect="plain">DAP / INT</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="CDC 订阅" name="cdc">
        <el-table :data="subs" size="small" border><el-table-column prop="name" label="名称" /><el-table-column prop="source_system" label="来源系统" /><el-table-column prop="source_table" label="表" /><el-table-column prop="slot_name" label="Slot" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="消息" name="messages">
        <el-table :data="messages" size="small" border><el-table-column prop="topic" label="Topic" /><el-table-column prop="message_key" label="Key" /><el-table-column prop="payload" label="Payload" show-overflow-tooltip /><el-table-column prop="status" label="状态" /><el-table-column prop="received_at" label="时间" /></el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { integrationStreamApi } from '@/api'
const tab = ref('cdc')
const subs = ref<any[]>([])
const messages = ref<any[]>([])
onMounted(async () => {
  const [s, m] = await Promise.all([integrationStreamApi.subscriptions(), integrationStreamApi.messages()])
  subs.value = s.data || []
  messages.value = m.data || []
})
</script>
<style scoped>
.stream-page { padding: 4px 0; }
</style>
