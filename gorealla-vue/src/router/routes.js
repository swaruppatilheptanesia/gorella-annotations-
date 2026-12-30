/**
 * Vue Router Configuration for Gorealla Application
 *
 * This file defines all routes for the application including:
 * - Authentication routes (login, register, etc.)
 * - Main dashboard
 * - Module-specific routes (Projects, Purchase, Sales, Inventory, Settings)
 */

const routes = [
  // ==========================================
  // Public Routes (No Authentication Required)
  // ==========================================
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('pages/LoginPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/forgot-password',
    name: 'forgot-password',
    component: () => import('pages/ForgotPasswordPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/login-otp',
    name: 'login-otp',
    component: () => import('pages/LoginOTPPage.vue'),
    meta: { requiresAuth: false }
  },

  // ==========================================
  // Main Dashboard (After Login)
  // ==========================================
  {
    path: '/dashboard',
    component: () => import('layouts/MainLayoutOriginal.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'dashboard',
        component: () => import('pages/DashboardPage.vue'),
        meta: { title: 'Dashboard' }
      },
      {
        path: 'media',
        name: '/dashboard/media',
        component: () => import('pages/AllMediaPage.vue'),
        meta: { title: 'media' }
      },
    ]
  },

  // ==========================================
  // Projects Module
  // ==========================================
  {
    path: '/projects',
    component: () => import('layouts/ProjectsLayout.vue'),
    meta: { requiresAuth: true, module: 'projects' },
    children: [
      {
        path: 'dashboard',  // Added dynamic parameter
        name: 'projectsDashboard',
        component: () => import('pages/projects/DashboardPage.vue'),
        meta: { title: 'Projects Dashboard' }
      },
      {
        path: 'nodeChat/:nodeId',  // Added dynamic parameter
        name: 'nodeChat',
        component: () => import('pages/projects/NodeChatPage.vue'),
        meta: { title: 'Node Chat' },
        // props: true  // Enable props from route params
      },
      {
        path: '/projects/dashboard/tree-view',
        name: 'projects-tree-view',
        component: () => import('pages/projects/EnhancedProjectNodeTree.vue'),
        meta: { title: 'Projects Tree View' }
      },
      {
        path: '/projects/dashboard/column-view',
        name: 'projects-column-view',
        component: () => import('pages/projects/EnhancedProjectColumnViewDD.vue'),
        meta: { title: 'Projects Column View' }
      },
      {
        path: 'so-dashboard/:projectId',
        name: 'SODashboard',
        component: () => import('pages/projects/SODashboard.vue'),
        meta: {
          requiresAuth: true,
          title: 'Site Operations Dashboard',
          icon: 'dashboard'
        },
        props: (route) => ({
          projectId: route.params.projectId,
          projectName: route.query.projectName || 'Project Dashboard'
        })
      },
    ]
  },

  // ==========================================
  // Purchase Module
  // ==========================================
  {
    path: '/purchase',
    component: () => import('layouts/PurchaseLayout.vue'),
    meta: { requiresAuth: true, module: 'purchase' },
    children: [
      {
        path: 'dashboard',
        name: 'purchaseDashboard',
        component: () => import('pages/purchase/DashboardPage.vue'),
        meta: { title: 'Purchase Dashboard' }
      },
    ]
  },

  // ==========================================
  // Sales Module
  // ==========================================
  {
    path: '/sales',
    component: () => import('layouts/SalesLayout.vue'),
    meta: { requiresAuth: true, module: 'sales' },
    children: [
      {
        path: 'dashboard',
        name: 'salesDashboard',
        component: () => import('pages/sales/DashboardPage.vue'),
        meta: { title: 'Sales Dashboard' }
      },
    ]
  },

  // ==========================================
  // Liaison Module
  // ==========================================
  {
    path: '/liaison',
    component: () => import('layouts/LiaisonLayout.vue'),
    meta: { requiresAuth: true, module: 'liaison' },
    children: [
      {
        path: 'dashboard',
        name: 'liaisonDashboard',
        component: () => import('pages/liaison/DashboardPage.vue'),
        meta: { title: 'Liaison Dashboard' }
      },
    ]
  },

  // ==========================================
  // Settings Module
  // ==========================================
  {
    path: '/settings',
    component: () => import('layouts/SettingsLayout.vue'),
    meta: { requiresAuth: true, module: 'settings' },
    children: [
      {
        path: 'dashboard',
        name: 'settingsDashboard',
        component: () => import('pages/settings/DashboardPage.vue'),
        meta: { title: 'Settings Dashboard' }
      }
    ]
  },

  // ==========================================
  // Finance Module (Additional Module)
  // ==========================================
  {
    path: '/finance',
    component: () => import('layouts/FinanceLayout.vue'),
    meta: { requiresAuth: true, module: 'finance' },
    children: [
      {
        path: 'dashboard',
        name: 'financeDashboard',
        component: () => import('pages/finance/DashboardPage.vue'),
        meta: { title: 'Finance Dashboard' }
      }
    ]
  },

  // ==========================================
  // Marketing Module (Additional Module)
  // ==========================================
  {
    path: '/legal',
    component: () => import('src/layouts/LegalLayout.vue'),
    meta: { requiresAuth: true, module: 'legal' },
    children: [
      {
        path: 'dashboard',
        name: 'legalDashboard',
        component: () => import('pages/legal/DashboardPage.vue'),
        meta: { title: 'Legal Dashboard' }
      }
    ]
  },

  // ==========================================
  // HR Module (Additional Module)
  // ==========================================
  {
    path: '/hr',
    component: () => import('layouts/HRLayout.vue'),
    meta: { requiresAuth: true, module: 'hr' },
    children: [
      {
        path: 'dashboard',
        name: 'hrDashboard',
        component: () => import('pages/hr/DashboardPage.vue'),
        meta: { title: 'HR Dashboard' }
      }
    ]
  },

  // ==========================================
  // Reports Module (Additional Module)
  // ==========================================
  {
    path: '/reports',
    component: () => import('layouts/ReportsLayout.vue'),
    meta: { requiresAuth: true, module: 'reports' },
    children: [
      {
        path: 'dashboard',
        name: 'reportsDashboard',
        component: () => import('pages/reports/DashboardPage.vue'),
        meta: { title: 'Reports Dashboard' }
      }
    ]
  },

  // ==========================================
  // User Profile & Account
  // ==========================================
  /* {
    path: '/profile',
    name: 'profile',
    component: () => import('pages/ProfilePage.vue'),
    meta: { requiresAuth: true, title: 'My Profile' }
  },
  {
    path: '/account/settings',
    name: 'accountSettings',
    component: () => import('pages/AccountSettingsPage.vue'),
    meta: { requiresAuth: true, title: 'Account Settings' }
  },

  // ==========================================
  // Notifications
  // ==========================================
  {
    path: '/notifications',
    name: 'notifications',
    component: () => import('pages/NotificationsPage.vue'),
    meta: { requiresAuth: true, title: 'Notifications' }
  }, */

  // ==========================================
  // Error Pages
  // ==========================================
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('pages/error/Error403Page.vue'),
    meta: { title: 'Access Denied' }
  },
  {
    path: '/404',
    name: 'notFound',
    component: () => import('pages/error/Error404Page.vue'),
    meta: { title: 'Page Not Found' }
  },

  // Always leave this as last one, catch all 404
  {
    path: '/:catchAll(.*)*',
    component: () => import('pages/error/Error404Page.vue')
  }
]

export default routes
