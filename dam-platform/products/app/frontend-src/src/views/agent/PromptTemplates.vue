<template>
  <div class="prompt-page">
    <div class="page-head">
      <div><h2 class="page-title">Prompt 模板</h2><p class="page-desc">AI 任务提示词模板。</p></div>
      <el-tag type="success" effect="plain">ai-base / AI</el-tag>
    </div>
    <el-button type="primary" @click="openCreate">新增模板</el-button>
    <el-table :data="list" size="small" border style="margin-top:12px">
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="model_code" label="模型" />
      <el-table-column prop="template" label="模板" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="180"><template #default="{ row }"><el-button text size="small" @click="render(row)">渲染</el-button><el-button text size="small" type="danger" @click="remove(row)">删除</el-button></template></el-table-column>
    </el-table>
    <el-dialog v-model="dialog" title="Prompt 模板" width="520px">
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="模型"><el-input v-model="form.modelCode" /></el-form-item>
        <el-form-item label="模板"><el-input v-model="form.template" type="textarea" :rows="5" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
    <el-dialog v-model="renderDialog" title="渲染结果" width="520px"><pre>{{ rendered }}</pre></el-dialog>
  </div>
</template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { promptTemplateApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
const list = ref<any[]>([])
const dialog = ref(false)
const renderDialog = ref(false)
const rendered = ref('')
const form = reactive<any>({ name: '', modelCode: '', template: '' })
async function load() { const r = await promptTemplateApi.list(); list.value = r.data || [] }
function openCreate() { Object.assign(form, { name: '', modelCode: '', template: '' }); dialog.value = true }
async function save() { await promptTemplateApi.create(form); dialog.value = false; ElMessage.success('已保存'); await load() }
async function render(row: any) { const vars: any = {}; const m = String(row.template).match(/\{\{(\w+)\}\}/g) || []; for (const x of m) vars[x.replace(/[{}]/g, '')] = ''; const r: any = await promptTemplateApi.render(row.id, vars); rendered.value = r.data?.rendered || ''; renderDialog.value = true }
async function remove(row: any) { await ElMessageBox.confirm(`删除 ${row.name}?`); await promptTemplateApi.remove(row.id); ElMessage.success('已删除'); await load() }
onMounted(load)
</script>

<style scoped>
.prompt-page { padding: 4px 0; }
</style>
