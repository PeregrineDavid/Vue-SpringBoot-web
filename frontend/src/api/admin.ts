import { get, post, put, del, patch } from './http'
import type {
  AnalyticsOverview, ArticleDetail, ArticleSummary, CategoryItem, ContactMessageDto, PageResult,
  ProductDetail, ProductSummary
} from '@/types/api'

export type ContentStatus = 'draft' | 'published' | 'offline'

export interface ListParams {
  page?: number
  size?: number
  keyword?: string
  status?: string
  sort?: string
}

export interface ArticlePayload {
  title: string
  slug?: string
  summary?: string
  content?: string
  coverUrl?: string
  categoryId?: number | null
  status?: ContentStatus
}

export interface ProductPayload {
  name: string
  slug?: string
  summary?: string
  content?: string
  coverUrl?: string
  categoryId?: number | null
  priceDisplay?: string
  status?: ContentStatus
  sortOrder?: number
}

export interface CategoryPayload {
  name: string
  slug?: string
  sortOrder?: number
}

// ---- 文章 ----
export function listArticles(params: ListParams = {}): Promise<PageResult<ArticleSummary>> {
  return get<PageResult<ArticleSummary>>('/v1/admin/articles', { ...params })
}
export function getArticle(id: number): Promise<ArticleDetail> {
  return get<ArticleDetail>('/v1/admin/articles/' + id)
}
export function createArticle(payload: ArticlePayload): Promise<ArticleDetail> {
  return post<ArticleDetail>('/v1/admin/articles', payload)
}
export function updateArticle(id: number, payload: ArticlePayload): Promise<ArticleDetail> {
  return put<ArticleDetail>('/v1/admin/articles/' + id, payload)
}
export function updateArticleStatus(id: number, status: ContentStatus): Promise<void> {
  return patch<void>('/v1/admin/articles/' + id + '/status', { status })
}
export function deleteArticle(id: number): Promise<void> {
  return del<void>('/v1/admin/articles/' + id)
}

// ---- 产品 ----
export function listProducts(params: ListParams = {}): Promise<PageResult<ProductSummary>> {
  return get<PageResult<ProductSummary>>('/v1/admin/products', { ...params })
}
export function getProduct(id: number): Promise<ProductDetail> {
  return get<ProductDetail>('/v1/admin/products/' + id)
}
export function createProduct(payload: ProductPayload): Promise<ProductDetail> {
  return post<ProductDetail>('/v1/admin/products', payload)
}
export function updateProduct(id: number, payload: ProductPayload): Promise<ProductDetail> {
  return put<ProductDetail>('/v1/admin/products/' + id, payload)
}
export function updateProductStatus(id: number, status: ContentStatus): Promise<void> {
  return patch<void>('/v1/admin/products/' + id + '/status', { status })
}
export function deleteProduct(id: number): Promise<void> {
  return del<void>('/v1/admin/products/' + id)
}

// ---- 分类 ----
export function listCategories(type: 'article' | 'product'): Promise<CategoryItem[]> {
  return get<CategoryItem[]>('/v1/admin/categories', { type })
}
export function createCategory(type: 'article' | 'product', payload: CategoryPayload): Promise<CategoryItem> {
  return post<CategoryItem>('/v1/admin/categories?type=' + type, payload)
}
export function updateCategory(type: 'article' | 'product', id: number, payload: CategoryPayload): Promise<CategoryItem> {
  return put<CategoryItem>('/v1/admin/categories/' + id + '?type=' + type, payload)
}
export function deleteCategory(type: 'article' | 'product', id: number): Promise<void> {
  return del<void>('/v1/admin/categories/' + id + '?type=' + type)
}

// ---- 留言 ----
export function listMessages(params: ListParams = {}): Promise<PageResult<ContactMessageDto>> {
  return get<PageResult<ContactMessageDto>>('/v1/admin/messages', { ...params })
}
export function getMessage(id: number): Promise<ContactMessageDto> {
  return get<ContactMessageDto>('/v1/admin/messages/' + id)
}
export function markMessageHandled(id: number): Promise<void> {
  return patch<void>('/v1/admin/messages/' + id)
}

// ---- 访问统计 ----
export function getAnalyticsOverview(days = 7): Promise<AnalyticsOverview> {
  return get<AnalyticsOverview>('/v1/admin/analytics/overview', { days })
}
export function aggregateAnalytics(date?: string): Promise<void> {
  return post<void>('/v1/admin/analytics/aggregate' + (date ? '?date=' + date : ''), {})
}
