<template>
  <section class="admin-page">
    <h1>概览</h1>
    <div class="stat-grid">
      <div class="stat-card">
        <span class="stat-label">文章</span>
        <strong class="stat-value">{{ articleTotal }}</strong>
        <RouterLink to="/admin/articles">去管理</RouterLink>
      </div>
      <div class="stat-card">
        <span class="stat-label">产品</span>
        <strong class="stat-value">{{ productTotal }}</strong>
        <RouterLink to="/admin/products">去管理</RouterLink>
      </div>
      <div class="stat-card">
        <span class="stat-label">当前账号</span>
        <strong class="stat-value">{{ auth.user?.username ?? '—' }}</strong>
        <span class="stat-hint">权限点 {{ auth.user?.permissions.length ?? 0 }} 个</span>
      </div>
    </div>
    <p class="muted">访问统计看板属 P1（T11），当前未实现。</p>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listArticles, listProducts } from '@/api/admin'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const articleTotal = ref(0)
const productTotal = ref(0)

onMounted(async () => {
  try {
    const [articles, products] = await Promise.all([listArticles({ size: 1 }), listProducts({ size: 1 })])
    articleTotal.value = articles.total
    productTotal.value = products.total
  } catch {
    // 概览失败不阻塞页面，具体错误在各自管理页展示
  }
})
</script>
