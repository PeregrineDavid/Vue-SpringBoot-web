import { expect, type Page } from '@playwright/test'

export const ADMIN_USER = process.env.E2E_ADMIN_USER || 'admin'

export function adminPassword(): string {
  const password = process.env.E2E_ADMIN_PASSWORD
  if (!password) throw new Error('缺少 E2E_ADMIN_PASSWORD 环境变量')
  return password
}

/** 登录后台；令牌只存在内存，所以每个用例都要重新登录一次。 */
export async function login(page: Page): Promise<void> {
  await page.goto('/admin/login')
  await page.locator('input[type=text]').fill(ADMIN_USER)
  await page.locator('input[type=password]').fill(adminPassword())
  await page.locator('button[type=submit]').click()
  await expect(page).toHaveURL(/\/admin$/)
}

export async function gotoAdmin(page: Page, navText: string): Promise<void> {
  await login(page)
  await page.getByRole('link', { name: navText }).click()
}

/** 生成唯一后缀，避免多次运行互相干扰。 */
export function unique(prefix: string): string {
  return prefix + '-' + Date.now().toString(36)
}
