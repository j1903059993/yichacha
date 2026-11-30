<template>
  <div class="page-card">
    <div class="toolbar-row">
      <h3 style="margin: 0">服饰分类管理</h3>
      <el-button type="primary" @click="openDialog()">+ 新增分类</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe style="max-width: 680px">
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="sortOrder" label="排序（越小越靠前）" width="170" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="removeItem(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="editingId ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称" required>
          <el-input v-model="form.name" placeholder="如：连衣裙、卫衣" />
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="form.sortOrder" :min="0" :step="10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantApi, type CategoryItem } from '@/api'

const loading = ref(false)
const rows = ref<CategoryItem[]>([])
const visible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ name: '', sortOrder: 10 })

async function loadData() {
  loading.value = true
  try {
    rows.value = await merchantApi.listCategories()
  } finally {
    loading.value = false
  }
}

function openDialog(row?: CategoryItem) {
  editingId.value = row?.id ?? null
  form.name = row?.name || ''
  form.sortOrder = row?.sortOrder ?? (rows.value.length + 1) * 10
  visible.value = true
}

async function save() {
  if (!form.name.trim()) return
  if (editingId.value) {
    await merchantApi.updateCategory(editingId.value, { ...form })
  } else {
    await merchantApi.createCategory({ ...form })
  }
  ElMessage.success('保存成功')
  visible.value = false
  loadData()
}

async function removeItem(row: CategoryItem) {
  await ElMessageBox.confirm(`确认删除分类【${row.name}】吗？`, '提示', { type: 'warning' })
  await merchantApi.deleteCategory(row.id)
  ElMessage.success('已删除')
  loadData()
}

onMounted(loadData)
</script>
