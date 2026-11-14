<template>
  <header class="site-header">
    <div class="container header-inner">
      <RouterLink class="brand" to="/" @click="close">
        <span class="brand-mark" aria-hidden="true"></span>
        <span>示例智能科技</span>
      </RouterLink>

      <button
        class="nav-toggle"
        type="button"
        :aria-expanded="open ? 'true' : 'false'"
        aria-controls="site-nav"
        @click="open = !open"
      >
        <span class="sr-only">{{ open ? '收起导航菜单' : '展开导航菜单' }}</span>
        <span class="nav-toggle-bar" aria-hidden="true"></span>
        <span class="nav-toggle-bar" aria-hidden="true"></span>
        <span class="nav-toggle-bar" aria-hidden="true"></span>
      </button>

      <nav id="site-nav" class="site-nav" :class="{ open }" aria-label="主导航">
        <RouterLink to="/products" @click="close">产品中心</RouterLink>
        <RouterLink to="/news" @click="close">新闻中心</RouterLink>
        <RouterLink to="/about" @click="close">关于我们</RouterLink>
        <RouterLink to="/contact" @click="close">联系我们</RouterLink>
      </nav>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

const open = ref(false)
const route = useRoute()

watch(() => route.fullPath, () => { open.value = false })

function close(): void {
  open.value = false
}
</script>
