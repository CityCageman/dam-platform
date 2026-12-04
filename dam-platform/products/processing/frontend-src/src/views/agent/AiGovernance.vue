<template>
  <div class="gov-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">AI 治理</h2>
        <p class="page-desc">AI 反馈、审核和评测记录。</p>
      </div>
      <el-tag type="success" effect="plain">ai-base</el-tag>
    </div>
    <el-tabs v-model="tab">
      <el-tab-pane label="反馈" name="feedback">
        <el-table :data="feedback" size="small" border>
          <el-table-column prop="task_id" label="任务" />
          <el-table-column prop="rating" label="评分" />
          <el-table-column prop="category" label="分类" />
          <el-table-column prop="comment" label="反馈" />
          <el-table-column prop="created_at" label="时间" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="审核" name="reviews">
        <el-table :data="reviews" size="small" border>
          <el-table-column prop="target_type" label="目标类型" />
          <el-table-column prop="target_id" label="目标" />
          <el-table-column prop="reviewer" label="审核人" />
          <el-table-column prop="decision" label="结果" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button v-if="row.decision === 'PENDING'" size="small" @click="decide(row.id, 'APPROVED')">通过</el-button>
              <el-button v-if="row.decision === 'PENDING'" size="small" @click="decide(row.id, 'REJECTED')">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="评测" name="evaluations">
        <el-table :data="evaluations" size="small" border>
          <el-table-column prop="model_name" label="模型" />
          <el-table-column prop="scenario" label="场景" />
          <el-table-column prop="score" label="评分" />
          <el-table-column prop="comment" label="说明" />
          <el-table-column prop="created_at" label="时间" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { aiGovernanceApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('feedback')
const feedback = ref<any[]>([])
const reviews = ref<any[]>([])
const evaluations = ref<any[]>([])
async function load() {
  const [f, r, e] = await Promise.all([aiGovernanceApi.feedback(), aiGovernanceApi.reviews(), aiGovernanceApi.evaluations()])
  feedback.value = f.data || []
  reviews.value = r.data || []
  evaluations.value = e.data || []
}
async function decide(id: number, decision: string) { await aiGovernanceApi.decide(id, { decision }); ElMessage.success('已处理'); await load() }
onMounted(load)
</script>
<style scoped>
.gov-page { padding: 4px 0; }
</style>
