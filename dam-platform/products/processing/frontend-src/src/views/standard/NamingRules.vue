<template>
  <div class="naming-page">
    <div class="page-head">
      <div><h2 class="page-title">命名规范</h2><p class="page-desc">表、字段命名规则和校验。</p></div>
      <el-tag type="success" effect="plain">DGP / STD</el-tag>
    </div>
    <el-table :data="rules" size="small" border>
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="target_type" label="对象" />
      <el-table-column prop="pattern" label="正则" show-overflow-tooltip />
      <el-table-column prop="example" label="示例" />
      <el-table-column prop="status" label="状态" />
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { namingRuleApi } from '@/api'
const rules = ref<any[]>([])
onMounted(async () => { const r = await namingRuleApi.list(); rules.value = r.data || [] })
</script>
<style scoped>
.naming-page { padding: 4px 0; }
</style>
