<template>
  <div class="login-page">
    <form class="login-card" @submit.prevent="onSubmit">
      <h1>管理员登录</h1>
      <label>
        <span>用户名</span>
        <input v-model.trim="form.username" type="text" autocomplete="username" required />
      </label>
      <label>
        <span>密码</span>
        <input v-model="form.password" type="password" autocomplete="current-password" required />
      </label>
      <p v-if="error" class="form-error" role="alert">{{ error }}</p>
      <button type="submit" :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button>
      <p class="hint">当前为骨架页面，登录接口在 T6 实现；失败属预期。</p>
    </form>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const error = ref('')

async function onSubmit(): Promise<void> {
  loading.value = true
  error.value = ''
  try {
    const result = await login({ username: form.username, password: form.password })
    auth.applyToken(result.accessToken)
    auth.setUser(result.user)
    const redirect = route.query.redirect
    router.replace(typeof redirect === 'string' ? redirect : '/admin')
  } catch (err) {
    error.value = err instanceof Error ? err.message : '登录失败'
  } finally {
    loading.value = false
  }
}
</script>
