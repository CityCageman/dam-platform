<template>
  <div class="map-page">
    <div class="page-head">
      <div><h2 class="page-title">数据地图</h2><p class="page-desc">资产节点、布局和关系图。</p></div>
      <el-tag type="success" effect="plain">DAM</el-tag>
    </div>
    <el-card shadow="never" class="chart-card">
      <div ref="chartEl" class="chart"></div>
      <el-empty v-if="!nodes.length" description="暂无资产节点" :image-size="60" />
    </el-card>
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
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { dataMapApi } from '@/api'

const chartEl = ref<HTMLElement>()
const nodes = ref<any[]>([])
const edges = ref<any[]>([])
let chart: echarts.ECharts | null = null

function render() {
  if (!chartEl.value) return
  if (!chart) chart = echarts.init(chartEl.value)
  chart.setOption({
    tooltip: {},
    series: [{
      type: 'graph',
      layout: 'force',
      roam: true,
      draggable: true,
      force: { repulsion: 220, edgeLength: 120 },
      label: { show: true, formatter: (p: any) => p.data.name },
      data: nodes.value.map((n: any) => ({ id: String(n.id), name: n.asset_name || n.asset_code || String(n.id), x: Number(n.x) || undefined, y: Number(n.y) || undefined })),
      links: edges.value.map((e: any) => ({ source: String(e.source_asset_id), target: String(e.target_asset_id), label: { show: true, formatter: e.relation_type || '' } })),
      lineStyle: { color: '#9ca3af', curveness: 0.1 },
      itemStyle: { color: '#7c3aed' }
    }]
  })
}
async function load() {
  const r = await dataMapApi.map()
  nodes.value = r.data?.nodes || []
  edges.value = r.data?.edges || []
  await nextTick()
  render()
}
function resize() { chart?.resize() }
onMounted(() => { load(); window.addEventListener('resize', resize) })
onBeforeUnmount(() => { window.removeEventListener('resize', resize); chart?.dispose(); chart = null })
</script>
<style scoped>
.map-page { padding: 4px 0; }
.chart-card { margin-bottom: 16px; }
.chart { width: 100%; height: 420px; }
</style>
