<template>
  <div class="state-block-c" role="status" aria-live="polite">
    <template v-if="state === 'loading'">
      <span class="spinner" aria-hidden="true"></span>
      <p>{{ message || '加载中…' }}</p>
    </template>
    <template v-else-if="state === 'error'">
      <p class="state-error">{{ message || '加载失败' }}</p>
      <button type="button" class="btn btn-secondary" @click="$emit('retry')">重试</button>
    </template>
    <template v-else>
      <p class="state-empty">{{ message || '暂无内容' }}</p>
      <slot />
    </template>
  </div>
</template>

<script setup lang="ts">
defineProps<{ state: 'loading' | 'error' | 'empty'; message?: string }>()
defineEmits<{ (e: 'retry'): void }>()
</script>
