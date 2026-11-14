import { get, post } from './http'
import type {
  ArticleDetail, ArticleSummary, CategoryItem, PageResult, PingResult, ProductDetail, ProductSummary
} from '@/types/api'

export interface ListQuery {
  page?: number
  size?: number
  category?: string
  categoryId?: number
  keyword?: string
  sort?: string
}

export function ping(): Promise<PingResult> {
  return get<PingResult>('/v1/public/ping')
}

export function listArticles(query: ListQuery = {}): Promise<PageResult<ArticleSummary>> {
  return get<PageResult<ArticleSummary>>('/v1/public/articles', { ...query })
}

export function getArticle(slug: string): Promise<ArticleDetail> {
  return get<ArticleDetail>('/v1/public/articles/' + encodeURIComponent(slug))
}

export function listProducts(query: ListQuery = {}): Promise<PageResult<ProductSummary>> {
  return get<PageResult<ProductSummary>>('/v1/public/products', { ...query })
}

export function getProduct(slug: string): Promise<ProductDetail> {
  return get<ProductDetail>('/v1/public/products/' + encodeURIComponent(slug))
}

export function listCategories(type: 'article' | 'product'): Promise<CategoryItem[]> {
  return get<CategoryItem[]>('/v1/public/categories', { type })
}

export interface ContactPayload {
  name: string
  email: string
  phone?: string
  content: string
  consent: boolean
}

export function submitContact(payload: ContactPayload): Promise<{ id: number }> {
  return post<{ id: number }>('/v1/public/contact', payload)
}
