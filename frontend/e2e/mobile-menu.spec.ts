import { expect, test } from '@playwright/test'

test.use({ viewport: { width: 375, height: 780 } })

test.describe('移动端', () => {
  test('汉堡菜单可展开并导航', async ({ page }) => {
    await page.goto('/')
    const toggle = page.getByRole('button', { name: '展开导航菜单' })
    await expect(toggle).toBeVisible()
    await toggle.click()

    const nav = page.locator('#site-nav')
    await expect(nav).toHaveClass(/open/)
    await nav.getByRole('link', { name: '新闻中心' }).click()
    await expect(page).toHaveURL(/\/news$/)
    await expect(page.getByRole('heading', { level: 1, name: '新闻中心' })).toBeVisible()
  })
})
