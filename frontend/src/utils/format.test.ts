import { describe, expect, it } from 'vitest'
import { formatDate, formatDateTime, maskPhone, truncate } from './format'

describe('formatDate', () => {
  it('带时区的 ISO 时间按 Asia/Shanghai 展示', () => {
    expect(formatDate('2026-11-10T08:30:00Z')).toBe('2026-11-10')
  })

  it('后端返回的不带时区时间按 UTC 解释', () => {
    expect(formatDate('2026-11-10T20:00:00')).toBe('2026-11-11')
  })

  it('空值与非法值返回占位符', () => {
    expect(formatDate(null)).toBe('—')
    expect(formatDate('not-a-date')).toBe('—')
  })
})

describe('formatDateTime', () => {
  it('UTC 转本地日期时间', () => {
    expect(formatDateTime('2026-11-10T16:30:00')).toBe('2026-11-11 00:30')
  })
})

describe('truncate', () => {
  it('超长截断并加省略号', () => {
    expect(truncate('abcdef', 3)).toBe('abc…')
  })
})

describe('maskPhone', () => {
  it('保留前三后四', () => {
    expect(maskPhone('13800008888')).toBe('138****8888')
  })
})
