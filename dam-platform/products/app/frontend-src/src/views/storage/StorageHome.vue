<template>
  <div class="storage-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">数据存储与计算</h2>
        <p class="page-desc">DAM 资产存储资源、计算资源、湖仓表与配额统一入口。</p>
      </div>
      <el-tag type="success" effect="plain">DAM / STO</el-tag>
    </div>
    <el-row :gutter="16">
      <el-col :xs="24" :md="8"><el-card shadow="never"><template #header>存储资源</template><p>存储池与容量管理。</p><el-button disabled>建设中</el-button></el-card></el-col>
      <el-col :xs="24" :md="8"><el-card shadow="never"><template #header>计算资源</template><p>计算引擎与资源组。</p><el-button disabled>建设中</el-button></el-card></el-col>
      <el-col :xs="24" :md="8"><el-card shadow="never"><template #header>湖仓表</template><p>表、分区与冷热分层。</p><el-button disabled>建设中</el-button></el-card></el-col>
    </el-row>
  </div>
</template>
<script setup lang="ts">
import { productTitle } from '@/config/product'
const title = productTitle()
</script>
<style scoped>
.storage-page { padding: 4px 0; }
</style>
