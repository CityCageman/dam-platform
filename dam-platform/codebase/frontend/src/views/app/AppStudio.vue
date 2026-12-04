<template>
  <div class="studio-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">应用开发</h2>
        <p class="page-desc">DAPP 数据应用定义、配置、发布与版本。</p>
      </div>
      <el-tag type="success" effect="plain">DAPP / APP</el-tag>
    </div>
    <el-row :gutter="16" class="stats">
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.apps || 0 }}</b><span>应用</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.published || 0 }}</b><span>已发布</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.draft || 0 }}</b><span>草稿</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.versions || 0 }}</b><span>版本</span></div></el-card></el-col>
    </el-row>
    <el-table :data="apps" size="small" border>
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="app_type" label="类型" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="version" label="版本" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button v-if="row.status !== 'PUBLISHED'" size="small" @click="publish(row.id)">发布</el-button>
          <el-button v-else size="small" @click="offline(row.id)">下线</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { studioApi } from '@/api'
import { ElMessage } from 'element-plus'
const overview = ref<any>({})
const apps = ref<any[]>([])
async function load() {
  const [o, a] = await Promise.all([studioApi.overview(), studioApi.apps()])
  overview.value = o.data || {}
  apps.value = a.data || []
}
async function publish(id: number) { await studioApi.publish(id); ElMessage.success('已发布'); await load() }
async function offline(id: number) { await studioApi.offline(id); ElMessage.success('已下线'); await load() }
onMounted(load)
</script>
<style scoped>
.studio-page { padding: 4px 0; }
.stats { margin-bottom: 16px; }
.stat b { display: block; font-size: 26px; }
.stat span { color: #6b7280; font-size: 12px; }
</style>
