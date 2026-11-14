import { expect, test } from '@playwright/test'
import { gotoAdmin, unique } from './helpers'

test.describe('留言流程', () => {
  test('前台提交 → 后台可见且脱敏 → 标记已处理', async ({ page }) => {
    const who = unique('访客')
    await page.goto('/contact')
    await page.locator('input[type=text]').first().fill(who)
    await page.locator('input[type=email]').fill('visitor@example.com')
    await page.locator('input[type=tel]').fill('13800008888')
    await page.locator('textarea').fill('E2E 自动化提交的留言内容。')
    await page.locator('input[type=checkbox]').check()
    await page.getByRole('button', { name: '提交' }).click()
    await expect(page.locator('.success-notice')).toContainText('已收到你的留言')

    await page.goto('/admin/login')
    await page.locator('input[type=text]').fill(process.env.E2E_ADMIN_USER || 'admin')
    await page.locator('input[type=password]').fill(process.env.E2E_ADMIN_PASSWORD || '')
    await page.locator('button[type=submit]').click()
    await page.getByRole('link', { name: '留言管理' }).click()

    const row = page.locator('.el-table__row', { hasText: who })
    await expect(row).toBeVisible()
    await expect(row).toContainText('138****8888')
    await expect(row).not.toContainText('13800008888')

    await row.getByRole('button', { name: '标记已处理' }).click()
    await expect(page.locator('.el-message--success')).toBeVisible()
    await expect(page.locator('.el-table__row', { hasText: who })).toContainText('已处理')
  })
})