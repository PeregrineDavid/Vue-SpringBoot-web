<template>
  <article class="card">
    <RouterLink :to="to" class="card-link">
      <div class="card-cover" aria-hidden="true">
        <img v-if="cover" :src="cover" :alt="title" width="640" height="360" loading="lazy" />
        <span v-else class="cover-placeholder">{{ initial }}</span>
      </div>
      <div class="card-body">
        <h3 class="card-title">{{ title }}</h3>
        <p v-if="summary" class="card-summary">{{ summary }}</p>
        <p v-if="meta" class="card-meta">{{ meta }}</p>
      </div>
    </RouterLink>
  </article>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  title: string
  summary?: string | null
  cover?: string | null
  meta?: string
  to: string
}>()

const initial = computed(() => (props.title ? props.title.slice(0, 1) : '·'))
</script>
