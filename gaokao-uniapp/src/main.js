import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'

const routes = [
  { path: '/', component: () => import('./pages/index/index.vue') },
  { path: '/university', component: () => import('./pages/university/list.vue') },
  { path: '/university/detail', component: () => import('./pages/university/detail.vue') },
  { path: '/score', component: () => import('./pages/score/query.vue') },
  { path: '/volunteer', component: () => import('./pages/volunteer/input.vue') },
  { path: '/volunteer/result', component: () => import('./pages/volunteer/result.vue') },
  { path: '/user', component: () => import('./pages/user/index.vue') },
  { path: '/login', component: () => import('./pages/login/index.vue') },
  { path: '/admin', component: () => import('./pages/admin/index.vue') },
  { path: '/major', component: () => import('./pages/major/index.vue') },
]

const router = createRouter({ history: createWebHistory(), routes })
const app = createApp(App)
app.use(createPinia())
app.use(router)
app.config.globalProperties.$nav = (path) => router.push(path)
app.config.globalProperties.$toast = (msg) => alert(msg)
app.mount('#app')
