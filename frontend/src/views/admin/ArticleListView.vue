<template>
  <section class="admin-page">
    <header class="page-head">
      <h1>文章管理</h1>
      <el-button type="primary" @click="openCreate">新建文章</el-button>
    </header>

    <div class="filters">
      <el-input v-model="query.keyword" placeholder="按标题搜索" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
        <el-option label="草稿" value="draft" />
        <el-option label="已发布" value="published" />
        <el-option label="已下线" value="offline" />
      </el-select>
      <el-button @click="search">查询</el-button>
    </div>

    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" class="state-block">
      <el-button size="small" @click="load">重试</el-button>
    </el-alert>

    <el-table v-else :data="rows" v-loading="loading" border empty-text="暂无文章" class="state-block">
      <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
      <el-table-column prop="slug" label="slug" min-width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" width="170">
        <template #default="{ row }">{{ row.publishedAt ? formatDateTime(row.publishedAt) : '—' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row as ArticleSummary)">编辑</el-button>
          <el-button link type="primary" @click="toggleStatus(row as ArticleSummary)">
            {{ row.status === 'published' ? '下线' : '发布' }}
          </el-button>
          <el-button link type="danger" @click="remove(row as ArticleSummary)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑文章' : '新建文章'" width="720px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="slug" prop="slug">
          <el-input v-model="form.slug" placeholder="留空自动生成；上线后改动会影响外链" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="可选" clearable style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="form.summary" type="textarea" :rows="2" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="Markdown 或纯文本" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.coverUrl" placeholder="外链 URL（上传功能为 P1）" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="draft">草稿</el-radio>
            <el-radio value="published">发布</el-radio>
            <el-radio value="offline">下线</el-radio>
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
  createArticle, deleteArticle, getArticle, listArticles, listCategories,
  updateArticle, updateArticleStatus, type ArticlePayload
} from '@/api/admin'
import type { ArticleSummary, CategoryItem } from '@/types/api'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const errorMessage = ref('')
const rows = ref<ArticleSummary[]>([])
const total = ref(0)
const categories = ref<CategoryItem[]>([])
const query = reactive({ page: 1, size: 10, keyword: '', status: '' })

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<ArticlePayload>({
  title: '', slug: '', summary: '', content: '', coverUrl: '', categoryId: null, status: 'draft'
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  slug: [{ pattern: /^[a-z0-9]+(-[a-z0-9]+)*$/, message: '只能小写字母、数字和连字符', trigger: 'blur' }]
}

function statusText(status: string): string {
  return status === 'published' ? '已发布' : status === 'offline' ? '已下线' : '草稿'
}
function statusType(status: string): 'success' | 'info' | 'warning' {
  return status === 'published' ? 'success' : status === 'offline' ? 'info' : 'warning'
}

async function load(): Promise<void> {
  loading.value = true
  errorMessage.value = ''
  try {
    const result = await listArticles({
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
    categories.value = await listCategories('article')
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
  Object.assign(form, { title: '', slug: '', summary: '', content: '', coverUrl: '', categoryId: null, status: 'draft' })
  dialogVisible.value = true
}

async function openEdit(row: ArticleSummary): Promise<void> {
  try {
    const detail = await getArticle(row.id)
    editingId.value = detail.id
    Object.assign(form, {
      title: detail.title, slug: detail.slug, summary: detail.summary ?? '',
      content: detail.content ?? '', coverUrl: detail.coverUrl ?? '',
      categoryId: detail.categoryId ?? null, status: detail.status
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
      await updateArticle(editingId.value, form)
      ElMessage.success('已保存')
    } else {
      await createArticle(form)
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

async function toggleStatus(row: ArticleSummary): Promise<void> {
  const next = row.status === 'published' ? 'offline' : 'published'
  try {
    await updateArticleStatus(row.id, next)
    ElMessage.success(next === 'published' ? '已发布' : '已下线')
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

async function remove(row: ArticleSummary): Promise<void> {
  try {
    await ElMessageBox.confirm('删除后前台不可见，确定删除「' + row.title + '」？', '确认删除', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
  } catch {
    return
  }
  try {
    await deleteArticle(row.id)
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
