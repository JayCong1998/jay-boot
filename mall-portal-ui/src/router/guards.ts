import type { Router } from 'vue-router'
import { hasToken } from '../stores/tokenStore'

export function setupRouterGuards(router: Router): void {
  router.beforeEach((to) => {
    if (typeof to.meta.title === 'string') {
      document.title = `${to.meta.title} - Mall Portal`
    } else {
      document.title = 'Mall Portal'
    }

    const requiresAuth = to.matched.some((record) => Boolean(record.meta.requiresAuth))
    const guestOnly = to.matched.some((record) => Boolean(record.meta.guestOnly))

    const loggedIn = hasToken()

    if (requiresAuth && !loggedIn) {
      return {
        path: '/user/auth/login',
        query: {
          redirect: to.fullPath,
        },
      }
    }

    if (guestOnly && loggedIn) {
      const redirect = typeof to.query.redirect === 'string'
        ? to.query.redirect
        : (to.meta.defaultRedirect ?? '/user/workspace')
      return redirect
    }

    return true
  })
}
