<template>
  <div class="container page">
    <h1>隐私政策</h1>
    <p class="notice">
      本站为课程演示站点，数据均为虚构，且当前使用 HTTP 明文传输，请勿提交真实个人信息。
    </p>

    <section class="prose-block">
      <h2>我们收集哪些信息</h2>
      <ul>
        <li>联系表单：姓名、邮箱、电话（选填）、留言内容</li>
        <li>访问统计：页面路径、设备类型、来源主机名，以及浏览器生成的随机标识</li>
      </ul>
      <p>我们不收集身份证号、住址、精确位置等与业务无关的信息。</p>
    </section>

    <section class="prose-block">
      <h2>用途与依据</h2>
      <p>联系信息仅用于回复咨询；访问统计用于了解页面使用情况。提交表单前需主动勾选同意。</p>
    </section>

    <section class="prose-block">
      <h2>保存期限</h2>
      <p>留言默认保留 12 个月，到期后删除或不可逆匿名化；访问明细保留 90 天。</p>
    </section>

    <section class="prose-block">
      <h2>你的权利</h2>
      <p>你可以要求查询、更正或删除你提交的信息，通过联系我们页面提交请求。</p>
    </section>

    <section class="prose-block">
      <h2>传输安全</h2>
      <p>
        当前演示环境未启用 HTTPS，数据传输未加密。正式上线前会启用 HTTPS 并更新本页说明。
      </p>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { setPageMeta } from '@/utils/seo'

onMounted(() => {
  setPageMeta({
    title: '隐私政策',
    description: '本站收集哪些信息、用于什么目的、保存多久，以及你可以如何要求删除。',
    canonicalPath: '/privacy'
  })
})
</script>
