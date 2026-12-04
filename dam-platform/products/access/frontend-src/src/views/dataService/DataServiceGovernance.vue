<template>
  <div class="gov-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">API 治理</h2>
        <p class="page-desc">数据 API 版本、订阅配额和 SDK 文档。</p>
      </div>
      <el-tag type="success" effect="plain">DSP / DS</el-tag>
    </div>
    <el-form inline>
      <el-form-item label="API ID"><el-input-number v-model="apiId" :min="1" /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button @click="downloadSdk('javascript')">下载 JS SDK</el-button><el-button @click="downloadSdk('java')">下载 Java SDK</el-button></el-form-item>
    </el-form>
    <el-row :gutter="16">
      <el-col :md="12">
        <el-card shadow="never"><template #header>版本</template>
          <el-table :data="versions" size="small" border>
            <el-table-column prop="version" label="版本" />
            <el-table-column prop="status" label="状态" />
            <el-table-column prop="created_at" label="时间" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :md="12">
        <el-card shadow="never"><template #header>配额</template>
          <pre>{{ quota }}</pre>
          <el-button size="small" @click="saveQuota">设置默认配额</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { dataServiceGovernanceApi } from '@/api'
import { ElMessage } from 'element-plus'
const apiId = ref(1)
const versions = ref<any[]>([])
const quota = ref<any>({})
async function downloadSdk(type: string) { const r: any = type === 'javascript' ? await dataServiceGovernanceApi.sdkJavascript() : await dataServiceGovernanceApi.sdkJava(); const url = URL.createObjectURL(new Blob([r.data])); const a = document.createElement('a'); a.href = url; a.download = type === 'javascript' ? 'dam-data-service-sdk.js' : 'DamDataService.java'; a.click(); URL.revokeObjectURL(url) }
async function load() {
  const [v, q] = await Promise.all([dataServiceGovernanceApi.versions(apiId.value), dataServiceGovernanceApi.quota(apiId.value)])
  versions.value = v.data || []
  quota.value = q.data || {}
}
async function saveQuota() {
  await dataServiceGovernanceApi.saveQuota(apiId.value, { dailyLimit: 1000, monthlyLimit: 20000 })
  ElMessage.success('已保存')
  await load()
}
onMounted(load)
</script>
<style scoped>
.gov-page { padding: 4px 0; }
pre { white-space: pre-wrap; }
</style>
