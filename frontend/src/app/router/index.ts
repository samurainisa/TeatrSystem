import { createRouter, createWebHistory } from 'vue-router'

import { useAuthStore } from '@/features/auth/model/auth-store'
import AdminUsersPage from '@/pages/admin-users/ui/AdminUsersPage.vue'
import BookingsPage from '@/pages/bookings/ui/BookingsPage.vue'
import ForbiddenPage from '@/pages/forbidden/ui/ForbiddenPage.vue'
import HallsPage from '@/pages/halls/ui/HallsPage.vue'
import LoginPage from '@/pages/login/ui/LoginPage.vue'
import NotFoundPage from '@/pages/not-found/ui/NotFoundPage.vue'
import PlaysPage from '@/pages/plays/ui/PlaysPage.vue'
import ProfilePage from '@/pages/profile/ui/ProfilePage.vue'
import RegisterPage from '@/pages/register/ui/RegisterPage.vue'
import SessionsPage from '@/pages/sessions/ui/SessionsPage.vue'
import StatsPage from '@/pages/stats/ui/StatsPage.vue'
import AppShell from '@/widgets/app-shell/ui/AppShell.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: LoginPage, meta: { public: true } },
    { path: '/register', name: 'register', component: RegisterPage, meta: { public: true } },
    { path: '/forbidden', name: 'forbidden', component: ForbiddenPage, meta: { public: true } },
    {
      path: '/',
      component: AppShell,
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/plays' },
        { path: 'plays', name: 'plays', component: PlaysPage, meta: { requiresAuth: true } },
        { path: 'halls', name: 'halls', component: HallsPage, meta: { requiresAuth: true } },
        { path: 'sessions', name: 'sessions', component: SessionsPage, meta: { requiresAuth: true } },
        { path: 'bookings', name: 'bookings', component: BookingsPage, meta: { requiresAuth: true } },
        { path: 'stats', name: 'stats', component: StatsPage, meta: { requiresAuth: true } },
        { path: 'profile', name: 'profile', component: ProfilePage, meta: { requiresAuth: true } },
        {
          path: 'admin/users',
          name: 'admin-users',
          component: AdminUsersPage,
          meta: { requiresAuth: true, roles: ['admin'] },
        },
      ],
    },
    { path: '/:pathMatch(.*)*', name: 'not-found', component: NotFoundPage, meta: { public: true } },
  ],
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  auth.hydrate()

  const isPublic = Boolean(to.meta.public)
  const requiresAuth = Boolean(to.meta.requiresAuth)

  if (requiresAuth && !auth.isAuthenticated) {
    return { name: 'login', query: { next: to.fullPath } }
  }

  if (isPublic && (to.name === 'login' || to.name === 'register') && auth.isAuthenticated) {
    return { name: 'plays' }
  }

  const roles = to.meta.roles
  if (Array.isArray(roles) && roles.length > 0) {
    if (!auth.isAuthenticated) return { name: 'login' }
    if (!auth.role || !roles.includes(auth.role)) return { name: 'forbidden' }
  }

  return true
})

export default router
