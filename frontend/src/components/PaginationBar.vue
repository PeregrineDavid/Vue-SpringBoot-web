<template>
  <nav v-if="total > size" class="pager-nav" aria-label="分页">
    <button type="button" class="btn btn-secondary" :disabled="page <= 1" @click="$emit('change', page - 1)">
      上一页
    </button>
    <span class="pager-info">第 {{ page }} / {{ Math.max(1, Math.ceil(total / size)) }} 页</span>
    <button
      type="button"
      class="btn btn-secondary"
      :disabled="page >= Math.ceil(total / size)"
      @click="$emit('change', page + 1)"
    >
      下一页
    </button>
  </nav>
</template>

<script setup lang="ts">
defineProps<{ page: number; size: number; total: number }>()
defineEmits<{ (e: 'change', page: number): void }>()
</script>
