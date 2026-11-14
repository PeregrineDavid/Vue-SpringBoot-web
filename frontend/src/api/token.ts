// 令牌只保存在内存中（手册 §7.1 已定死）：不写 localStorage / sessionStorage / Cookie。
// 页面刷新后令牌丢失、需要重新登录，这是刻意接受的代价。
let accessToken: string | null = null

export function getAccessToken(): string | null {
  return accessToken
}

export function setAccessToken(next: string | null): void {
  accessToken = next
}
