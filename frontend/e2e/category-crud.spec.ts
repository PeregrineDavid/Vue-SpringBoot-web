import { expect, test } from '@playwright/test'
import { gotoAdmin, unique } from './helpers'

test.describe('分类 CRUD', () => {
  test('新建 → 编辑 → 删除（空分类可删）', async ({ page }) => {
    const name = unique('E2E 分类')
    await gotoAdmin(page, '分类管理')

    await page.getByRole('button', { name: '新建分类' }).click()
    const dialog = page.locator('.el-dialog')
    await dialog.locator('input').first().fill(name)
    await dialog.getByRole('button', { name: '保存' }).click()
    await expect(page.locator('.el-message--success')).toBeVisible()
    await expect(page.locator('.el-table__row', { hasText: name })).toBeVisible()

    await page.locator('.el-table__row', { hasText: name }).getByRole('button', { name: '编辑' }).click()
    const editDialog = page.locator('.el-dialog')
    await editDialog.locator('input').first().fill(name + ' V2')
    await editDialog.getByRole('button', { name: '保存' }).click()
    await expect(page.locator('.el-table__row', { hasText: name + ' V2' })).toBeVisible()

    await page.locator('.el-table__row', { hasText: name + ' V2' }).getByRole('button', { name: '删除' }).click()
    await page.locator('.el-message-box').getByRole('button', { name: '确定' }).click()
    await expect(page.locator('.el-table__row', { hasText: name + ' V2' })).toHaveCount(0)
  })
})
