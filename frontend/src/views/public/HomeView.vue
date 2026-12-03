<template>
  <div>
    <section class="hero">
      <div class="container hero-inner">
        <div class="hero-text">
          <p class="eyebrow">智能制造 · 工业软件</p>
          <h1>让每一条产线<br />都看得见数据</h1>
          <p class="lead">
            我们为中型制造企业提供设备联网、质量追溯与产线看板，从数据采集到闭环优化，交付可落地的改造方案。
          </p>
          <div class="hero-actions">
            <RouterLink class="btn btn-primary" to="/products">查看产品</RouterLink>
            <RouterLink class="btn btn-secondary" to="/contact">联系我们</RouterLink>
          </div>
        </div>

        <div class="hero-visual" aria-hidden="true">
          <div class="panel panel-main">
            <div class="panel-head">
              <span>OEE · 实时</span>
              <span class="dot-live"></span>
            </div>
            <div class="bars">
              <span></span><span></span><span></span><span></span><span></span><span></span>
            </div>
            <div class="panel-rows"><i></i><i></i><i></i></div>
          </div>
          <div class="panel panel-float">
            <b>92.4%</b>
            <small>本周良率</small>
          </div>
        </div>
      </div>

      <div class="hero-stats">
        <div class="container">
          <div class="stat"><b>120+</b><span>交付项目</span></div>
          <div class="stat"><b>300</b><span>接入产线</span></div>
          <div class="stat"><b>4 周</b><span>单线试点上线</span></div>
        </div>
      </div>
    </section>

    <section class="container section">
      <header class="section-head">
        <h2>核心能力</h2>
        <p>三个模块，覆盖改造项目从采集到运营的主路径。</p>
      </header>
      <div class="feature-grid">
        <article class="feature">
          <span class="feature-num">01</span>
          <h3>设备联网</h3>
          <p>支持主流 PLC 与机床协议接入，边缘网关断网续传，改造周期可控。</p>
        </article>
        <article class="feature">
          <span class="feature-num">02</span>
          <h3>质量追溯</h3>
          <p>按批次与工单关联工艺参数，异常自动标记，追溯从小时级降到分钟级。</p>
        </article>
        <article class="feature">
          <span class="feature-num">03</span>
          <h3>产线看板</h3>
          <p>OEE、良率与节拍实时可视化，支持大屏与移动端，异常自动推送。</p>
        </article>
      </div>
    </section>

    <section class="container section">
      <header class="section-head section-head-row">
        <div>
          <h2>产品</h2>
          <p>按场景组合，可按需裁剪。</p>
        </div>
        <RouterLink class="text-link" to="/products">全部产品 →</RouterLink>
      </header>
      <StateBlock v-if="state !== 'ok'" :state="state === 'error' ? 'error' : 'loading'" :message="errorMessage" @retry="load" />
      <div v-else-if="products.length === 0" class="empty-line">暂无产品</div>
      <div v-else class="card-grid">
        <ContentCard
          v-for="item in products"
          :key="item.id"
          :title="item.name"
          :summary="item.summary"
          :cover="item.coverUrl"
          :meta="item.priceDisplay || ''"
          :to="'/products/' + item.slug"
        />
      </div>
    </section>

    <section class="container section">
      <header class="section-head section-head-row">
        <div>
          <h2>新闻</h2>
          <p>项目进展与行业观察。</p>
        </div>
        <RouterLink class="text-link" to="/news">全部新闻 →</RouterLink>
      </header>
      <StateBlock v-if="state !== 'ok'" :state="state === 'error' ? 'error' : 'loading'" :message="errorMessage" @retry="load" />
      <div v-else-if="articles.length === 0" class="empty-line">暂无新闻</div>
      <ul v-else class="news-list">
        <li v-for="item in articles" :key="item.id">
          <RouterLink :to="'/news/' + item.slug">
            <time :datetime="item.publishedAt || undefined">{{ item.publishedAt ? formatDate(item.publishedAt) : '—' }}</time>
            <div class="news-body">
              <span class="news-title">{{ item.title }}</span>
              <span v-if="item.summary" class="news-summary">{{ item.summary }}</span>
            </div>
            <span class="news-arrow" aria-hidden="true">→</span>
          </RouterLink>
        </li>
      </ul>
    </section>

    <section class="cta-band">
      <div class="container cta-inner">
        <h2>需要一份改造评估？</h2>
        <p>我们用一周时间给出产线现状诊断与分阶段实施建议。</p>
        <RouterLink class="btn btn-primary" to="/contact">提交需求</RouterLink>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listArticles, listProducts } from '@/api/public'
import ContentCard from '@/components/ContentCard.vue'
import StateBlock from '@/components/StateBlock.vue'
import type { ArticleSummary, ProductSummary } from '@/types/api'
import { formatDate } from '@/utils/format'
import { organizationJsonLd, setPageMeta } from '@/utils/seo'

const products = ref<ProductSummary[]>([])
const articles = ref<ArticleSummary[]>([])
const state = ref<'loading' | 'ok' | 'error'>('loading')
const errorMessage = ref('')

async function load(): Promise<void> {
  state.value = 'loading'
  errorMessage.value = ''
  try {
    const [productPage, articlePage] = await Promise.all([
      listProducts({ size: 3, sort: 'sortOrder,asc' }),
      listArticles({ size: 3, sort: 'publishedAt,desc' })
    ])
    products.value = productPage.records
    articles.value = articlePage.records
    state.value = 'ok'
  } catch (error) {
    state.value = 'error'
    errorMessage.value = error instanceof Error ? error.message : '加载失败'
  }
}

onMounted(() => {
  setPageMeta({
    title: '首页',
    description: '示例智能科技提供设备联网、质量追溯与产线看板，帮助中型制造企业完成数字化改造。',
    canonicalPath: '/',
    jsonLd: organizationJsonLd()
  })
  load()
})
</script>
