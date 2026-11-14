<template>
  <section class="admin-page">
    <header class="page-head">
      <h1>产品管理</h1>
      <el-button type="primary" @click="openCreate">新建产品</el-button>
    </header>

    <div class="filters">
      <el-input v-model="query.keyword" placeholder="按名称搜索" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
        <el-option label="草稿" value="draft" />
        <el-option label="已上架" value="published" />
        <el-option label="已下架" value="offline" />
      </el-select>
      <el-button @click="search">查询</el-button>
    </div>

    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" class="state-block">
      <el-button size="small" @click="load">重试</el-button>
    </el-alert>

    <el-table v-else :data="rows" v-loading="loading" border empty-text="暂无产品" class="state-block">
      <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip />
      <el-table-column prop="priceDisplay" label="价格展示" width="140" />
      <el-table-column prop="sortOrder" label="排序" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'published' ? 'success' : row.status === 'offline' ? 'info' : 'warning'" size="small">
            {{ row.status === 'published' ? '已上架' : row.status === 'offline' ? '已下架' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row as ProductSummary)">编辑</el-button>
          <el-button link type="primary" @click="toggleStatus(row as ProductSummary)">
            {{ row.status === 'published' ? '下架' : '上架' }}
          </el-button>
          <el-button link type="danger" @click="remove(row as ProductSummary)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="!errorMessage"
      class="pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="query.size"
      :current-page="query.page"
      @current-change="onPageChange"
    />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑产品' : '新建产品'" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" maxlength="120" show-word-limit />
        </el-form-item>
        <el-form-item label="slug" prop="slug">
          <el-input v-model="form.slug" placeholder="留空自动生成" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="可选" clearable style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格展示">
          <el-input v-model="form.priceDisplay" placeholder="面议 / ¥1999 起" maxlength="50" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="2" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="正文">
          <el-input v-model="form.content" type="textarea" :rows="6" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="draft">草稿</el-radio>
            <el-radio value="published">上架</el-radio>
            <el-radio value="offline">下架</el-radio>
          </el-radio-group>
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
  ElOption,
  ElPagination,
  ElRadio,
  ElRadioGroup,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules
} from 'element-plus'
import {
  createProduct, deleteProduct, getProduct, listCategories, listProducts,
  updateProduct, updateProductStatus, type ProductPayload
} from '@/api/admin'
import type { CategoryItem, ProductSummary } from '@/types/api'

const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const rows = ref<ProductSummary[]>([])
const total = ref(0)
const categories = ref<CategoryItem[]>([])
const query = reactive({ page: 1, size: 10, keyword: '', status: '' })

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<ProductPayload>({
  name: '', slug: '', summary: '', content: '', coverUrl: '', categoryId: null,
  priceDisplay: '', status: 'draft', sortOrder: 0
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  slug: [{ pattern: /^[a-z0-9]+(-[a-z0-9]+)*$/, message: '只能小写字母、数字和连字符', trigger: 'blur' }]
}

async function load(): Promise<void> {
  loading.value = true
  errorMessage.value = ''
  try {
    const result = await listProducts({
      page: query.page, size: query.size,
      keyword: query.keyword || undefined, status: query.status || undefined
    })
    rows.value = result.records
    total.value = result.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载失败'
  } finally {
    loading.value = false
  }
}

async function loadCategories(): Promise<void> {
  try {
    categories.value = await listCategories('product')
  } catch {
    categories.value = []
  }
}

function search(): void {
  query.page = 1
  load()
}

function onPageChange(page: number): void {
  query.page = page
  load()
}

function openCreate(): void {
  editingId.value = null
  Object.assign(form, {
    name: '', slug: '', summary: '', content: '', coverUrl: '', categoryId: null,
    priceDisplay: '', status: 'draft', sortOrder: 0
  })
  dialogVisible.value = true
}

async function openEdit(row: ProductSummary): Promise<void> {
  try {
    const detail = await getProduct(row.id)
    editingId.value = detail.id
    Object.assign(form, {
      name: detail.name, slug: detail.slug, summary: detail.summary ?? '',
      content: detail.content ?? '', coverUrl: detail.coverUrl ?? '',
      categoryId: detail.categoryId ?? null, priceDisplay: detail.priceDisplay ?? '',
      status: detail.status, sortOrder: detail.sortOrder ?? 0
    })
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载详情失败')
  }
}

async function submit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (editingId.value) {
      await updateProduct(editingId.value, form)
      ElMessage.success('已保存')
    } else {
      await createProduct(form)
      ElMessage.success('已创建')
    }
    dialogVisible.value = false
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row: ProductSummary): Promise<void> {
  const next = row.status === 'published' ? 'offline' : 'published'
  try {
    await updateProductStatus(row.id, next)
    ElMessage.success(next === 'published' ? '已上架' : '已下架')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

async function remove(row: ProductSummary): Promise<void> {
  try {
    await ElMessageBox.confirm('确定删除「' + row.name + '」？', '确认删除', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
  } catch {
    return
  }
  try {
    await deleteProduct(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '删除失败')
  }
}

onMounted(() => {
  load()
  loadCategories()
})
</script>
