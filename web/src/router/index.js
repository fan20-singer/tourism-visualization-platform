import { createRouter, createWebHistory } from 'vue-router'
import { verifyToken } from '../api/auth'

const routes = [
  { path: '/', redirect: '/overview' },
  {
    path: '/overview',
    name: 'Overview',
    component: () => import('../views/OverviewPage.vue'),
    meta: { title: '全国旅游景点概览' }
  },
  {
    path: '/analysis',
    name: 'Analysis',
    component: () => import('../views/AnalysisPage.vue'),
    meta: { title: '景点数据分析' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginPage.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/RegisterPage.vue'),
    meta: { title: '管理员注册' }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/AdminPage.vue'),
    meta: { title: '数据管理', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：访问管理页需验证登录
router.beforeEach(async (to, from, next) => {
  if (to.meta && to.meta.requiresAuth) {
    try {
      const res = await verifyToken()
      if (res.data.valid) {
        next()
      } else {
        next('/login')
      }
    } catch (e) {
      next('/login')
    }
  } else {
    next()
  }
})

export default router
