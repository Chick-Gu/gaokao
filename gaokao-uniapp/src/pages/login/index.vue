<template>
  <div class="wrap">
    <div class="card">
      <div class="icon">🎓</div>
      <h2>欢迎回来</h2>
      <p>高考志愿助手</p>
      <div class="f"><label>手机号</label><input v-model="phone" placeholder="请输入手机号" /></div>
      <div class="f"><label>昵称 <span class="opt">选填</span></label><input v-model="nickname" placeholder="给自己起个名字" /></div>
      <button class="btn" @click="doLogin">登录 / 注册</button>
      <p class="tip">首次登录自动注册账号</p>
      <p class="back" @click="$router.push('/')">← 先看看，暂不登录</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const phone=ref(''),nickname=ref('')
const doLogin=async()=>{
  if(!phone.value)return alert('请输入手机号')
  const r=await fetch('/api/user/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({phone:phone.value,nickname:nickname.value||'考生'})})
  const d=await r.json()
  if(d.code===200){localStorage.setItem('token',d.data.token);localStorage.setItem('role',d.data.role);localStorage.setItem('nickname',d.data.nickname||'');router.push(d.data.role==='admin'?'/admin':'/')}
  else alert('登录失败')
}
</script>

<style scoped>
.wrap{ min-height:100vh; display:flex; align-items:center; justify-content:center; background:linear-gradient(135deg,#b84644,#c75b4a,#8b5a3c); padding:20px }
.card{ background:#fff; border-radius:18px; padding:32px 26px; width:100%; max-width:370px; box-shadow:0 16px 48px rgba(0,0,0,.12) }
.icon{ font-size:40px; text-align:center; margin-bottom:6px }
.card h2{ font-size:20px; font-weight:700; text-align:center; color:#3d2c2c; margin-bottom:2px }
.card > p{ text-align:center; color:#a0897c; font-size:13px; margin-bottom:24px }
.f{ margin-bottom:14px }
.f label{ display:block; font-size:13px; font-weight:600; color:#4a3a2e; margin-bottom:4px }
.opt{ font-size:10px; background:#f5f0eb; color:#a0897c; padding:1px 5px; border-radius:3px; font-weight:400 }
.f input{ width:100%; padding:11px 14px; border:1.5px solid #e0d5c5; border-radius:10px; font-size:14px; background:#fdfaf6; color:#3d2c2c }
.f input:focus{ border-color:#b84644; background:#fff }
.btn{ width:100%; padding:13px; background:#b84644; color:#fff; border:none; border-radius:10px; font-size:15px; font-weight:600; cursor:pointer; margin-top:8px }
.btn:hover{ background:#a33d3b }
.tip{ text-align:center; color:#a0897c; font-size:11px; margin-top:12px }
.back{ text-align:center; color:#b84644; font-size:13px; margin-top:10px; cursor:pointer; font-weight:500 }
</style>
