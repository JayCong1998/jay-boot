import type { Router } from 'vue-router'
import { hasStorageSession } from '../stores/auth'

export function setupRouterGuards(router: Router): void {
  router.beforeEach((to) => {
    if (typeof to.meta.title === 'string') {
      document.title = `${to.meta.title} - Jay Boot 管理端`
    } else {
      document.title = 'Jay Boot 管理端'
    }

    const requiresAuth = to.matched.some((record) => Boolean(record.meta.requiresAuth))
    const guestOnly = to.matched.some((record) => Boolean(record.meta.guestOnly))

    const loggedIn = hasStorageSession()

    if (requiresAuth && !loggedIn) {
      return {
        path: '/admin/auth/login',
        query: {
          redirect: to.fullPath,
        },
      }
    }

    if (guestOnly && loggedIn) {
      return typeof to.query.redirect === 'string'
        ? to.query.redirect
        : (to.meta.defaultRedirect ?? '/admin/dashboard')
    }

    return true
  })
}
