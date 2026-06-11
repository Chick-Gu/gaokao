<template>
  <div v-if="uni">
    <!-- 头部卡片 -->
    <div class="top-card">
      <div class="logo"><span class="logo-char">{{ (uni.name||'?')[0] }}</span></div>
      <div class="info">
        <h2>{{ uni.name }}</h2>
        <div class="tags">
          <span v-if="uni.f985==1" class="t t985">985</span>
          <span v-if="uni.f211==1" class="t t211">211</span>
          <span v-if="uni.dualClassName" class="t tdual">{{ uni.dualClassName }}</span>
          <span v-if="uni.levelName" class="t tl">{{ uni.levelName }}</span>
          <span v-if="uni.natureName" class="t tn">{{ uni.natureName }}</span>
        </div>
      </div>
    </div>

    <!-- 基本信息 -->
    <div class="card">
      <h3 class="sec-title">📋 基本信息</h3>
      <div class="info-grid">
        <div class="row"><span class="label">所在地区</span><span class="value">{{ uni.provinceName }} {{ uni.cityName }}</span></div>
        <div class="row"><span class="label">主管部门</span><span class="value">{{ uni.belong||'--' }}</span></div>
        <div class="row"><span class="label">院校类型</span><span class="value">{{ uni.schoolType||'--' }}</span></div>
        <div class="row"><span class="label">办学层次</span><span class="value">{{ uni.levelName||'--' }}</span></div>
        <div class="row"><span class="label">办学性质</span><span class="value">{{ uni.natureName||'--' }}</span></div>
        <div class="row"><span class="label">双一流</span><span class="value">{{ uni.dualClassName||'--' }}</span></div>
        <div class="row" v-if="uni.website"><span class="label">官网</span><a class="value link" :href="uni.website" target="_blank">{{ uni.website }}</a></div>
        <div class="row" v-if="uni.address"><span class="label">地址</span><span class="value">{{ uni.address }}</span></div>
      </div>
    </div>

    <!-- 简介 -->
    <div class="card" v-if="uni.description">
      <h3 class="sec-title">📖 学校简介</h3>
      <p class="desc">{{ uni.description }}</p>
    </div>

    <!-- 开设专业 -->
    <div class="card">
      <h3 class="sec-title">🎓 开设专业（浙江 2024）</h3>
      <div v-if="majors.length" class="major-list">
        <div v-for="(m, i) in majors" :key="i" class="major-row">
          <div class="major-info">
            <span class="major-name">{{ m.sp_name }}</span>
            <span class="major-cat" v-if="m.level2_name">{{ m.level2_name }}</span>
          </div>
          <div class="major-stats">
            <span class="ms" v-if="m.min_score"><span class="ms-num">{{ m.min_score }}</span><span class="ms-lbl">分</span></span>
            <span class="ms" v-if="m.min_section"><span class="ms-num">{{ m.min_section }}</span><span class="ms-lbl">位次</span></span>
          </div>
        </div>
      </div>
      <div v-else class="no-major">暂无专业数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import { detail } from '@/api/university.js'

const route = useRoute()
const uni = ref(null)
const majors = ref([])

const load = async () => {
  const sid = route.query.schoolId
  if (!sid) return
  try {
    const res = await detail(sid)
    if (res.code === 200) uni.value = res.data
  } catch(e) {}

  // 加载专业
  try {
    const r = await fetch(`/api/major/bySchool?schoolId=${sid}&provinceId=33&year=2024`)
    const d = await r.json()
    if (d.code === 200) majors.value = d.data || []
  } catch(e) {}
}
load()
</script>

<style scoped>
.top-card{ background:#fff; border-radius:14px; padding:20px; display:flex; align-items:center; margin-bottom:10px; box-shadow:0 1px 3px rgba(0,0,0,.04) }
.logo{ width:52px; height:52px; border-radius:12px; margin-right:14px; background:linear-gradient(135deg,#b84644,#c75b4a); display:flex; align-items:center; justify-content:center; flex-shrink:0 }
.logo-char{ font-size:24px; font-weight:700; color:#fff }
.info{ flex:1 }
.info h2{ font-size:18px; font-weight:700; color:#3d2c2c; margin-bottom:8px }
.tags{ display:flex; flex-wrap:wrap; gap:5px }
.t{ font-size:10px; padding:2px 8px; border-radius:4px; font-weight:600 }
.t985{ background:#fdf0ed; color:#b84644 } .t211{ background:#fff7ed; color:#c75b4a }
.tdual{ background:#fef9f0; color:#b07d3e } .tl{ background:#f2f6f0; color:#5a7d4a } .tn{ background:#f3f1f0; color:#8b6f5a }
.card{ background:#fff; border-radius:14px; padding:18px 20px; margin-bottom:10px; box-shadow:0 1px 3px rgba(0,0,0,.04) }
.sec-title{ font-size:14px; font-weight:700; color:#3d2c2c; margin-bottom:14px; padding-left:10px; border-left:3px solid #b84644 }
.info-grid{ display:flex; flex-direction:column; gap:10px }
.row{ display:flex; align-items:baseline }
.label{ width:70px; font-size:12px; color:#a0897c; flex-shrink:0 }
.value{ font-size:13px; color:#3d2c2c }
.link{ color:#b84644; text-decoration:underline }
.desc{ font-size:13px; color:#6b4c3b; line-height:1.8 }
.major-list{ display:flex; flex-direction:column; gap:1px }
.major-row{ display:flex; justify-content:space-between; align-items:center; padding:10px 0; border-bottom:1px solid #f5f0eb }
.major-row:last-child{ border-bottom:none }
.major-info{ flex:1; min-width:0 }
.major-name{ font-size:13px; font-weight:600; color:#3d2c2c; display:block; white-space:nowrap; overflow:hidden; text-overflow:ellipsis }
.major-cat{ font-size:11px; color:#a0897c }
.major-stats{ display:flex; gap:6px; flex-shrink:0 }
.ms{ display:flex; align-items:baseline; gap:2px; padding:2px 8px; background:#f5f0eb; border-radius:5px }
.ms-num{ font-size:13px; font-weight:700; color:#3d2c2c }
.ms-lbl{ font-size:10px; color:#a0897c }
.no-major{ text-align:center; padding:24px; color:#a0897c; font-size:13px }
</style>
