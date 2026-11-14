import { expect, test } from '@playwright/test'

test.describe('未登录访问后台', () => {
  test('访问 /admin 会被重定向到登录页', async ({ page }) => {
    await page.goto('/admin')
    await expect(page).toHaveURL(/\/admin\/login/)
    await expect(page.getByRole('heading', { name: '管理员登录' })).toBeVisible()
  })

  test('未带令牌调用管理接口返回 401', async ({ request }) => {
    const response = await request.get('http://127.0.0.1:8080/api/v1/admin/articles')
    expect(response.status()).toBe(401)
    const body = await response.json()
    expect(body.code).toBe(401)
  })

  test('未知路径返回真 404', async ({ request }) => {
    const notFound = await request.get('/no-such-page', { headers: { Accept: 'text/html' } })
    expect(notFound.status()).toBe(404)

    const valid = await request.get('/news', { headers: { Accept: 'text/html' } })
    expect(valid.status()).toBe(200)
  })
})