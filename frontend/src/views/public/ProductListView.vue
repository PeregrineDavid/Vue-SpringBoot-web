<template>
  <div class="container page">
    <header class="page-head-public">
      <h1>产品中心</h1>
      <p class="lead">按场景选择，支持单点试点与整线部署。</p>
    </header>

    <div class="chips" role="group" aria-label="按分类筛选">
      <button type="button" class="chip" :class="{ active: activeId === null }" @click="selectCategory(null)">全部</button>
      <button
        v-for="c in categories"
        :key="c.id"
        type="button"
        class="chip"
        :class="{ active: activeId === c.id }"
        @click="selectCategory(c.id)"
      >
        {{ c.name }}
      </button>
    </div>

    <StateBlock v-if="state !== 'ok'" :state="state === 'error' ? 'error' : 'loading'" :message="errorMessage" @retry="load" />
    <template v-else>
      <p v-if="rows.length === 0" class="empty-line">该分类下暂无产品</p>
      <div v-else class="card-grid">
        <ContentCard
          v-for="item in rows"
          :key="item.id"
          :title="item.name"
          :summary="item.summary"
          :cover="item.coverUrl"
          :meta="item.priceDisplay || ''"
          :to="'/products/' + item.slug"
        />
      </div>
      <PaginationBar :page="page" :size="size" :total="total" @change="onPageChange" />
    </template>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listCategories, listProducts } from '@/api/public'
import ContentCard from '@/components/ContentCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import StateBlock from '@/components/StateBlock.vue'
import { setPageMeta } from '@/utils/seo'
import type { CategoryItem, ProductSummary } from '@/types/api'

const rows = ref<ProductSummary[]>([])
const categories = ref<CategoryItem[]>([])
const page = ref(1)
const size = 9
const total = ref(0)
const activeId = ref<number | null>(null)
const state = ref<'loading' | 'ok' | 'error'>('loading')
const errorMessage = ref('')

async function load(): Promise<void> {
  state.value = 'loading'
  errorMessage.value = ''
  try {
    const result = await listProducts({
      page: page.value,
      size,
      categoryId: activeId.value ?? undefined,
      sort: 'sortOrder,asc'
    })
    rows.value = result.records
    total.value = result.total
    state.value = 'ok'
  } catch (error) {
    state.value = 'error'
    errorMessage.value = error instanceof Error ? error.message : '加载失败'
  }
}

function selectCategory(id: number | null): void {
  activeId.value = id
  page.value = 1
  load()
}

function onPageChange(next: number): void {
  page.value = next
  load()
}

onMounted(() => {
  setPageMeta({
    title: '产品中心',
    description: '设备联网、质量追溯与产线看板三类产品，支持按场景筛选。',
    canonicalPath: '/products'
  })
})

onMounted(async () => {
  load()
  try {
    categories.value = await listCategories('product')
  } catch {
    categories.value = []
  }
})
</script>
