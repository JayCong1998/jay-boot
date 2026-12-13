import { createRouter, createWebHistory } from 'vue-router'
import { setupRouterGuards } from './guards'
import { rootRoute, notFoundRoute } from './routes/common'
import { userRoutes } from './routes'

const router = createRouter({
  history: createWebHistory(),
  routes: [rootRoute, ...userRoutes, notFoundRoute],
})

setupRouterGuards(router)

export default router
