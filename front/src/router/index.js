import { createRouter, createWebHashHistory } from 'vue-router'
import { isLoggedIn } from '@/utils/auth'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'home',
    component: () => import('@/views/home/HomeIndex.vue')
  },
  {
    path: '/problems',
    name: 'ProblemList',
    component: () => import('@/views/problem/ProblemList.vue')
  },
  {
    path: '/practice/:id',
    name: 'ProblemPractice',
    component: () => import('@/views/practice/ProblemPractice.vue')
  },
  {
    path: '/contests',
    name: 'ContestList',
    component: () => import('@/views/contest/ContestList.vue')
  },
  {
    path: '/ranking',
    name: 'RankingPage',
    component: () => import('@/views/ranking/RankingPage.vue')
  },
  {
    path: '/contests/:id/ranking',
    name: 'ContestPublicRanking',
    component: () => import('@/views/contest/ContestPublicRanking.vue')
  },
  {
    path: '/contests/:id',
    name: 'ContestDetail',
    component: () => import('@/views/contest/ContestDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/contests/:contestId/practice/:problemId',
    name: 'ContestPractice',
    component: () => import('@/views/contest/ContestPractice.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/auth/LoginPage.vue')
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/auth/RegisterPage.vue')
  },
  {
    path: '/profile/info',
    name: 'ProfileInfo',
    component: () => import('@/views/profile/ProfileSettings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile/account',
    name: 'ProfileAccount',
    component: () => import('@/views/profile/ProfileSettings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('@/views/error/ForbiddenPage.vue')
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/AdminDashboard.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/AdminUsers.vue')
      },
      {
        path: 'roles',
        name: 'AdminRoles',
        component: () => import('@/views/admin/AdminRoles.vue')
      },
      {
        path: 'routes',
        name: 'AdminRoutes',
        component: () => import('@/views/admin/AdminRoutes.vue')
      },
      {
        path: 'config',
        name: 'AdminConfig',
        component: () => import('@/views/admin/AdminConfig.vue')
      },
      {
        path: 'audit-logs',
        name: 'AdminAuditLogs',
        component: () => import('@/views/admin/AdminAuditLogs.vue')
      },
      {
        path: 'contests',
        name: 'AdminContests',
        component: () => import('@/views/admin/AdminContests.vue')
      }
    ]
  }
]

const router = createRouter({
  // 使用 hash 路由，避免静态托管额外配置 history 回退规则
  history: createWebHashHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !isLoggedIn.value) {
    return {
      name: 'login',
      query: { redirect: to.fullPath }
    }
  }
})

export default router;
