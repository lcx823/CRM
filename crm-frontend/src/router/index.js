import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '工作台', perm: 'report:view' }
      },
      {
        path: 'customers',
        name: 'customers',
        component: () => import('@/views/customers/CustomerListView.vue'),
        meta: { title: '客户管理', perm: 'customer:view' }
      },
      {
        path: 'marketing/opportunities',
        name: 'opportunities',
        component: () => import('@/views/marketing/OpportunityView.vue'),
        meta: { title: '营销机会', perm: 'marketing:view' }
      },
      {
        path: 'marketing/clues',
        name: 'clues',
        component: () => import('@/views/marketing/ClueView.vue'),
        meta: { title: '销售线索', perm: 'marketing:view' }
      },
      {
        path: 'services',
        name: 'services',
        component: () => import('@/views/services/ServiceView.vue'),
        meta: { title: '服务工单', perm: 'service:view' }
      },
      {
        path: 'reports',
        name: 'reports',
        component: () => import('@/views/reports/ReportView.vue'),
        meta: { title: '统计报表', perm: 'report:view' }
      },
      {
        path: 'system/users',
        name: 'users',
        component: () => import('@/views/system/UserView.vue'),
        meta: { title: '用户管理', perm: 'system:user' }
      },
      {
        path: 'system/roles',
        name: 'roles',
        component: () => import('@/views/system/RoleView.vue'),
        meta: { title: '角色权限', perm: 'system:role' }
      },
      {
        path: 'system/dicts',
        name: 'dicts',
        component: () => import('@/views/system/DictView.vue'),
        meta: { title: '数据字典', perm: 'system:dict' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/NotFoundView.vue'),
    meta: { public: true, title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 客户管理中枢` : '客户管理中枢'
  const auth = useAuthStore()
  if (to.meta.public) {
    if (to.path === '/login' && auth.isLoggedIn) return '/dashboard'
    return true
  }
  if (!auth.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.perm && !auth.hasPerm(to.meta.perm)) {
    return '/dashboard'
  }
  return true
})

export default router
