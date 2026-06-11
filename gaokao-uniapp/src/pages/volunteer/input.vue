<template>
  <div>
    <div class="card">
      <div class="head"><h2>📝 填写高考信息</h2><p>基于位次法智能推荐志愿方案</p></div>
      <div class="f"><label>高考省份 <span class="req">*</span></label>
        <select v-model="f.province" class="ctl"><option value="">请选择省份</option><option v-for="p in provinces" :key="p" :value="p">{{ p }}</option></select>
      </div>
      <div class="f"><label>科类 <span class="req">*</span></label>
        <div class="radios"><span v-for="t in types" :key="t" :class="['r',{on:f.type===t}]" @click="f.type=t">{{ t }}</span></div>
      </div>
      <div class="f"><label>全省位次 <span class="req">*</span></label>
        <input v-model="f.section" class="ctl" type="number" placeholder="输入你的全省排名，如 5000" />
        <p class="hint">位次是推荐核心依据，请准确填写</p>
      </div>
      <div class="f"><label>高考分数 <span class="opt">选填</span></label>
        <input v-model="f.score" class="ctl" type="number" placeholder="仅作展示参考" />
      </div>
      <button class="btn" @click="handleSubmit">🚀 智能推荐志愿</button>
    </div>
    <div class="tips">
      <h3>📌 冲稳保策略</h3>
      <div class="t rush"><span class="dot"></span><div><strong>冲一冲</strong> · 位次比你高15%-60%</div></div>
      <div class="t stable"><span class="dot"></span><div><strong>稳一稳</strong> · 位次与你接近</div></div>
      <div class="t safe"><span class="dot"></span><div><strong>保一保</strong> · 位次比你低，确保录取</div></div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useVolunteerStore } from '@/store/index.js'
const router=useRouter(); const store=useVolunteerStore()
const provinces=['北京','上海','天津','重庆','河北','山西','内蒙古','辽宁','吉林','黑龙江','江苏','浙江','安徽','福建','江西','山东','河南','湖北','湖南','广东','广西','海南','四川','贵州','云南','西藏','陕西','甘肃','青海','宁夏','新疆']
const types=['理科','文科','综合']
const f=ref({province:'',type:'理科',section:'',score:''})
const handleSubmit=()=>{
  if(!f.value.province)return alert('请选择省份'); if(!f.value.section)return alert('请输入位次')
  const s=parseInt(f.value.section); if(isNaN(s)||s<1)return alert('请输入有效位次')
  store.setInputData({province:f.value.province,subject:f.value.type,score:parseInt(f.value.score)||null,rank:s})
  router.push('/volunteer/result')
}
</script>

<style scoped>
.card{ background:#fff; border-radius:14px; padding:24px; margin-bottom:14px; box-shadow:0 1px 4px rgba(0,0,0,.04) }
.head{ text-align:center; margin-bottom:22px; padding-bottom:18px; border-bottom:1px solid #f0e8dd }
.head h2{ font-size:18px; font-weight:700; color:#3d2c2c; margin-bottom:3px }
.head p{ font-size:13px; color:#a0897c }
.f{ margin-bottom:18px }
.f label{ font-size:13px; font-weight:600; color:#4a3a2e; display:block; margin-bottom:5px }
.req{ color:#b84644 } .opt{ font-size:10px; background:#f5f0eb; color:#a0897c; padding:1px 5px; border-radius:3px; margin-left:3px; font-weight:400 }
.ctl{ width:100%; padding:11px 14px; border:1.5px solid #e0d5c5; border-radius:10px; font-size:14px; background:#fdfaf6; color:#3d2c2c; transition:all .2s }
.ctl:focus{ border-color:#b84644; background:#fff; box-shadow:0 0 0 3px rgba(184,70,68,.08) }
.hint{ font-size:11px; color:#a0897c; margin-top:5px }
.radios{ display:flex; gap:10px }
.r{ font-size:14px; padding:10px 24px; background:#fdfaf6; border:1.5px solid #e0d5c5; border-radius:10px; color:#8b6f5a; cursor:pointer; transition:all .15s }
.r:hover{ border-color:#c75b4a }
.r.on{ background:#fdf0ed; border-color:#b84644; color:#b84644; font-weight:600 }
.btn{ width:100%; padding:15px; background:#b84644; color:#fff; border:none; border-radius:12px; font-size:16px; font-weight:600; cursor:pointer; margin-top:8px; transition:all .2s }
.btn:hover{ background:#a33d3b; box-shadow:0 4px 16px rgba(184,70,68,.25) }
.tips{ background:#fff; border-radius:14px; padding:18px 22px; box-shadow:0 1px 4px rgba(0,0,0,.04) }
.tips h3{ font-size:14px; font-weight:700; color:#3d2c2c; margin-bottom:12px }
.t{ display:flex; gap:8px; padding:8px 0; font-size:13px; color:#6b4c3b; line-height:1.6 }
.dot{ width:8px; height:8px; border-radius:50%; margin-top:5px; flex-shrink:0 }
.rush .dot{ background:#b84644 } .stable .dot{ background:#d4a373 } .safe .dot{ background:#5a7d4a }
.t strong{ color:#3d2c2c }
</style>
