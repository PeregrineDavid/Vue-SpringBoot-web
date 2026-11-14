<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="admin-brand">内容管理后台</div>
      <nav class="admin-nav" aria-label="后台导航">
        <RouterLink to="/admin" exact-active-class="active">概览</RouterLink>
        <RouterLink to="/admin/articles" active-class="active">文章管理</RouterLink>
        <RouterLink to="/admin/products" active-class="active">产品管理</RouterLink>
        <RouterLink to="/admin/categories" active-class="active">分类管理</RouterLink>
        <RouterLink to="/admin/messages" active-class="active">留言管理</RouterLink>
        <RouterLink to="/admin/analytics" active-class="active">访问统计</RouterLink>
      </nav>
    </aside>
    <div class="admin-body">
      <header class="admin-topbar">
        <span>{{ displayName }} · 仅限授权管理员访问</span>
        <button type="button" class="link-button" @click="onLogout">退出登录</button>
      </header>
      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
// 样式只在后台路由加载，公开站不会下载这段 CSS
import 'element-plus/dist/index.css'
import { logout as apiLogout } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const displayName = computed(() => auth.user?.nickname || auth.user?.username || '管理员')

async function onLogout(): Promise<void> {
  try {
    await apiLogout()
  } catch {
    // 登出接口失败不影响本地清理：令牌只存在内存
  }
  auth.logout()
  router.push({ name: 'admin-login' })
}
</script>
