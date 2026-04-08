import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'home',
    component: () => import('@/views/home/HomeIndex.vue')
  }
]

const router = createRouter({
  // 使用 hash 路由，避免静态托管额外配置 history 回退规则
  history: createWebHashHistory(),
  routes,
})

export default router;
