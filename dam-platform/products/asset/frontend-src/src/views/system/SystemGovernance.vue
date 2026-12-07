<template>
  <div class="sys-gov">
    <div class="page-head">
      <div><h2 class="page-title">系统治理</h2><p class="page-desc">租户和系统通知。</p></div>
      <el-tag type="success" effect="plain">platform-base</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="租户" name="tenants">
        <el-table :data="tenants" size="small" border><el-table-column prop="code" label="编码" /><el-table-column prop="name" label="名称" /><el-table-column prop="contact_name" label="联系人" /><el-table-column prop="status" label="状态" /><el-table-column label="操作" width="100"><template #default="{ row }"><el-button text size="small" @click="openMembers(row)">成员</el-button></template></el-table-column></el-table>
      </el-tab-pane>
      <el-tab-pane label="通知" name="notifications">
        <el-table :data="notifications" size="small" border><el-table-column prop="title" label="标题" /><el-table-column prop="level" label="级别" /><el-table-column prop="status" label="状态" /><el-table-column prop="created_at" label="时间" /><el-table-column label="操作"><template #default="{ row }"><el-button v-if="row.status === 'UNREAD'" size="small" @click="read(row.id)">已读</el-button></template></el-table-column></el-table>
      </el-tab-pane>
    </el-tabs>
    <el-dialog v-model="memberDialog" title="租户成员" width="520px">
      <el-form inline><el-form-item label="用户 ID"><el-input-number v-model="bindUserId" :min="1" /></el-form-item><el-form-item><el-button @click="bindMember">绑定</el-button></el-form-item></el-form>
      <el-table :data="members" size="small" border><el-table-column prop="id" label="ID" /><el-table-column prop="username" label="用户名" /><el-table-column prop="real_name" label="姓名" /><el-table-column prop="status" label="状态" /></el-table>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { systemGovernanceApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('tenants')
const tenants = ref<any[]>([])
const notifications = ref<any[]>([])
const memberDialog = ref(false)
const members = ref<any[]>([])
const currentTenant = ref<any>(null)
const bindUserId = ref<number>()
async function load() {
  const [t, n] = await Promise.all([systemGovernanceApi.tenants(), systemGovernanceApi.notifications()])
  tenants.value = t.data || []
  notifications.value = n.data || []
}
async function read(id: number) { await systemGovernanceApi.readNotification(id); ElMessage.success('已读'); await load() }
async function openMembers(row: any) { currentTenant.value = row; const r = await systemGovernanceApi.tenantUsers(row.id); members.value = r.data || []; memberDialog.value = true }
async function bindMember() { if (!bindUserId.value || !currentTenant.value) return; await systemGovernanceApi.bindTenantUser(currentTenant.value.id, bindUserId.value); ElMessage.success('已绑定'); const r = await systemGovernanceApi.tenantUsers(currentTenant.value.id); members.value = r.data || [] }
onMounted(load)
</script>
<style scoped>
.sys-gov { padding: 4px 0; }
</style>
