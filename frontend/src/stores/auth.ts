import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { setAccessToken } from '@/api/token'
import type { CurrentUser } from '@/types/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(null)
  const user = ref<CurrentUser | null>(null)
  const isAuthenticated = computed(() => Boolean(token.value))

  function applyToken(next: string | null): void {
    token.value = next
    setAccessToken(next)
  }

  function setUser(next: CurrentUser | null): void {
    user.value = next
  }

  function logout(): void {
    applyToken(null)
    setUser(null)
  }

  return { token, user, isAuthenticated, applyToken, setUser, logout }
})
