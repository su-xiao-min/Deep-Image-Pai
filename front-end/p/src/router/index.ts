// src/router/index.ts
// 路由配置

import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/list'
    },
    {
      path: '/upload',
      name: 'Upload',
      component: () => import('@/views/Upload.vue')
    },
    {
      path: '/list',
      name: 'ImageList',
      component: () => import('@/views/Home.vue')
    },
    {
      path: '/image/:id',
      name: 'ImageDetail',
      component: () => import('@/views/ImageDetail.vue')
    },
    {
      path: '/search',
      name: 'Search',
      component: () => import('@/views/Search.vue')
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      redirect: '/list'
    }
  ]
})

export default router
