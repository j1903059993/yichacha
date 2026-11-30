import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/LoginView.vue')
    },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { role: 'PLATFORM_ADMIN' },
      children: [
        { path: '', redirect: '/admin/dashboard' },
        {
          path: 'dashboard',
          name: 'AdminDashboard',
          component: () => import('@/views/admin/DashboardView.vue')
        },
        {
          path: 'merchants',
          name: 'AdminMerchants',
          component: () => import('@/views/admin/MerchantsView.vue')
        }
      ]
    },
    {
      path: '/merchant',
      component: () => import('@/layouts/MerchantLayout.vue'),
      meta: { role: 'MERCHANT' },
      children: [
        { path: '', redirect: '/merchant/garments' },
        {
          path: 'garments',
          name: 'MerchantGarments',
          component: () => import('@/views/merchant/GarmentsView.vue')
        },
        {
          path: 'categories',
          name: 'MerchantCategories',
          component: () => import('@/views/merchant/CategoriesView.vue')
        },
        {
          path: 'quotes',
          name: 'MerchantQuotes',
          component: () => import('@/views/merchant/QuotesView.vue')
        },
        {
          path: 'staff',
          name: 'MerchantStaff',
          component: () => import('@/views/merchant/StaffView.vue')
        },
        {
          path: 'profile',
          name: 'MerchantProfile',
          component: () => import('@/views/merchant/ProfileView.vue')
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/login'
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.path === '/login') {
    if (auth.isLoggedIn) {
      return auth.isPlatformAdmin ? '/admin/dashboard' : '/merchant/garments'
    }
    return true
  }

  if (!auth.isLoggedIn) {
    return '/login'
  }

  if (to.meta.role === 'PLATFORM_ADMIN' && !auth.isPlatformAdmin) {
    return '/merchant/garments'
  }
  if (to.meta.role === 'MERCHANT' && auth.isPlatformAdmin) {
    return '/admin/dashboard'
  }
  return true
})

export default router
