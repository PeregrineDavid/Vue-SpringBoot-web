import { defineConfig, devices } from '@playwright/test'

/**
 * E2E 前置：后端 :8080 与前端 :5173 已启动，且设置了 E2E_ADMIN_PASSWORD。
 * 浏览器：PLAYWRIGHT_BROWSERS_PATH 指向 tool/playwright/browsers。
 */
export default defineConfig({
  testDir: './e2e',
  timeout: 45_000,
  expect: { timeout: 10_000 },
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [['list']],
  use: {
    baseURL: process.env.E2E_BASE_URL || 'http://127.0.0.1:5173',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    ...devices['Desktop Chrome'],
    viewport: { width: 1280, height: 900 }
  }
})
