<template>
  <div class="obs-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">可观测与告警</h2>
        <p class="page-desc">DPM 服务监控、任务监控、日志、链路、指标与告警。</p>
      </div>
      <el-tag type="success" effect="plain">DPM / OBS</el-tag>
    </div>
    <el-row :gutter="16">
      <el-col :xs="24" :md="8"><el-card shadow="never"><template #header>服务监控</template><p>服务健康与调用指标。</p><el-button disabled>建设中</el-button></el-card></el-col>
      <el-col :xs="24" :md="8"><el-card shadow="never"><template #header>任务监控</template><p>调度/任务运行状态。</p><el-button disabled>建设中</el-button></el-card></el-col>
      <el-col :xs="24" :md="8"><el-card shadow="never"><template #header>告警</template><p>告警事件与通知。</p><el-button disabled>建设中</el-button></el-card></el-col>
    </el-row>
  </div>
</template>
<script setup lang="ts">
import { productTitle } from '@/config/product'
const title = productTitle()
</script>
<style scoped>
.obs-page { padding: 4px 0; }
</style>
