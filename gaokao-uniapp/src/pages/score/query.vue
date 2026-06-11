<template>
  <div>
    <div class="form">
      <select v-model="q.province" class="sel"><option value="">选择省份</option><option v-for="p in provinces" :key="p" :value="p">{{ p }}</option></select>
      <select v-model="q.year" class="sel"><option value="">选择年份</option><option v-for="y in years" :key="y" :value="y">{{ y }}</option></select>
      <div class="rad"><span v-for="t in ['理科','文科','综合']" :key="t" :class="['r',{on:q.type===t}]" @click="q.type=t">{{ t }}</span></div>
      <input v-model="q.name" class="inp" placeholder="院校名称（选填）" />
      <button class="btn" @click="doQuery">🔍 查询分数线</button>
    </div>
    <div v-if="loading" style="text-align:center;padding:40px;color:#94a3b8">查询中...</div>
    <div v-else-if="list.length" class="result">
      <div style="display:flex;justify-content:space-between;margin-bottom:12px"><span style="font-size:16px;font-weight:700">查询结果</span><span style="font-size:12px;color:#94a3b8">共 {{ list.length }} 条</span></div>
      <div class="tbl">
        <div class="tr th"><span class="td w2">院校</span><span class="td">最低分</span><span class="td">最高分</span><span class="td">平均分</span><span class="td">位次</span></div>
        <div v-for="it in list" :key="it.id" class="tr" @click="goDet(it)" style="cursor:pointer">
          <span class="td w2 bold">{{ it.universityName||it.name||'--' }}</span>
          <span class="td">{{ it.minScore||'--' }}</span><span class="td">{{ it.maxScore||'--' }}</span>
          <span class="td">{{ it.avgScore||'--' }}</span><span class="td rank">{{ it.minRank||'--' }}</span>
        </div>
      </div>
    </div>
    <div v-else-if="done" style="text-align:center;padding:40px;color:#94a3b8">暂无数据</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { byScore } from '@/api/admission.js'

const router = useRouter()
const provinces = ['北京','上海','天津','重庆','河北','山西','内蒙古','辽宁','吉林','黑龙江','江苏','浙江','安徽','福建','江西','山东','河南','湖北','湖南','广东','广西','海南','四川','贵州','云南','西藏','陕西','甘肃','青海','宁夏','新疆']
const years = ['2025','2024','2023','2022']
const q = ref({ province:'', year:'', type:'理科', name:'' })
const list = ref([]), loading = ref(false), done = ref(false)

const doQuery = async () => {
  if (!q.value.province||!q.value.year) { alert('请选择省份和年份'); return }
  done.value = true; loading.value = true; list.value = []
  try {
    const res = await byScore({province:q.value.province, year:parseInt(q.value.year), subject:q.value.type, universityName:q.value.name||undefined})
    if (res.code===200) list.value = res.data.list||[]
  } catch(e) {} finally { loading.value = false }
}
const goDet = (it) => { if (it.schoolId) router.push('/university/detail?schoolId='+it.schoolId) }
</script>

<style scoped>
.form { background:#fff; border-radius:12px; padding:16px; margin-bottom:12px; }
.sel { width:100%; padding:12px; margin-bottom:12px; border:2px solid #e2e8f0; border-radius:8px; font-size:14px; background:#f8fafc; }
.rad { display:flex; gap:12px; margin-bottom:12px; }
.r { font-size:13px; padding:8px 20px; background:#f8fafc; border:2px solid #e2e8f0; border-radius:8px; color:#64748b; cursor:pointer; }
.r.on { background:#eff6ff; border-color:#2563eb; color:#2563eb; }
.inp { width:100%; padding:12px; margin-bottom:12px; border:2px solid #e2e8f0; border-radius:8px; font-size:14px; }
.btn { width:100%; padding:14px; background:linear-gradient(135deg,#2563eb,#4f46e5); color:#fff; border:none; border-radius:12px; font-size:16px; font-weight:600; cursor:pointer; }
.result { background:#fff; border-radius:12px; padding:16px; }
.tbl { border:1px solid #f0f0f0; border-radius:8px; overflow:hidden; }
.tr { display:flex; padding:10px 0; border-bottom:1px solid #f0f0f0; align-items:center; }
.tr:last-child { border-bottom:none; }
.th { background:#f8fafc; font-weight:600; }
.td { flex:1; text-align:center; font-size:13px; color:#475569; }
.w2 { flex:2; text-align:left; padding-left:10px; }
.bold { font-weight:600; }
.rank { color:#2563eb; font-weight:600; }
</style>
