<template>
  <div class="container page">
    <header class="page-head-public">
      <h1>新闻中心</h1>
      <p class="lead">项目进展、行业观察与产品更新。</p>
    </header>

    <div class="chips" role="group" aria-label="按分类筛选">
      <button type="button" class="chip" :class="{ active: !activeCategory }" @click="selectCategory('')">全部</button>
      <button
        v-for="c in categories"
        :key="c.id"
        type="button"
        class="chip"
        :class="{ active: activeCategory === c.slug }"
        @click="selectCategory(c.slug)"
      >
        {{ c.name }}
      </button>
    </div>

    <StateBlock v-if="state !== 'ok'" :state="state === 'error' ? 'error' : 'loading'" :message="errorMessage" @retry="load" />
    <template v-else>
      <p v-if="rows.length === 0" class="empty-line">该分类下暂无新闻</p>
      <div v-else class="card-grid">
        <ContentCard
          v-for="item in rows"
          :key="item.id"
          :title="item.title"
          :summary="item.summary"
          :cover="item.coverUrl"
          :meta="item.publishedAt ? formatDate(item.publishedAt) : ''"
          :to="'/news/' + item.slug"
        />
      </div>
      <PaginationBar :page="page" :size="size" :total="total" @change="onPageChange" />
    </template>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listArticles, listCategories } from '@/api/public'
import ContentCard from '@/components/ContentCard.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import StateBlock from '@/components/StateBlock.vue'
import { setPageMeta } from '@/utils/seo'
import type { ArticleSummary, CategoryItem } from '@/types/api'
import { formatDate } from '@/utils/format'

const rows = ref<ArticleSummary[]>([])
const categories = ref<CategoryItem[]>([])
const page = ref(1)
const size = 9
const total = ref(0)
const activeCategory = ref('')
const state = ref<'loading' | 'ok' | 'error'>('loading')
const errorMessage = ref('')

async function load(): Promise<void> {
  state.value = 'loading'
  errorMessage.value = ''
  try {
    const result = await listArticles({
      page: page.value,
      size,
      category: activeCategory.value || undefined,
      sort: 'publishedAt,desc'
    })
    rows.value = result.records
    total.value = result.total
    state.value = 'ok'
  } catch (error) {
    state.value = 'error'
    errorMessage.value = error instanceof Error ? error.message : '加载失败'
  }
}

function selectCategory(slug: string): void {
  activeCategory.value = slug
  page.value = 1
  load()
}

function onPageChange(next: number): void {
  page.value = next
  load()
}

onMounted(() => {
  setPageMeta({
    title: '新闻中心',
    description: '项目进展、行业观察与产品更新，按分类浏览。',
    canonicalPath: '/news'
  })
})

onMounted(async () => {
  load()
  try {
    categories.value = await listCategories('article')
  } catch {
    categories.value = []
  }
})
</script>
