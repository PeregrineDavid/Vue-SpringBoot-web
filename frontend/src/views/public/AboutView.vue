<template>
  <div class="container page">
    <h1>关于我们</h1>
    <p class="lead">示例智能科技是一家虚构的智能制造解决方案公司，本页内容仅用于课程项目演示。</p>

    <section class="prose-block">
      <h2>我们做什么</h2>
      <p>
        面向中型制造企业，提供设备联网、质量追溯与产线看板三类产品，并以咨询方式交付改造方案。
        项目通常从单条产线试点开始，验证效果后再横向复制。
      </p>
    </section>

    <section class="prose-block">
      <h2>交付方式</h2>
      <ul>
        <li>现状诊断：梳理设备、工艺与数据链路，输出改造可行性评估</li>
        <li>试点实施：选择一条产线，四周内完成采集与看板上线</li>
        <li>复制推广：沉淀标准模板，按车间逐步扩展</li>
      </ul>
    </section>

    <section class="prose-block">
      <h2>团队</h2>
      <p>团队由工业工程、自动化与软件工程师组成，规模约 30 人。此处不展示真实人员信息。</p>
    </section>

    <section class="prose-block">
      <h2>联系我们</h2>
      <p>合作咨询请前往 <RouterLink class="text-link" to="/contact">联系我们</RouterLink> 页面。</p>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { organizationJsonLd, setPageMeta } from '@/utils/seo'

onMounted(() => {
  setPageMeta({
    title: '关于我们',
    description: '了解示例智能科技的业务范围、交付方式与团队构成（课程演示用虚构企业）。',
    canonicalPath: '/about',
    jsonLd: organizationJsonLd()
  })
})
</script>
