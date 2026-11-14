import { expect, test } from '@playwright/test'
import { gotoAdmin, unique } from './helpers'

test.describe('文章全流程', () => {
  test('新建 → 发布 → 前台可见 → 编辑 → 下线', async ({ page, request }) => {
    const title = unique('E2E 文章')
    await gotoAdmin(page, '文章管理')

    await page.getByRole('button', { name: '新建文章' }).click()
    const dialog = page.locator('.el-dialog')
    await dialog.locator('input').first().fill(title)
    await dialog.getByRole('button', { name: '保存' }).click()
    await expect(page.locator('.el-message--success')).toBeVisible()

    const row = page.locator('.el-table__row', { hasText: title })
    await expect(row).toBeVisible()

    // 发布：等状态标签真的变了再查公开接口，避免只等到上一条 toast
    await row.getByRole('button', { name: '发布' }).click()
    await expect(page.locator('.el-table__row', { hasText: title })).toContainText('已发布')

    // 公开接口可见
    const list = await request.get('http://127.0.0.1:8080/api/v1/public/articles?size=50&keyword=' +
      encodeURIComponent(title))
    expect(list.status()).toBe(200)
    const body = await list.json()
    expect(body.data.total).toBeGreaterThan(0)
    const slug = body.data.records[0].slug

    // 编辑
    await page.locator('.el-table__row', { hasText: title }).getByRole('button', { name: '编辑' }).click()
    const editDialog = page.locator('.el-dialog')
    await editDialog.locator('input').first().fill(title + ' 改')
    await editDialog.getByRole('button', { name: '保存' }).click()
    await expect(page.locator('.el-table__row', { hasText: title + ' 改' })).toBeVisible()

    // 下线后公开接口 404
    await page.locator('.el-table__row', { hasText: title + ' 改' }).getByRole('button', { name: '下线' }).click()
    await expect(page.locator('.el-table__row', { hasText: title + ' 改' })).toContainText('已下线')
    const detail = await request.get('http://127.0.0.1:8080/api/v1/public/articles/' + slug)
    expect(detail.status()).toBe(404)
  })
})