import { useTokenStore } from '@/stores/token.js'
import { useUserStore } from '@/stores/user.js'

// 需要登录才能访问的路由
const protectedRoutes = [
  '/china',
  '/trend',
  '/trend2',
  '/match',
  '/education',
  '/profile',
  '/skill',
  '/ability',
  '/company',
  '/salary/qualification',
  '/salary/experience',
  '/profession',
  '/resume'
]

// 不需要登录的路由
const publicRoutes = [
  '/',
  '/login'
]

export function setupRouterGuard(router) {
  router.beforeEach(async (to, from, next) => {
    const tokenStore = useTokenStore()
    const userStore = useUserStore()
    
    // 检查是否是受保护的路由
    const isProtectedRoute = protectedRoutes.some(route => to.path.startsWith(route))
    const isPublicRoute = publicRoutes.some(route => to.path === route)
    
    // 如果有token
    if (tokenStore.token) {
      // 如果用户信息不存在，尝试获取
      if (!userStore.isLoggedIn) {
        try {
          await userStore.fetchUserInfo()
        } catch (error) {
          // 获取用户信息失败，清除token并跳转到登录页
          tokenStore.removeToken()
          userStore.clearUserInfo()
          next('/')
          return
        }
      }
      
      // 已登录用户访问登录页，重定向到首页
      if (to.path === '/login') {
        next('/')
        return
      }
      
      next()
    } else {
      // 没有token
      if (isProtectedRoute) {
        // 访问受保护的路由，跳转到登录页
        next('/')
        return
      }
      
      next()
    }
  })
} 