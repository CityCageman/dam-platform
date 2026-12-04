<template>
  <div class="map-page">
    <div class="page-head">
      <div><h2 class="page-title">数据地图</h2><p class="page-desc">资产节点、布局和关系。</p></div>
      <el-tag type="success" effect="plain">DAM</el-tag>
    </div>
    <el-row :gutter="16">
      <el-col :md="12">
        <el-card shadow="never"><template #header>资产节点（{{ nodes.length }}）</template>
          <el-table :data="nodes" size="small" border>
            <el-table-column prop="asset_name" label="资产" />
            <el-table-column prop="asset_code" label="编码" />
            <el-table-column prop="x" label="X" />
            <el-table-column prop="y" label="Y" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :md="12">
        <el-card shadow="never"><template #header>关系（{{ edges.length }}）</template>
          <el-table :data="edges" size="small" border>
            <el-table-column prop="source_asset_id" label="源资产" />
            <el-table-column prop="target_asset_id" label="目标资产" />
            <el-table-column prop="relation_type" label="关系" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { dataMapApi } from '@/api'
const nodes = ref<any[]>([])
const edges = ref<any[]>([])
onMounted(async () => { const r = await dataMapApi.map(); nodes.value = r.data?.nodes || []; edges.value = r.data?.edges || [] })
</script>
<style scoped>
.map-page { padding: 4px 0; }
</style>
