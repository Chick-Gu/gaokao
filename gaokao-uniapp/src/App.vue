<template>
  <div id="app-root">
    <header class="nav-bar" v-if="!isSpecial">
      <button class="nav-back" v-if="showBack" @click="$router.back()">‹</button>
      <span v-else class="nav-back ghost"></span>
      <span class="nav-title" @click="$router.push('/')">🎓 志愿助手</span>
      <button class="nav-user" @click="goUser">{{ loggedIn ? '👤' : '登录' }}</button>
    </header>
    <main :class="['main-content', { full: isSpecial }]">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in"><component :is="Component" /></transition>
      </router-view>
    </main>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const loggedIn = ref(!!localStorage.getItem('token'))
const showBack = computed(() => { const p = router.currentRoute.value.path; return p !== '/' && p !== '/login' && p !== '/admin' })
const isSpecial = computed(() => { const p = router.currentRoute.value.path; return p === '/login' || p === '/admin' })
const goUser = () => router.push(loggedIn.value ? '/user' : '/login')
router.afterEach(() => { loggedIn.value = !!localStorage.getItem('token') })
</script>

<style>
*,::before,::after{ margin:0; padding:0; box-sizing:border-box }
body{ background:#f5f0eb; font-family:-apple-system,BlinkMacSystemFont,'Segoe UI','PingFang SC','Microsoft YaHei',sans-serif; font-size:14px; color:#3d2c2c; -webkit-font-smoothing:antialiased }
#app-root{ min-height:100vh }
.nav-bar{ background:#fff; color:#3d2c2c; padding:12px 16px; display:flex; align-items:center; position:sticky; top:0; z-index:100; border-bottom:1px solid #e8ddd0 }
.nav-back,.nav-user{ background:none; border:none; font-size:16px; cursor:pointer; border-radius:8px; width:38px; height:34px; display:flex; align-items:center; justify-content:center; color:#8b6f5a }
.nav-back:hover,.nav-user:hover{ background:#f0e8dd }
.nav-back.ghost{ opacity:0; pointer-events:none }
.nav-title{ flex:1; text-align:center; font-size:16px; font-weight:600; cursor:pointer; color:#3d2c2c }
.main-content{ max-width:520px; margin:0 auto; padding:14px; padding-bottom:100px }
.main-content.full{ max-width:100%; padding:0 0 0 0 }
button{ cursor:pointer; border:none; font-family:inherit }
input,select{ font-family:inherit; outline:none }
.fade-enter-active,.fade-leave-active{ transition:opacity .15s ease }
.fade-enter-from,.fade-leave-to{ opacity:0 }
</style>
