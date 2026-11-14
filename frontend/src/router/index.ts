import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { getAccessToken } from '@/api/token'
import { reportVisit } from '@/utils/visitor'
import { clearJsonLd } from '@/utils/seo'

// 路由与手册 §3.2 一一对应：公开 8 条（含 /privacy），后台 6 条
const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layouts/PublicLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('@/views/public/HomeView.vue'), meta: { title: '首页' } },
      { path: 'products', name: 'products', component: () => import('@/views/public/ProductListView.vue'), meta: { title: '产品中心' } },
      { path: 'products/:slug', name: 'product-detail', component: () => import('@/views/public/ProductDetailView.vue'), props: true, meta: { title: '产品详情' } },
      { path: 'news', name: 'news', component: () => import('@/views/public/NewsListView.vue'), meta: { title: '新闻中心' } },
      { path: 'news/:slug', name: 'news-detail', component: () => import('@/views/public/NewsDetailView.vue'), props: true, meta: { title: '新闻详情' } },
      { path: 'about', name: 'about', component: () => import('@/views/public/AboutView.vue'), meta: { title: '关于我们' } },
      { path: 'contact', name: 'contact', component: () => import('@/views/public/ContactView.vue'), meta: { title: '联系我们' } },
      { path: 'privacy', name: 'privacy', component: () => import('@/views/public/PrivacyView.vue'), meta: { title: '隐私政策' } }
    ]
  },
  {
    path: '/admin/login',
    name: 'admin-login',
    component: () => import('@/views/admin/LoginView.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'admin-dashboard', component: () => import('@/views/admin/DashboardView.vue'), meta: { title: '后台首页' } },
      { path: 'articles', name: 'admin-articles', component: () => import('@/views/admin/ArticleListView.vue'), meta: { title: '文章管理' } },
      { path: 'products', name: 'admin-products', component: () => import('@/views/admin/ProductListView.vue'), meta: { title: '产品管理' } },
      { path: 'categories', name: 'admin-categories', component: () => import('@/views/admin/CategoryListView.vue'), meta: { title: '分类管理' } },
      { path: 'messages', name: 'admin-messages', component: () => import('@/views/admin/MessageListView.vue'), meta: { title: '留言管理' } },
      { path: 'analytics', name: 'admin-analytics', component: () => import('@/views/admin/AnalyticsView.vue'), meta: { title: '访问统计' } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/public/NotFoundView.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 前端守卫只是体验层；真正的鉴权必须在后端（手册 §10.4）
router.beforeEach((to) => {
  if (to.meta.requiresAuth && !getAccessToken()) {
    return { name: 'admin-login', query: { redirect: to.fullPath } }
  }
  return true
})

router.afterEach((to) => {
  const base = import.meta.env.VITE_APP_TITLE || '企业官网'
  const title = to.meta.title as string | undefined
  document.title = title ? title + ' | ' + base : base

  // 结构化数据不跨路由复用，避免上一页的 JSON-LD 残留在新页面上
  clearJsonLd()

  // 访问埋点（手册 §8）：后台路由与管理员登录态不计入统计
  if (!to.path.startsWith('/admin') && !getAccessToken()) {
    reportVisit(to.fullPath)
  }
})

export default router
