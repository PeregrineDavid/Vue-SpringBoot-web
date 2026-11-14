import { expect, test } from '@playwright/test'
import { gotoAdmin, unique } from './helpers'

test.describe('产品 CRUD', () => {
  test('新建 → 编辑 → 删除', async ({ page }) => {
    const name = unique('E2E 产品')
    await gotoAdmin(page, '产品管理')

    await page.getByRole('button', { name: '新建产品' }).click()
    const dialog = page.locator('.el-dialog')
    await dialog.locator('input').first().fill(name)
    await dialog.getByRole('button', { name: '保存' }).click()
    await expect(page.locator('.el-message--success')).toBeVisible()
    await expect(page.locator('.el-table__row', { hasText: name })).toBeVisible()

    // 编辑
    await page.locator('.el-table__row', { hasText: name }).getByRole('button', { name: '编辑' }).click()
    const editDialog = page.locator('.el-dialog')
    await editDialog.locator('input').first().fill(name + ' Pro')
    await editDialog.getByRole('button', { name: '保存' }).click()
    await expect(page.locator('.el-table__row', { hasText: name + ' Pro' })).toBeVisible()

    // 删除（确认弹窗）
    await page.locator('.el-table__row', { hasText: name + ' Pro' }).getByRole('button', { name: '删除' }).click()
    await page.locator('.el-message-box').getByRole('button', { name: '确定' }).click()
    await expect(page.locator('.el-table__row', { hasText: name + ' Pro' })).toHaveCount(0)
  })
})
