<template>
  <div>
    <div class="header">
      <h2>🎯 志愿推荐方案</h2>
      <p>位次法智能分析</p>
      <div class="summary">
        <div class="si"><span class="sv">{{ input.province }}</span><span class="sl">省份</span></div>
        <div class="si"><span class="sv">{{ input.subject }}</span><span class="sl">科类</span></div>
        <div class="si"><span class="sv big">{{ input.rank }}</span><span class="sl">位次</span></div>
        <div class="si" v-if="input.score"><span class="sv">{{ input.score }}</span><span class="sl">分数</span></div>
      </div>
    </div>
    <div v-if="loading" class="ld">⏳ 正在智能分析中...</div>
    <template v-else>
      <div v-if="rush.length" class="sec"><div class="sec-t">🔴 冲一冲 · {{rush.length}}所 · 录取率25%-50%</div><SchoolCard v-for="s in rush" :key="s.schoolId" :school="s" @click="goDet(s)"/></div>
      <div v-if="stable.length" class="sec"><div class="sec-t">🟡 稳一稳 · {{stable.length}}所 · 录取率50%-80%</div><SchoolCard v-for="s in stable" :key="s.schoolId" :school="s" @click="goDet(s)"/></div>
      <div v-if="safe.length" class="sec"><div class="sec-t">🟢 保一保 · {{safe.length}}所 · 录取率80%+</div><SchoolCard v-for="s in safe" :key="s.schoolId" :school="s" @click="goDet(s)"/></div>
      <div v-if="!rush.length&&!stable.length&&!safe.length" class="empty">📭 暂无匹配结果，请调整条件</div>
    </template>
    <div class="bar"><button class="bb" @click="$router.push('/volunteer')">← 重新填写</button><button class="bs" @click="savePlan">💾 保存方案</button></div>
  </div>
</template>

<script setup>
import { ref,onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useVolunteerStore } from '@/store/index.js'
import { recommend } from '@/api/volunteer.js'
import SchoolCard from '@/components/SchoolCard.vue'
const router=useRouter();const store=useVolunteerStore()
const input=ref({});const rush=ref([]),stable=ref([]),safe=ref([]),loading=ref(false)
onMounted(async()=>{input.value=store.inputData;if(!input.value.rank){router.push('/volunteer');return};loading.value=true;try{const r=await recommend({provinceId:input.value.province,type:input.value.subject,section:input.value.rank,score:input.value.score,year:2024});if(r.code===200&&r.data){rush.value=r.data.rush||[];stable.value=r.data.stable||[];safe.value=r.data.safe||[]}}catch(e){}finally{loading.value=false}})
const goDet=(s)=>{if(s?.schoolId)router.push('/university/detail?schoolId='+s.schoolId)}
const savePlan=()=>{store.savePlan({input:input.value,rush:rush.value,stable:stable.value,safe:safe.value});alert('方案已保存')}
</script>

<style scoped>
.header{ background:linear-gradient(135deg,#b84644,#c75b4a,#d4a373); padding:24px 20px; text-align:center; color:#fff; margin:-14px -14px 16px }
.header h2{ font-size:20px; font-weight:700; margin-bottom:2px }
.header p{ font-size:13px; opacity:.8; margin-bottom:16px }
.summary{ display:flex; justify-content:center; gap:24px }
.si{ display:flex; flex-direction:column } .sv{ font-size:18px; font-weight:700 } .sv.big{ font-size:22px } .sl{ font-size:10px; opacity:.6; margin-top:1px }
.ld{ text-align:center; padding:60px 0; color:#a0897c; font-size:15px }
.sec{ margin-bottom:14px }
.sec-t{ font-size:14px; font-weight:600; color:#3d2c2c; margin-bottom:8px }
.empty{ text-align:center; padding:60px 0; color:#a0897c; font-size:15px }
.bar{ position:fixed; bottom:0; left:50%; transform:translateX(-50%); width:100%; max-width:520px; background:#fff; padding:12px 16px; display:flex; gap:10px; border-top:1px solid #f0e8dd; z-index:99 }
.bb{ flex:1; height:42px; border-radius:10px; border:1.5px solid #e0d5c5; font-size:14px; color:#8b6f5a; background:#fff; cursor:pointer }
.bs{ flex:1.5; height:42px; border-radius:10px; font-size:14px; font-weight:600; color:#fff; background:#b84644; cursor:pointer }
.bs:hover{ background:#a33d3b }
</style>
