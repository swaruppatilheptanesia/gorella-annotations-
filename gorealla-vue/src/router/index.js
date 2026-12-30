/**
 * Vue Router Index Configuration
 * Location: src/router/index.js
 *
 * This file sets up the Vue Router instance with:
 * - Route configuration
 * - Navigation guards for authentication
 * - Page title management
 * - Permission checks
 */

import { route } from 'quasar/wrappers'
import { createRouter, createMemoryHistory, createWebHistory, createWebHashHistory } from 'vue-router'
import routes from './routes.js'
import { useAuthStore } from 'stores/auth'

export default route(function (/* { store, ssrContext } */) {
  const createHistory = process.env.SERVER
    ? createMemoryHistory
    : (process.env.VUE_ROUTER_MODE === 'history' ? createWebHistory : createWebHashHistory)

  const Router = createRouter({
    scrollBehavior: () => ({ left: 0, top: 0 }),
    routes,

    // Leave this as is and make changes in quasar.conf.js instead!
    // quasar.conf.js -> build -> vueRouterMode
    // quasar.conf.js -> build -> publicPath
    history: createHistory(process.env.VUE_ROUTER_BASE)
  })

  // ==========================================
  // Navigation Guards
  // ==========================================

  /**
   * Global Before Each Guard
   * Handles authentication and authorization
   */
  Router.beforeEach(async (to, from, next) => {
    const authStore = useAuthStore()

    // Set page title
    const defaultTitle = 'Gorealla Developer'
    document.title = to.meta.title ? `${to.meta.title} - ${defaultTitle}` : defaultTitle

    // Check if route requires authentication
    const requiresAuth = to.matched.some(record => record.meta.requiresAuth)

    if (requiresAuth) {
      // Check if user is authenticated
      if (!authStore.isAuthenticated) {
        // Redirect to login page with return URL
        console.log('User not authenticated, redirecting to login')
        return next({
          name: 'login',
          query: { redirect: to.fullPath }
        })
      }

      // Check if user has required permissions for the route
      if (to.meta.permission) {
        const hasPermission = authStore.hasPermission(to.meta.permission)

        if (!hasPermission) {
          console.warn(`User does not have permission: ${to.meta.permission}`)
          return next({ name: 'forbidden' })
        }
      }

      // Check if user has access to the module
      if (to.meta.module) {
        const hasModuleAccess = authStore.hasModuleAccess(to.meta.module)

        if (!hasModuleAccess) {
          console.warn(`User does not have access to module: ${to.meta.module}`)
          return next({ name: 'forbidden' })
        }
      }

      // User is authenticated and authorized, proceed
      next()
    } else {
      // Route does not require authentication

      // If user is already logged in and trying to access login page
      if (to.name === 'login' && authStore.isAuthenticated) {
        // Redirect to dashboard
        return next({ name: 'dashboard' })
      }

      // Proceed to route
      next()
    }
  })

  /**
   * Global After Each Guard
   * Can be used for analytics, logging, etc.
   */
  Router.afterEach((to, from) => {
    // Log navigation for debugging
    if (process.env.DEV) {
      console.log(`Navigated from ${from.path} to ${to.path}`)
    }

    // You can add analytics tracking here
    // Example: trackPageView(to.path, to.meta.title)
  })

  /**
   * Global Error Handler
   */
  Router.onError((error) => {
    console.error('Router error:', error)

    // You can add error reporting service here
    // Example: Sentry.captureException(error)
  })

  return Router
})
