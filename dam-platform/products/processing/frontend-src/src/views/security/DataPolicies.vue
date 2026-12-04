<template>
  <div class="policy-page">
    <div class="page-head">
      <div><h2 class="page-title">行列权限</h2><p class="page-desc">行级过滤和列级脱敏策略。</p></div>
      <el-tag type="success" effect="plain">DGP / SEC</el-tag>
    </div>
    <el-table :data="policies" size="small" border>
      <el-table-column prop="policy_name" label="策略" />
      <el-table-column prop="table_name" label="表" />
      <el-table-column prop="column_name" label="列" />
      <el-table-column prop="role_code" label="角色" />
      <el-table-column prop="policy_type" label="类型" />
      <el-table-column prop="expression" label="行条件" show-overflow-tooltip />
      <el-table-column prop="mask_rule" label="脱敏规则" />
      <el-table-column prop="status" label="状态" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { dataPolicyApi } from '@/api'
const policies = ref<any[]>([])
onMounted(async () => { const r = await dataPolicyApi.list(); policies.value = r.data || [] })
</script>
<style scoped>
.policy-page { padding: 4px 0; }
</style>
