<template>
  <div>
    <div class="form">
      <input v-model="keyword" class="inp" placeholder="专业名称（如：计算机、临床医学）" @keyup.enter="search" />
      <div class="row">
        <select v-model="province" class="sel half"><option value="">全部省份</option><option v-for="p in provinces" :key="p" :value="p">{{ p }}</option></select>
        <select v-model="year" class="sel half"><option :value="null">全部年份</option><option v-for="y in years" :key="y" :value="y">{{ y }}</option></select>
      </div>
      <div class="row">
        <input v-model.number="minScore" class="sel half" type="number" placeholder="最低分 ≥" />
        <input v-model.number="minRank" class="sel half" type="number" placeholder="位次 ≤" />
      </div>
      <button class="btn" @click="search">🔍 搜索专业</button>
    </div>

    <div v-if="loading" style="text-align:center;padding:40px;color:#94a3b8">搜索中...</div>

    <div v-else-if="list.length" class="result">
      <div class="rh"><span class="rt">搜索结果</span><span class="rc">共 {{ total }} 条</span></div>
      <div class="tbl">
        <div class="tr th">
          <span class="td w3">学校/专业</span><span class="td">最低分</span><span class="td">位次</span><span class="td">年份</span>
        </div>
        <div v-for="it in list" :key="it.school_id+it.sp_name+it.year" class="tr" @click="goDet(it)">
          <span class="td w3">
            <span class="uname">{{ it.universityName }}</span>
            <span class="mname">{{ it.sp_name }}</span>
            <span class="batch">{{ it.local_batch_name }}</span>
          </span>
          <span class="td sc">{{ it.min_score||'--' }}</span>
          <span class="td rk">{{ it.min_section||'--' }}</span>
          <span class="td">{{ it.year }}</span>
        </div>
      </div>
    </div>

    <div v-else-if="searched" style="text-align:center;padding:40px;color:#94a3b8">无匹配结果</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const provinces = ['北京','上海','天津','重庆','河北','山西','内蒙古','辽宁','吉林','黑龙江','江苏','浙江','安徽','福建','江西','山东','河南','湖北','湖南','广东','广西','海南','四川','贵州','云南','西藏','陕西','甘肃','青海','宁夏','新疆']
const years = [2025,2024,2023,2022]

const keyword = ref(''), province = ref(''), year = ref(null)
const minScore = ref(null), minRank = ref(null)
const list = ref([]), total = ref(0), loading = ref(false), searched = ref(false)

const search = async () => {
  if (!keyword.value) return alert('请输入专业名称')
  loading.value = true; searched.value = true
  const params = new URLSearchParams({ keyword: keyword.value, page:'1', size:'50' })
  if (province.value) params.set('province', province.value)
  if (year.value) params.set('year', year.value)
  if (minScore.value) params.set('minScore', minScore.value)
  if (minRank.value) params.set('maxRank', minRank.value)
  try {
    const r = await fetch('/api/major/search?'+params)
    const d = await r.json()
    if (d.code===200) { list.value=d.data.list; total.value=d.data.total }
  } catch(e) {} finally { loading.value = false }
}

const goDet = (it) => { if (it.school_id) router.push('/university/detail?schoolId='+it.school_id) }
</script>

<style scoped>
.form { background:#fff; border-radius:12px; padding:16px; margin-bottom:12px; }
.inp { width:100%; padding:12px; border:2px solid #e2e8f0; border-radius:8px; font-size:15px; margin-bottom:10px; }
.row { display:flex; gap:8px; margin-bottom:10px; }
.sel { padding:10px; border:2px solid #e2e8f0; border-radius:8px; font-size:14px; background:#f8fafc; }
.half { flex:1; }
.btn { width:100%; padding:14px; background:linear-gradient(135deg,#2563eb,#4f46e5); color:#fff; border:none; border-radius:12px; font-size:16px; font-weight:600; cursor:pointer; }
.result { background:#fff; border-radius:12px; padding:16px; }
.rh { display:flex; justify-content:space-between; margin-bottom:12px; }
.rt { font-size:16px; font-weight:700; } .rc { font-size:12px; color:#94a3b8; }
.tbl { border:1px solid #f0f0f0; border-radius:8px; overflow:hidden; }
.tr { display:flex; padding:10px 0; border-bottom:1px solid #f0f0f0; align-items:center; cursor:pointer; }
.tr:last-child { border-bottom:none; }
.th { background:#f8fafc; font-weight:600; }
.td { flex:1; text-align:center; font-size:13px; color:#475569; }
.w3 { flex:3; text-align:left; padding-left:10px; display:flex; flex-direction:column; }
.uname { font-weight:600; color:#1a1a2e; }
.mname { color:#475569; margin-top:2px; }
.batch { font-size:11px; color:#94a3b8; }
.sc { color:#dc2626; font-weight:600; }
.rk { color:#2563eb; font-weight:600; }
</style>
