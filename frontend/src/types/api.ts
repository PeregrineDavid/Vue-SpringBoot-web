// 与手册 §7.1 保持一致：{ code, message, data, requestId }
export interface ApiResult<T> {
  code: number
  message: string
  data: T
  requestId?: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

export type ContentStatus = 'draft' | 'published' | 'offline'

export interface ArticleSummary {
  id: number
  title: string
  slug: string
  summary?: string | null
  coverUrl?: string | null
  categoryId?: number | null
  status: ContentStatus
  publishedAt?: string | null
  viewCount?: number
  createdAt?: string | null
}

export interface ArticleDetail extends ArticleSummary {
  content?: string | null
}

export interface ProductSummary {
  id: number
  name: string
  slug: string
  summary?: string | null
  coverUrl?: string | null
  categoryId?: number | null
  priceDisplay?: string | null
  status: ContentStatus
  publishedAt?: string | null
  sortOrder?: number
  createdAt?: string | null
}

export interface ProductDetail extends ProductSummary {
  content?: string | null
}

export interface CategoryItem {
  id: number
  name: string
  slug: string
  sortOrder?: number
  type?: 'article' | 'product'
}

export interface CurrentUser {
  id: number
  username: string
  nickname?: string | null
  permissions: string[]
}

export interface PingResult {
  status: string
  time: string
}

export interface ContactMessageDto {
  id: number
  name: string
  email: string
  phone?: string | null
  content: string
  consentAt: string
  status: 'new' | 'handled'
  handledBy?: number | null
  handledAt?: string | null
  createdAt: string
}

export interface AnalyticsDayPoint {
  date: string
  pv: number
  uv: number
}

export interface AnalyticsPageStat {
  pagePath: string
  pv: number
  uv: number
}

export interface AnalyticsOverview {
  totalPv: number
  totalUv: number
  days: AnalyticsDayPoint[]
  topPages: AnalyticsPageStat[]
}
