<template>
  <section class="admin-page">
    <header class="page-head">
      <h1>留言管理</h1>
      <el-select v-model="status" placeholder="全部状态" clearable style="width: 140px" @change="search">
        <el-option label="待处理" value="new" />
        <el-option label="已处理" value="handled" />
      </el-select>
    </header>

    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" class="state-block">
      <el-button size="small" @click="load">重试</el-button>
    </el-alert>

    <el-table v-else :data="rows" v-loading="loading" border empty-text="暂无留言" class="state-block">
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
      <el-table-column prop="phone" label="电话" width="140">
        <template #default="{ row }">{{ row.phone || '—' }}</template>
      </el-table-column>
      <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'handled' ? 'success' : 'warning'" size="small">
            {{ row.status === 'handled' ? '已处理' : '待处理' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" width="170">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row as ContactMessageDto)">详情</el-button>
          <el-button v-if="row.status !== 'handled'" link type="primary" @click="markHandled(row as ContactMessageDto)">
            标记已处理
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="!errorMessage"
      class="pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="size"
      :current-page="page"
      @current-change="onPageChange"
    />

    <el-dialog v-model="detailVisible" title="留言详情" width="640px">
      <dl v-if="detail" class="detail-list">
        <dt>姓名</dt><dd>{{ detail.name }}</dd>
        <dt>邮箱</dt><dd>{{ detail.email }}</dd>
        <dt>电话</dt><dd>{{ detail.phone || '—' }}</dd>
        <dt>同意时间</dt><dd>{{ formatDateTime(detail.consentAt) }}</dd>
        <dt>提交时间</dt><dd>{{ formatDateTime(detail.createdAt) }}</dd>
        <dt>状态</dt><dd>{{ detail.status === 'handled' ? '已处理' : '待处理' }}</dd>
        <dt>内容</dt><dd class="detail-content">{{ detail.content }}</dd>
      </dl>
      <p class="muted">邮箱与电话已脱敏展示；本版本不提供查看完整信息入口。</p>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="detail && detail.status !== 'handled'" type="primary" @click="markHandled(detail)">
          标记已处理
        </el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElAlert, ElButton, ElDialog, ElMessage, ElOption, ElPagination, ElSelect, ElTable, ElTableColumn, ElTag } from 'element-plus'
import { getMessage, listMessages, markMessageHandled } from '@/api/admin'
import type { ContactMessageDto } from '@/types/api'
import { formatDateTime } from '@/utils/format'

const rows = ref<ContactMessageDto[]>([])
const loading = ref(false)
const errorMessage = ref('')
const status = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const detailVisible = ref(false)
const detail = ref<ContactMessageDto | null>(null)

async function load(): Promise<void> {
  loading.value = true
  errorMessage.value = ''
  try {
    const result = await listMessages({ page: page.value, size, status: status.value || undefined })
    rows.value = result.records
    total.value = result.total
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载失败'
  } finally {
    loading.value = false
  }
}

function search(): void {
  page.value = 1
  load()
}

function onPageChange(next: number): void {
  page.value = next
  load()
}

async function openDetail(row: ContactMessageDto): Promise<void> {
  try {
    detail.value = await getMessage(row.id)
    detailVisible.value = true
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载详情失败')
  }
}

async function markHandled(row: ContactMessageDto): Promise<void> {
  try {
    await markMessageHandled(row.id)
    ElMessage.success('已标记为已处理')
    detailVisible.value = false
    await load()
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

onMounted(load)
</script>
