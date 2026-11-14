/**
 * 后端按手册 §6.1 存 UTC，且 LocalDateTime 序列化后不带时区（如 2026-11-11T21:10:26）。
 * 展示统一转成 Asia/Shanghai，避免 8 小时偏差。
 */
const NAIVE = /^\d{4}-\d{2}-\d{2}[T ]\d{2}:\d{2}(:\d{2})?(\.\d+)?$/

function toDate(input: string | number | Date): Date {
  if (input instanceof Date) return input
  if (typeof input === 'number') return new Date(input)
  const text = input.trim()
  if (NAIVE.test(text)) {
    return new Date(text.replace(' ', 'T') + 'Z')
  }
  return new Date(text)
}

function partsOf(date: Date, withTime: boolean): string {
  const options: Intl.DateTimeFormatOptions = withTime
    ? { timeZone: 'Asia/Shanghai', year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', hour12: false }
    : { timeZone: 'Asia/Shanghai', year: 'numeric', month: '2-digit', day: '2-digit' }
  const parts = new Intl.DateTimeFormat('zh-CN', options).formatToParts(date)
  const pick = (type: string) => parts.find((p) => p.type === type)?.value ?? ''
  const day = pick('year') + '-' + pick('month') + '-' + pick('day')
  return withTime ? day + ' ' + pick('hour') + ':' + pick('minute') : day
}

export function formatDate(input?: string | number | Date | null, fallback = '—'): string {
  if (input === null || input === undefined || input === '') return fallback
  const date = toDate(input)
  if (Number.isNaN(date.getTime())) return fallback
  return partsOf(date, false)
}

export function formatDateTime(input?: string | number | Date | null, fallback = '—'): string {
  if (input === null || input === undefined || input === '') return fallback
  const date = toDate(input)
  if (Number.isNaN(date.getTime())) return fallback
  return partsOf(date, true)
}

export function truncate(text: string, max = 80): string {
  if (max <= 0) return ''
  const plain = text.trim()
  return plain.length <= max ? plain : plain.slice(0, max) + '…'
}

export function maskPhone(phone?: string | null): string {
  if (!phone) return '—'
  return phone.length >= 7 ? phone.slice(0, 3) + '****' + phone.slice(-4) : phone
}
