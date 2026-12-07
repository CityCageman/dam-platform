<template>
  <div class="dash-page">
    <div class="page-head">
      <div><h2 class="page-title">报表看板</h2><p class="page-desc">看板定义与布局。</p></div>
      <el-button type="primary" @click="openCreate">新建看板</el-button>
    </div>
    <el-table :data="list" size="small" border>
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="description" label="说明" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="created_at" label="创建时间" />
      <el-table-column label="操作" width="100"><template #default="{ row }"><el-button text size="small" @click="render(row)">查看</el-button><el-button text size="small" type="danger" @click="remove(row)">删除</el-button></template></el-table-column>
    </el-table>
    <el-dialog v-model="dialog" title="新建看板" width="520px">
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" /></el-form-item>
        <el-form-item label="布局"><el-input v-model="form.layoutJson" type="textarea" :rows="6" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
    <el-dialog v-model="renderDialog" title="看板渲染" width="720px">
      <el-card v-for="c in rendered.cards || []" :key="c.reportId" shadow="never" style="margin-bottom:8px">
        <template #header>{{ c.title }}</template>
        <template v-if="c.data && c.data.columns">
          <el-table :data="c.data.rows || []" size="small" border max-height="260">
            <el-table-column v-for="col in c.data.columns" :key="col.name" :prop="col.name" :label="col.name" />
          </el-table>
        </template>
        <pre v-else-if="c.data">{{ JSON.stringify(c.data).slice(0, 800) }}</pre>
        <el-alert v-else type="warning" :title="c.error || '无数据'" :closable="false" />
      </el-card>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { reportDashboardApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
const list = ref<any[]>([])
const dialog = ref(false)
const renderDialog = ref(false)
const rendered = ref<any>({})
const form = reactive<any>({ name: '', description: '', layoutJson: '{}' })
async function load() { const r = await reportDashboardApi.list(); list.value = r.data || [] }
function openCreate() { Object.assign(form, { name: '', description: '', layoutJson: '{}' }); dialog.value = true }
async function save() { await reportDashboardApi.create(form); dialog.value = false; ElMessage.success('已保存'); await load() }
async function render(row: any) { const r: any = await reportDashboardApi.render(row.id); rendered.value = r.data || {}; renderDialog.value = true }
async function remove(row: any) { await ElMessageBox.confirm(`删除看板 ${row.name}?`); await reportDashboardApi.remove(row.id); ElMessage.success('已删除'); await load() }
onMounted(load)
</script>
<style scoped>
.dash-page { padding: 4px 0; }
</style>
