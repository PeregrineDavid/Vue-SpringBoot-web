import { get, post } from './http'
import type { CurrentUser } from '@/types/api'

export interface LoginPayload {
  username: string
  password: string
}

export interface LoginResult {
  accessToken: string
  user: CurrentUser
}

// 手册 §7.3：认证接口在 /api/v1/auth/*
export function login(payload: LoginPayload): Promise<LoginResult> {
  return post<LoginResult>('/v1/auth/login', payload)
}

export function me(): Promise<CurrentUser> {
  return get<CurrentUser>('/v1/auth/me')
}

// 手册 §7.1：登出只是客户端丢令牌，服务端不做黑名单
export function logout(): Promise<void> {
  return post<void>('/v1/auth/logout')
}
