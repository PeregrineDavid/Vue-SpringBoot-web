<template>
  <div class="container page">
    <nav class="breadcrumb" aria-label="面包屑">
      <RouterLink to="/products">产品中心</RouterLink>
      <span aria-hidden="true">/</span>
      <span>{{ product?.name ?? '详情' }}</span>
    </nav>

    <StateBlock v-if="state !== 'ok'" :state="state === 'error' ? 'error' : 'loading'" :message="errorMessage" @retry="load" />

    <div v-else-if="product" class="product-detail">
      <div class="product-media">
        <img v-if="product.coverUrl" :src="product.coverUrl" :alt="product.name" width="720" height="480" />
        <div v-else class="cover-placeholder large" aria-hidden="true">{{ product.name.slice(0, 1) }}</div>
      </div>
      <div class="product-info">
        <h1>{{ product.name }}</h1>
        <p v-if="product.priceDisplay" class="price">{{ product.priceDisplay }}</p>
        <p v-if="product.summary" class="lead">{{ product.summary }}</p>
        <div class="prose">
          <p v-for="(para, index) in paragraphs" :key="index">{{ para }}</p>
        </div>
        <RouterLink class="btn btn-primary" to="/contact">咨询该产品</RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getProduct } from '@/api/public'
import StateBlock from '@/components/StateBlock.vue'
import type { ProductDetail } from '@/types/api'
import { setPageMeta } from '@/utils/seo'

const route = useRoute()
const product = ref<ProductDetail | null>(null)
const state = ref<'loading' | 'ok' | 'error'>('loading')
const errorMessage = ref('')

const paragraphs = computed(() =>
  (product.value?.content ?? '')
    .split(/\n{2,}/)
    .map((p) => p.trim())
    .filter((p) => p.length > 0)
)

async function load(): Promise<void> {
  state.value = 'loading'
  errorMessage.value = ''
  try {
    product.value = await getProduct(String(route.params.slug))
    const current = product.value
    setPageMeta({
      title: current.name,
      description: (current.summary || current.content || '').slice(0, 120),
      canonicalPath: '/products/' + current.slug,
      jsonLd: {
        '@context': 'https://schema.org',
        '@type': 'Product',
        name: current.name,
        description: current.summary || undefined,
        brand: { '@type': 'Organization', name: '示例智能科技' }
      }
    })
    state.value = 'ok'
  } catch (error) {
    state.value = 'error'
    errorMessage.value = error instanceof Error ? error.message : '产品不存在'
  }
}

onMounted(load)
watch(() => route.params.slug, () => { if (route.params.slug) load() })
</script>
