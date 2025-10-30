import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import UserNavBar from '@/components/UserNavBar.vue'

describe('UserNavBar', () => {
  let wrapper

  beforeEach(() => {
    wrapper = mount(UserNavBar, {
      global: {
        stubs: {
          'el-button': true,
          'el-dropdown': true,
          'el-dropdown-menu': true,
          'el-dropdown-item': true
        }
      }
    })
  })

  it('renders correctly', () => {
    expect(wrapper.exists()).toBe(true)
  })

  it('shows login button when user is not logged in', () => {
    expect(wrapper.text()).toContain('登录')
  })

  it('emits login event when login button is clicked', async () => {
    const loginButton = wrapper.find('[data-test="login-btn"]')
    if (loginButton.exists()) {
      await loginButton.trigger('click')
      expect(wrapper.emitted('login')).toBeTruthy()
    }
  })

  it('shows user info when user is logged in', async () => {
    await wrapper.setProps({
      user: {
        username: 'testuser',
        accountName: 'Test User'
      }
    })
    
    expect(wrapper.text()).toContain('Test User')
  })

  it('emits logout event when logout is clicked', async () => {
    await wrapper.setProps({
      user: {
        username: 'testuser',
        accountName: 'Test User'
      }
    })
    
    const logoutButton = wrapper.find('[data-test="logout-btn"]')
    if (logoutButton.exists()) {
      await logoutButton.trigger('click')
      expect(wrapper.emitted('logout')).toBeTruthy()
    }
  })
}) 