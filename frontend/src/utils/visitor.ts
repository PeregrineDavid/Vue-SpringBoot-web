const KEY = 'cms_visitor_key'

/** 第一方随机标识（去标识化，不是匿名数据的承诺），只在浏览器本地保存。 */
export function getVisitorKey(): string {
  let key = ''
  try {
    key = window.localStorage.getItem(KEY) ?? ''
  } catch {
    key = ''
  }
  if (key.length >= 16) return key

  const generated = (window.crypto?.randomUUID?.() ?? fallbackUuid()).replace(/-/g, '')
  try {
    window.localStorage.setItem(KEY, generated)
  } catch {
    // 隐私模式下写不进去：本次会话用内存值即可
  }
  return generated
}

function fallbackUuid(): string {
  return 'xxxxxxxxxxxx4xxxyxxxxxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const r = (Math.random() * 16) | 0
    const v = c === 'x' ? r : (r & 0x3) | 0x8
    return v.toString(16)
  })
}

function deviceType(): string {
  const width = window.innerWidth
  if (width < 768) return 'mobile'
  if (width < 1200) return 'tablet'
  return 'desktop'
}

/**
 * 埋点上报（手册 §8）：不阻塞渲染，失败静默。
 * 服务端会按 UA 判定 bot，客户端无法伪造统计口径。
 */
export function reportVisit(pagePath: string): void {
  const payload = JSON.stringify({
    eventType: 'page_view',
    pagePath,
    visitorKey: getVisitorKey(),
    deviceType: deviceType()
  })

  try {
    if (navigator.sendBeacon) {
      const blob = new Blob([payload], { type: 'application/json' })
      if (navigator.sendBeacon('/api/v1/public/visit', blob)) return
    }
  } catch {
    // 落到 fetch keepalive
  }

  try {
    void fetch('/api/v1/public/visit', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: payload,
      keepalive: true
    })
  } catch {
    // 统计失败不影响业务
  }
}
