<template>
  <div class="sys-gov">
    <div class="page-head">
      <div><h2 class="page-title">系统治理</h2><p class="page-desc">租户和系统通知。</p></div>
      <el-tag type="success" effect="plain">platform-base</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="租户" name="tenants">
        <el-table :data="tenants" size="small" border><el-table-column prop="code" label="编码" /><el-table-column prop="name" label="名称" /><el-table-column prop="contact_name" label="联系人" /><el-table-column prop="status" label="状态" /></el-table>
      </el-tab-pane>
      <el-tab-pane label="通知" name="notifications">
        <el-table :data="notifications" size="small" border><el-table-column prop="title" label="标题" /><el-table-column prop="level" label="级别" /><el-table-column prop="status" label="状态" /><el-table-column prop="created_at" label="时间" /><el-table-column label="操作"><template #default="{ row }"><el-button v-if="row.status === 'UNREAD'" size="small" @click="read(row.id)">已读</el-button></template></el-table-column></el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { systemGovernanceApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('tenants')
const tenants = ref<any[]>([])
const notifications = ref<any[]>([])
async function load() {
  const [t, n] = await Promise.all([systemGovernanceApi.tenants(), systemGovernanceApi.notifications()])
  tenants.value = t.data || []
  notifications.value = n.data || []
}
async function read(id: number) { await systemGovernanceApi.readNotification(id); ElMessage.success('已读'); await load() }
onMounted(load)
</script>
<style scoped>
.sys-gov { padding: 4px 0; }
</style>
