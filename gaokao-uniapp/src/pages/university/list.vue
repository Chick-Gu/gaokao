<template>
  <div>
    <div class="filter">
      <select v-model="fProv" class="fc" @change="doSearch"><option value="">全部省份</option><option v-for="p in provs" :key="p" :value="p">{{ p }}</option></select>
      <select v-model="fLevel" class="fc" @change="doSearch"><option value="">全部层次</option><option value="本科">本科</option><option value="专科（高职）">专科</option></select>
      <select v-model="fNature" class="fc" @change="doSearch"><option value="">全部性质</option><option value="公办">公办</option><option value="民办">民办</option><option value="独立学院">独立学院</option><option value="中外合作">中外合作</option></select>
      <input v-model="keyword" class="fs" placeholder="搜索" @keyup.enter="doSearch" />
    </div>
    <div v-if="loading" style="text-align:center;padding:40px;color:#94a3b8">加载中...</div>
    <div v-else>
      <SchoolCard v-for="s in schools" :key="s.schoolId" :school="s" @click="goDetail(s)" />
      <div v-if="!schools.length" style="text-align:center;padding:40px;color:#94a3b8">没有匹配院校</div>
      <div v-if="total>10" style="display:flex;justify-content:center;gap:16px;padding:16px 0">
        <button :disabled="page<=1" @click="page--;fetchData()" style="padding:8px 16px;border:1px solid #e2e8f0;border-radius:8px;background:#fff;cursor:pointer">上一页</button>
        <span style="line-height:36px;font-size:14px;color:#64748b">{{ page }}/{{ Math.ceil(total/10) }}</span>
        <button :disabled="page*10>=total" @click="page++;fetchData()" style="padding:8px 16px;border:1px solid #e2e8f0;border-radius:8px;background:#fff;cursor:pointer">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { list, search } from '@/api/university.js'
import SchoolCard from '@/components/SchoolCard.vue'

const router = useRouter()
const schools = ref([]), loading = ref(false), page = ref(1), total = ref(0)
const keyword = ref(''), fProv = ref(''), fLevel = ref(''), fNature = ref('')
const provs = ['北京','上海','天津','重庆','河北','山西','内蒙古','辽宁','吉林','黑龙江','江苏','浙江','安徽','福建','江西','山东','河南','湖北','湖南','广东','广西','海南','四川','贵州','云南','西藏','陕西','甘肃','青海','宁夏','新疆']

const fetchData = async () => {
  loading.value = true
  try {
    const params = { page:page.value, size:10 }
    if (keyword.value && !fProv.value && !fLevel.value && !fNature.value) { params.name = keyword.value; const res = await search(params); if (res.code===200) { schools.value=res.data.records; total.value=res.data.total } }
    else {
      if (fProv.value) params.province=fProv.value
      if (fLevel.value) params.level=fLevel.value
      if (fNature.value) params.nature=fNature.value
      if (keyword.value) params.name=keyword.value
      const res = await list(params)
      if (res.code===200) { schools.value=res.data.records; total.value=res.data.total }
    }
  } catch(e) {} finally { loading.value = false }
}

const doSearch = () => { page.value=1; fetchData() }
const goDetail = (s) => router.push('/university/detail?schoolId='+s.schoolId)
onMounted(fetchData)
</script>

<style scoped>
.filter { display:flex; gap:6px; padding:8px 0; flex-wrap:wrap; }
.fc { font-size:12px; padding:6px 10px; border:1px solid #e2e8f0; border-radius:6px; background:#fff; color:#475569; }
.fs { flex:1; min-width:100px; font-size:12px; padding:6px 10px; border:1px solid #e2e8f0; border-radius:6px; }
button:disabled { opacity:.4; cursor:not-allowed; }
</style>
