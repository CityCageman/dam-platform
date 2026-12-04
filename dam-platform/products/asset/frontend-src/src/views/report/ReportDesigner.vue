<template>
  <div class="designer-page">
    <div class="page-head">
      <div><h2 class="page-title">报表设计</h2><p class="page-desc">编辑报表布局 JSON 并预览。</p></div>
      <el-tag type="success" effect="plain">DAN / RPT</el-tag>
    </div>
    <el-form inline>
      <el-form-item label="报表 ID"><el-input-number v-model="reportId" :min="1" /></el-form-item>
      <el-form-item><el-button @click="load">加载</el-button><el-button type="primary" @click="save">保存</el-button></el-form-item>
    </el-form>
    <el-row :gutter="16">
      <el-col :md="14"><el-input v-model="layoutJson" type="textarea" :rows="16" /></el-col>
      <el-col :md="10"><el-card shadow="never"><template #header>预览</template><pre class="preview">{{ pretty }}</pre></el-card></el-col>
    </el-row>
  </div>
</template>
<script setup lang="ts">
import { computed, ref } from 'vue'
import { reportLayoutApi } from '@/api'
import { ElMessage } from 'element-plus'
const reportId = ref(1)
const layoutJson = ref('{"cols":12}')
const pretty = computed(() => { try { return JSON.stringify(JSON.parse(layoutJson.value), null, 2) } catch { return 'JSON 格式错误' } })
async function load() { const r = await reportLayoutApi.get(reportId.value); layoutJson.value = r.data?.layout_json || r.data?.layoutJson || '{}'; ElMessage.success('已加载') }
async function save() { await reportLayoutApi.save(reportId.value, layoutJson.value); ElMessage.success('已保存') }
</script>
<style scoped>
.designer-page { padding: 4px 0; }
.preview { white-space: pre-wrap; max-height: 360px; overflow: auto; }
</style>
