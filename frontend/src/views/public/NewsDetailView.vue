<template>
  <div class="container page">
    <nav class="breadcrumb" aria-label="面包屑">
      <RouterLink to="/news">新闻中心</RouterLink>
      <span aria-hidden="true">/</span>
      <span>{{ article?.title ?? '详情' }}</span>
    </nav>

    <StateBlock v-if="state !== 'ok'" :state="state === 'error' ? 'error' : 'loading'" :message="errorMessage" @retry="load" />

    <article v-else-if="article" class="article">
      <h1>{{ article.title }}</h1>
      <p class="article-meta">
        <time v-if="article.publishedAt" :datetime="article.publishedAt">{{ formatDate(article.publishedAt) }}</time>
        <span v-if="article.viewCount !== undefined">阅读 {{ article.viewCount }}</span>
      </p>
      <img v-if="article.coverUrl" class="article-cover" :src="article.coverUrl" :alt="article.title" width="960" height="540" />
      <div class="prose">
        <p v-for="(para, index) in paragraphs" :key="index">{{ para }}</p>
      </div>
      <RouterLink class="text-link" to="/news">← 返回新闻列表</RouterLink>
    </article>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getArticle } from '@/api/public'
import StateBlock from '@/components/StateBlock.vue'
import type { ArticleDetail } from '@/types/api'
import { formatDate } from '@/utils/format'
import { setPageMeta } from '@/utils/seo'

const route = useRoute()
const article = ref<ArticleDetail | null>(null)
const state = ref<'loading' | 'ok' | 'error'>('loading')
const errorMessage = ref('')

const paragraphs = computed(() =>
  (article.value?.content ?? '')
    .split(/\n{2,}/)
    .map((p) => p.trim())
    .filter((p) => p.length > 0)
)

async function load(): Promise<void> {
  state.value = 'loading'
  errorMessage.value = ''
  try {
    article.value = await getArticle(String(route.params.slug))
    const current = article.value
    setPageMeta({
      title: current.title,
      description: (current.summary || current.content || '').slice(0, 120),
      canonicalPath: '/news/' + current.slug,
      jsonLd: {
        '@context': 'https://schema.org',
        '@type': 'Article',
        headline: current.title,
        description: current.summary || undefined,
        datePublished: current.publishedAt || undefined,
        mainEntityOfPage: window.location.href,
        publisher: { '@type': 'Organization', name: '示例智能科技' }
      }
    })
    state.value = 'ok'
  } catch (error) {
    state.value = 'error'
    errorMessage.value = error instanceof Error ? error.message : '文章不存在'
  }
}

onMounted(load)
watch(() => route.params.slug, () => { if (route.params.slug) load() })
</script>
