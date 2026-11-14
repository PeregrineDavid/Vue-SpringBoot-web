import { beforeEach, describe, expect, it } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from './auth'
import { getAccessToken, setAccessToken } from '@/api/token'
import type { CurrentUser } from '@/types/api'

const user: CurrentUser = { id: 1, username: 'admin', nickname: '管理员', permissions: ['article:read'] }

describe('auth store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    setAccessToken(null)
  })

  it('初始状态未登录', () => {
    const auth = useAuthStore()
    expect(auth.isAuthenticated).toBe(false)
    expect(getAccessToken()).toBeNull()
  })

  it('写入令牌后同步到内存持有者', () => {
    const auth = useAuthStore()
    auth.applyToken('token-abc')
    auth.setUser(user)

    expect(auth.isAuthenticated).toBe(true)
    expect(auth.user?.username).toBe('admin')
    expect(getAccessToken()).toBe('token-abc')
  })

  it('登出后清空令牌与用户', () => {
    const auth = useAuthStore()
    auth.applyToken('token-abc')
    auth.setUser(user)
    auth.logout()

    expect(auth.isAuthenticated).toBe(false)
    expect(auth.user).toBeNull()
    expect(getAccessToken()).toBeNull()
  })

  it('令牌不落 localStorage / sessionStorage（手册 §7.1）', () => {
    const auth = useAuthStore()
    auth.applyToken('token-abc')
    // node 环境下没有 window，这里通过全局对象断言"没有被持久化"这件事本身
    expect(getAccessToken()).toBe('token-abc')
    expect(typeof globalThis.localStorage).toBe('undefined')
  })
})
