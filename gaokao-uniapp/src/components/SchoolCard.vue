<template>
  <div class="card" @click="$emit('click', school)">
    <div class="top">
      <div class="logo"><span class="logo-char">{{ (school.name||school.schoolName||'?')[0] }}</span></div>
      <div class="info">
        <span class="name">{{ school.name||school.schoolName||'未知' }}</span>
        <div class="tags">
          <span v-if="school.f985==1" class="t t985">985</span>
          <span v-if="school.f211==1" class="t t211">211</span>
          <span v-if="school.dualClassName" class="t tdual">{{ school.dualClassName }}</span>
          <span v-if="school.levelName" class="t tl">{{ school.levelName }}</span>
          <span v-if="school.natureName" class="t tn">{{ school.natureName }}</span>
        </div>
      </div>
    </div>
    <div class="bot">
      <div class="r">
        <span class="v">📍 {{ school.provinceName||'--' }} {{ school.cityName||'' }}</span>
      </div>
      <div class="r" v-if="school.belong">
        <span class="v">🏛️ {{ school.belong }}</span>
      </div>
      <div class="stats" v-if="school.minScore||school.minRank||school.matchRate!==undefined">
        <span v-if="school.minScore" class="st"><span class="sn">{{ school.minScore }}</span><span class="sl">最低分</span></span>
        <span v-if="school.minRank" class="st"><span class="sn">{{ school.minRank }}</span><span class="sl">位次</span></span>
        <span v-if="school.matchRate!==undefined" class="st match"><span class="sn">{{ school.matchRate }}%</span><span class="sl">匹配率</span></span>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({ school:{ type:Object, required:true } })
defineEmits(['click'])
</script>

<style scoped>
.card{ background:#fff; border-radius:12px; padding:16px 18px; margin-bottom:8px; box-shadow:0 1px 3px rgba(0,0,0,.04); cursor:pointer; transition:all .15s }
.card:hover{ box-shadow:0 2px 12px rgba(0,0,0,.06) }
.card:active{ background:#faf7f3 }
.top{ display:flex; align-items:center; margin-bottom:12px }
.logo{ width:42px; height:42px; border-radius:10px; margin-right:12px; background:linear-gradient(135deg,#b84644,#c75b4a); display:flex; align-items:center; justify-content:center; flex-shrink:0 }
.logo-char{ font-size:18px; font-weight:700; color:#fff }
.info{ flex:1; min-width:0 }
.name{ font-size:15px; font-weight:600; color:#3d2c2c; display:block; margin-bottom:5px }
.tags{ display:flex; flex-wrap:wrap; gap:4px }
.t{ font-size:10px; padding:2px 7px; border-radius:4px; font-weight:600 }
.t985{ background:#fdf0ed; color:#b84644 } .t211{ background:#fff7ed; color:#c75b4a }
.tdual{ background:#fef9f0; color:#b07d3e } .tl{ background:#f2f6f0; color:#5a7d4a } .tn{ background:#f3f1f0; color:#8b6f5a }
.bot{ padding-top:10px; border-top:1px solid #f0e8dd }
.r{ margin-bottom:2px }
.v{ font-size:12px; color:#8b6f5a }
.stats{ display:flex; gap:6px; margin-top:6px }
.st{ display:flex; align-items:baseline; gap:2px; padding:3px 10px; background:#f5f0eb; border-radius:6px }
.sn{ font-size:14px; font-weight:700; color:#3d2c2c }
.sl{ font-size:10px; color:#a0897c }
.match .sn{ color:#5a7d4a }
</style>
