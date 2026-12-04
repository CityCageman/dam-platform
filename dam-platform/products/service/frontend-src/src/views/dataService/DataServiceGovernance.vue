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
      <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button @click="downloadSdk('javascript')">下载 JS SDK</el-button><el-button @click="downloadSdk('java')">下载 Java SDK</el-button><el-button @click="createKey">创建 API Key</el-button></el-form-item>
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
    <el-card shadow="never" style="margin-top:16px"><template #header>API Key</template>
      <el-table :data="keys" size="small" border>
        <el-table-column prop="name" label="名称" /><el-table-column prop="key_prefix" label="前缀" /><el-table-column prop="status" label="状态" /><el-table-column prop="last_used_at" label="最近使用" />
        <el-table-column label="操作" width="100"><template #default="{ row }"><el-button v-if="row.status==='ACTIVE'" text size="small" @click="revokeKey(row.id)">吊销</el-button></template></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { dataServiceGovernanceApi, dataApiKeyApi } from '@/api'
import { ElMessage } from 'element-plus'
const apiId = ref(1)
const versions = ref<any[]>([])
const keys = ref<any[]>([])
const quota = ref<any>({})
async function downloadSdk(type: string) { const r: any = type === 'javascript' ? await dataServiceGovernanceApi.sdkJavascript() : await dataServiceGovernanceApi.sdkJava(); const url = URL.createObjectURL(new Blob([r.data])); const a = document.createElement('a'); a.href = url; a.download = type === 'javascript' ? 'dam-data-service-sdk.js' : 'DamDataService.java'; a.click(); URL.revokeObjectURL(url) }
async function loadKeys() { const r = await dataApiKeyApi.list(); keys.value = r.data || [] }
async function createKey() { const name = window.prompt('Key 名称'); if (!name) return; const r: any = await dataApiKeyApi.create(name); await loadKeys(); ElMessage.success('Key 已创建，请保存：' + r.data.key) }
async function revokeKey(id: number) { await dataApiKeyApi.revoke(id); await loadKeys() }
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
onMounted(async () => { await load(); await loadKeys() })
</script>
<style scoped>
.gov-page { padding: 4px 0; }
pre { white-space: pre-wrap; }
</style>
