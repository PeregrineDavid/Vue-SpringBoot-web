<template>
  <div class="container page">
    <header class="page-head-public">
      <h1>联系我们</h1>
      <p class="lead">留下需求与联系方式，我们会在一个工作日内回复。</p>
    </header>

    <div class="contact-grid">
      <section class="contact-info">
        <h2>联系方式</h2>
        <ul class="info-list">
          <li><span>邮箱</span> hello@example.com（虚构）</li>
          <li><span>电话</span> 000-0000-0000（虚构）</li>
          <li><span>地址</span> 某市高新区示例路 1 号</li>
          <li><span>时间</span> 工作日 9:00–18:00</li>
        </ul>
        <p class="notice">
          站点当前使用 HTTP 明文传输，请勿提交真实个人信息；演示请使用虚构数据。
        </p>
      </section>

      <section class="contact-form-wrap">
        <p v-if="successMessage" class="notice success-notice" role="status">{{ successMessage }}</p>
        <p v-if="submitError" class="notice error-notice" role="alert">{{ submitError }}</p>

        <form class="contact-form" novalidate @submit.prevent="onSubmit">
          <label class="field">
            <span>姓名 <em aria-hidden="true">*</em></span>
            <input v-model.trim="form.name" type="text" maxlength="50" :aria-invalid="Boolean(errors.name)" />
            <small v-if="errors.name" class="field-error">{{ errors.name }}</small>
          </label>

          <label class="field">
            <span>邮箱 <em aria-hidden="true">*</em></span>
            <input v-model.trim="form.email" type="email" maxlength="254" :aria-invalid="Boolean(errors.email)" />
            <small v-if="errors.email" class="field-error">{{ errors.email }}</small>
          </label>

          <label class="field">
            <span>电话（选填）</span>
            <input v-model.trim="form.phone" type="tel" maxlength="32" />
          </label>

          <label class="field">
            <span>需求描述 <em aria-hidden="true">*</em></span>
            <textarea v-model="form.content" rows="6" maxlength="2000" :aria-invalid="Boolean(errors.content)"></textarea>
            <small v-if="errors.content" class="field-error">{{ errors.content }}</small>
          </label>

          <label class="checkbox">
            <input v-model="form.consent" type="checkbox" :aria-invalid="Boolean(errors.consent)" />
            <span>我已阅读并同意<RouterLink class="text-link" to="/privacy">隐私政策</RouterLink>，同意本站按说明处理我提交的信息。</span>
          </label>
          <small v-if="errors.consent" class="field-error">{{ errors.consent }}</small>

          <button type="submit" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '提交中…' : '提交' }}
          </button>
        </form>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { submitContact } from '@/api/public'
import { setPageMeta } from '@/utils/seo'

const form = reactive({ name: '', email: '', phone: '', content: '', consent: false })
const errors = reactive({ name: '', email: '', content: '', consent: '' })
const submitting = ref(false)
const successMessage = ref('')
const submitError = ref('')

function validate(): boolean {
  errors.name = form.name ? '' : '请填写姓名'
  errors.email = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email) ? '' : '请填写有效的邮箱'
  errors.content = form.content.trim().length >= 5 ? '' : '请简单描述你的需求（至少 5 个字）'
  errors.consent = form.consent ? '' : '需勾选同意隐私政策'
  return !errors.name && !errors.email && !errors.content && !errors.consent
}

onMounted(() => {
  setPageMeta({
    title: '联系我们',
    description: '提交需求或咨询：示例智能科技的联系方式与留言表单（演示站点，请勿填写真实个人信息）。',
    canonicalPath: '/contact'
  })
})

async function onSubmit(): Promise<void> {
  successMessage.value = ''
  submitError.value = ''
  if (!validate()) return
  submitting.value = true
  try {
    await submitContact({
      name: form.name,
      email: form.email,
      phone: form.phone || undefined,
      content: form.content,
      consent: form.consent
    })
    successMessage.value = '已收到你的留言，我们会尽快联系。'
    form.name = ''
    form.email = ''
    form.phone = ''
    form.content = ''
    form.consent = false
  } catch (error) {
    submitError.value = error instanceof Error ? error.message : '提交失败，请稍后再试'
  } finally {
    submitting.value = false
  }
}
</script>
