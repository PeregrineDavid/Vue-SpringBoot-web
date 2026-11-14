<template>
  <section class="admin-page">
    <header class="page-head">
      <h1>分类管理</h1>
      <div class="head-actions">
        <el-radio-group v-model="type" @change="load">
          <el-radio-button value="article">文章分类</el-radio-button>
          <el-radio-button value="product">产品分类</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="openCreate">新建分类</el-button>
      </div>
    </header>

    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" class="state-block">
      <el-button size="small" @click="load">重试</el-button>
    </el-alert>

    <el-table v-else :data="rows" v-loading="loading" border empty-text="暂无分类" class="state-block">
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="slug" label="slug" min-width="180" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row as CategoryItem)">编辑</el-button>
          <el-button link type="danger" @click="remove(row as CategoryItem)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新建分类'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="70px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="slug" prop="slug">
          <el-input v-model="form.slug" placeholder="留空自动生成" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import {
  ElAlert,
  ElButton,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElRadioButton,
  ElRadioGroup,
  ElTable,
  ElTableColumn,
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules
} from 'element-plus'
import {
  createCategory, deleteCategory, listCategories, updateCategory, type CategoryPayload
} from '@/api/admin'
import type { CategoryItem } from '@/types/api'

const type = ref<'article' | 'product'>('article')
const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const rows = ref<CategoryItem[]>([])

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<CategoryPayload>({ name: '', slug: '', sortOrder: 0 })
const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  slug: [{ pattern: /^[a-z0-9]+(-[a-z0-9]+)*$/, message: '只能小写字母、数字和连字符', trigger: 'blur' }]
}

async function load(): Promise<void> {
  loading.value = true
  errorMessage.value = ''
  try {
    rows.value = await listCategories(type.value)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载失败'
  } finally {
    loading.value = false
  }
}

function openCreate(): void {
  editingId.value = null
  Object.assign(form, { name: '', slug: '', sortOrder: 0 })
  dialogVisible.value = true
}

function openEdit(row: CategoryItem): void {
  editingId.value = row.id
  Object.assign(form, { name: row.name, slug: row.slug, sortOrder: row.sortOrder ?? 0 })
  dialogVisible.value = true
}

async function submit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (editingId.value) {
      await updateCategory(type.value, editingId.value, form)
    } else {
      await createCategory(type.value, form)
    }
    ElMessage.success('已保存')
    dialogVisible.value = false
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(row: CategoryItem): Promise<void> {
  try {
    await ElMessageBox.confirm('确定删除分类「' + row.name + '」？仍有内容时会被拒绝。', '确认删除', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
  } catch {
    return
  }
  try {
    await deleteCategory(type.value, row.id)
    ElMessage.success('已删除')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '删除失败')
  }
}

onMounted(load)
</script>
