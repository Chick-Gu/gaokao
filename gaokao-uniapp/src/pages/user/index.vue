<template>
  <div>
    <div class="head">
      <div style="font-size:42px;margin-bottom:10px">👤</div>
      <h2 style="cursor:pointer" @click="$router.push('/login')">{{ nickname }}</h2>
      <p>位次法智能填报 · 你的志愿助手</p>
    </div>
    <div class="menu">
      <div class="mi" @click="$router.push('/volunteer')"><span class="mic">📝</span><div class="mib"><span class="mit">智能填报</span><span class="mid">基于位次法推荐志愿</span></div><span class="mia">›</span></div>
      <div class="mi" @click="$router.push('/university')"><span class="mic">🏫</span><div class="mib"><span class="mit">院校查询</span><span class="mid">浏览全部高校信息</span></div><span class="mia">›</span></div>
      <div class="mi" @click="$router.push('/major')"><span class="mic">🔬</span><div class="mib"><span class="mit">专业查找</span><span class="mid">按专业搜索学校</span></div><span class="mia">›</span></div>
      <div class="mi" @click="$router.push('/score')"><span class="mic">📊</span><div class="mib"><span class="mit">分数线查询</span><span class="mid">历年录取数据</span></div><span class="mia">›</span></div>
      <div v-if="isAdmin" class="mi" @click="$router.push('/admin')"><span class="mic">🔧</span><div class="mib"><span class="mit">后台管理</span><span class="mid">账户管理系统</span></div><span class="mia">›</span></div>
      <div v-if="loggedIn" class="mi" @click="doLogout"><span class="mic">🚪</span><div class="mib"><span class="mit" style="color:#b84644">退出登录</span><span class="mid">切换到其他账号</span></div><span class="mia">›</span></div>
    </div>
  </div>
</template>

<script setup>
import { ref,onMounted } from 'vue'
import { useRouter } from 'vue-router'
const router=useRouter()
const loggedIn=ref(false),isAdmin=ref(false),nickname=ref('高考考生')
onMounted(()=>{const t=localStorage.getItem('token');loggedIn.value=!!t;isAdmin.value=localStorage.getItem('role')==='admin';nickname.value=localStorage.getItem('nickname')||'高考考生'})
const doLogout=()=>{localStorage.removeItem('token');localStorage.removeItem('role');localStorage.removeItem('nickname');router.push('/')}
</script>

<style scoped>
.head{ background:linear-gradient(135deg,#b84644,#c75b4a,#d4a373); border-radius:14px; padding:32px 20px; text-align:center; color:#fff; margin-bottom:14px }
.head h2{ font-size:18px; font-weight:700; margin-bottom:3px }
.head p{ font-size:12px; opacity:.8 }
.menu{ background:#fff; border-radius:14px; overflow:hidden; box-shadow:0 1px 3px rgba(0,0,0,.04) }
.mi{ display:flex; align-items:center; padding:18px; border-bottom:1px solid #f0e8dd; cursor:pointer }
.mi:last-child{border-bottom:none}
.mic{ font-size:24px; margin-right:14px }
.mib{ flex:1 } .mit{ font-size:14px; font-weight:600; color:#3d2c2c; display:block } .mid{ font-size:11px; color:#a0897c; margin-top:2px }
.mia{ font-size:20px; color:#c4b5a5 }
</style>
