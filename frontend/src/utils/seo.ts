/**
 * 页面级 SEO：title / description / canonical / JSON-LD。
 * 详情页在数据到达后调用；路由切换时由 router.afterEach 清掉旧的 JSON-LD。
 */
export interface PageMeta {
  title?: string
  description?: string
  canonicalPath?: string
  jsonLd?: Record<string, unknown>
}

const JSON_LD_ID = 'page-jsonld'

function upsertMeta(name: string, content: string): void {
  let tag = document.head.querySelector<HTMLMetaElement>('meta[name="' + name + '"]')
  if (!tag) {
    tag = document.createElement('meta')
    tag.setAttribute('name', name)
    document.head.appendChild(tag)
  }
  tag.setAttribute('content', content)
}

function upsertCanonical(href: string): void {
  let link = document.head.querySelector<HTMLLinkElement>('link[rel="canonical"]')
  if (!link) {
    link = document.createElement('link')
    link.rel = 'canonical'
    document.head.appendChild(link)
  }
  link.href = href
}

export function setPageMeta(meta: PageMeta): void {
  const base = import.meta.env.VITE_APP_TITLE || '企业官网'
  if (meta.title) {
    document.title = meta.title + ' | ' + base
  }
  if (meta.description) {
    upsertMeta('description', meta.description)
  }
  if (meta.canonicalPath) {
    upsertCanonical(window.location.origin + meta.canonicalPath)
  }
  if (meta.jsonLd) {
    clearJsonLd()
    const script = document.createElement('script')
    script.id = JSON_LD_ID
    script.type = 'application/ld+json'
    script.textContent = JSON.stringify(meta.jsonLd)
    document.head.appendChild(script)
  }
}

export function clearJsonLd(): void {
  document.getElementById(JSON_LD_ID)?.remove()
}

export function organizationJsonLd(): Record<string, unknown> {
  return {
    '@context': 'https://schema.org',
    '@type': 'Organization',
    name: '示例智能科技',
    url: window.location.origin,
    description: '面向中型制造企业的智能制造解决方案提供商（课程演示用虚构企业）'
  }
}
