import { test, expect } from '@playwright/test'

test.describe('Login Page', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/login')
  })

  test('should display login form', async ({ page }) => {
    // 检查登录表单元素
    await expect(page.locator('input[type="text"]')).toBeVisible()
    await expect(page.locator('input[type="password"]')).toBeVisible()
    await expect(page.locator('button[type="submit"]')).toBeVisible()
  })

  test('should show validation errors for empty fields', async ({ page }) => {
    // 直接点击登录按钮，不填写任何信息
    await page.click('button[type="submit"]')
    
    // 检查是否显示验证错误信息
    await expect(page.locator('.el-form-item__error')).toBeVisible()
  })

  test('should show error for invalid credentials', async ({ page }) => {
    // 填写错误的登录信息
    await page.fill('input[type="text"]', 'invaliduser')
    await page.fill('input[type="password"]', 'wrongpassword')
    await page.click('button[type="submit"]')
    
    // 等待错误消息显示
    await page.waitForSelector('.el-message--error', { timeout: 5000 })
    
    // 检查错误消息
    const errorMessage = page.locator('.el-message--error')
    await expect(errorMessage).toBeVisible()
  })

  test('should navigate to register page', async ({ page }) => {
    // 点击注册链接
    await page.click('text=注册')
    
    // 验证跳转到注册页面
    await expect(page).toHaveURL(/.*register/)
  })

  test('should remember login state', async ({ page }) => {
    // 填写正确的登录信息（需要先在数据库中创建测试用户）
    await page.fill('input[type="text"]', 'testuser')
    await page.fill('input[type="password"]', 'password123')
    
    // 勾选记住我选项
    await page.check('input[type="checkbox"]')
    
    await page.click('button[type="submit"]')
    
    // 验证登录成功后的跳转
    await expect(page).toHaveURL(/.*home/)
  })
}) 
 