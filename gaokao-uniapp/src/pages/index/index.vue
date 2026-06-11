<template>
  <div>
    <div class="hero">
      <h1>高考志愿助手</h1>
      <p>位次法智能推荐 · 冲稳保精准匹配</p>
      <div class="hero-row">
        <div class="hs"><span class="hs-num">2,967</span><span>院校</span></div>
        <div class="hs"><span class="hs-num">186万</span><span>专业数据</span></div>
        <div class="hs"><span class="hs-num">31省</span><span>全覆盖</span></div>
      </div>
    </div>

    <div class="section-label">快速入口</div>
    <div class="grid">
      <div class="card" @click="$router.push('/volunteer')">
        <div class="cd-left"><span class="cd-icon">✨</span></div>
        <div class="cd-mid"><span class="cd-title">智能填报</span><span class="cd-desc">输入位次，一键推荐</span></div>
        <span class="cd-arr">›</span>
      </div>
      <div class="card" @click="$router.push('/major')">
        <div class="cd-left"><span class="cd-icon">🔬</span></div>
        <div class="cd-mid"><span class="cd-title">专业查找</span><span class="cd-desc">按专业搜索学校</span></div>
        <span class="cd-arr">›</span>
      </div>
      <div class="card" @click="$router.push('/university')">
        <div class="cd-left"><span class="cd-icon">🏫</span></div>
        <div class="cd-mid"><span class="cd-title">院校浏览</span><span class="cd-desc">985 / 211 全收录</span></div>
        <span class="cd-arr">›</span>
      </div>
      <div class="card" @click="$router.push('/score')">
        <div class="cd-left"><span class="cd-icon">📊</span></div>
        <div class="cd-mid"><span class="cd-title">分数线</span><span class="cd-desc">历年录取数据查询</span></div>
        <span class="cd-arr">›</span>
      </div>
    </div>

    <div class="section-label">热门院校</div>
    <SchoolCard v-for="s in hot" :key="s.schoolId" :school="s" @click="goDet(s)" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { list } from '@/api/university.js'
import SchoolCard from '@/components/SchoolCard.vue'

const router = useRouter(); const hot = ref([])
onMounted(async () => { try { const r = await list({page:1,size:6,level:'本科'}); if (r.code===200) hot.value=r.data.records } catch(e) {} })
const goDet = (s) => router.push('/university/detail?schoolId='+s.schoolId)
</script>

<style scoped>
.hero{ background:linear-gradient(135deg,#b84644,#c75b4a,#d4a373); border-radius:16px; padding:32px 24px; margin-bottom:20px; text-align:center; color:#fff }
.hero h1{ font-size:26px; font-weight:700; margin-bottom:6px; letter-spacing:1px }
.hero p{ font-size:14px; opacity:.85; margin-bottom:20px }
.hero-row{ display:flex; justify-content:center; gap:28px }
.hs{ display:flex; flex-direction:column; font-size:13px; opacity:.8 }
.hs-num{ font-size:20px; font-weight:700; opacity:1 }
.section-label{ font-size:14px; font-weight:600; color:#6b4c3b; margin-bottom:10px }
.grid{ display:flex; flex-direction:column; gap:8px; margin-bottom:20px }
.card{ background:#fff; border-radius:12px; padding:16px 18px; display:flex; align-items:center; gap:14px; cursor:pointer; box-shadow:0 1px 3px rgba(0,0,0,.04); transition:all .15s }
.card:hover{ box-shadow:0 2px 12px rgba(0,0,0,.06) }
.card:active{ background:#faf7f3 }
.cd-left{ width:42px; height:42px; border-radius:10px; background:#f5f0eb; display:flex; align-items:center; justify-content:center; flex-shrink:0 }
.cd-icon{ font-size:20px }
.cd-mid{ flex:1 }
.cd-title{ font-size:15px; font-weight:600; color:#3d2c2c; display:block }
.cd-desc{ font-size:12px; color:#a0897c; margin-top:2px; display:block }
.cd-arr{ font-size:20px; color:#c4b5a5 }
</style>
