<template>
  <div class="cat-page">
    <div class="page-head">
      <div><h2 class="page-title">标准分类</h2><p class="page-desc">标准分类树维护。</p></div>
      <div><el-button @click="openCreate()">新增分类</el-button><el-tag type="success" effect="plain">DGP / STD</el-tag></div>
    </div>
    <el-table :data="tree" row-key="id" border default-expand-all>
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="description" label="说明" show-overflow-tooltip />
      <el-table-column label="操作" width="160"><template #default="{ row }"><el-button text size="small" @click="openEdit(row)">编辑</el-button><el-button text size="small" @click="openCreate(row)">子分类</el-button><el-button text size="small" type="danger" @click="remove(row)">删除</el-button></template></el-table-column>
    </el-table>
    <el-dialog v-model="dialog" title="分类" width="420px">
      <el-form label-width="80px">
        <el-form-item label="编码"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { standardCategoryApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
const tree = ref<any[]>([])
const dialog = ref(false)
const form = reactive<any>({ id: null, code: '', name: '', description: '', parentId: null })
async function load() { const r = await standardCategoryApi.list(); tree.value = r.data || [] }
function openCreate(parent?: any) { Object.assign(form, { id: null, code: '', name: '', description: '', parentId: parent?.id ?? null }); dialog.value = true }
function openEdit(row: any) { Object.assign(form, { id: row.id, code: row.code, name: row.name, description: row.description, parentId: row.parent_id }); dialog.value = true }
async function save() { if (form.id) await standardCategoryApi.update(form.id, form); else await standardCategoryApi.create(form); dialog.value = false; ElMessage.success('已保存'); await load() }
async function remove(row: any) { await ElMessageBox.confirm(`删除分类 ${row.name}?`); await standardCategoryApi.remove(row.id); ElMessage.success('已删除'); await load() }
onMounted(load)
</script>
<style scoped>
.cat-page { padding: 4px 0; }
</style>
