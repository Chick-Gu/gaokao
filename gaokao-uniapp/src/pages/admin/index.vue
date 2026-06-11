<template>
  <div>
    <div class="header">
      <h1>🔧 账户管理系统</h1>
      <div class="h-right">
        <span class="h-badge">{{ stats.total }} 用户</span>
        <button class="h-btn" @click="logout">退出</button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats">
      <div class="st-card"><div class="st-num">{{ stats.total }}</div><div class="st-label">总用户</div></div>
      <div class="st-card"><div class="st-num">{{ stats.admins }}</div><div class="st-label">管理员</div></div>
      <div class="st-card"><div class="st-num">{{ stats.today }}</div><div class="st-label">今日新增</div></div>
    </div>

    <!-- 搜索+操作 -->
    <div class="toolbar">
      <input v-model="keyword" class="tb-search" placeholder="搜索手机号/昵称" @keyup.enter="fetchUsers" />
      <button class="tb-btn" @click="fetchUsers">🔍</button>
      <button class="tb-btn primary" @click="showAdd = true; editing = {}">+ 新建</button>
      <span v-if="selected.length" style="color:#ef4444;margin-left:12px;cursor:pointer" @click="batchDel">{{ selected.length }} 选中 → 批量删除</span>
    </div>

    <!-- 用户表格 -->
    <div class="table-wrap">
      <table>
        <thead>
          <tr><th><input type="checkbox" @change="toggleAll"></th><th>ID</th><th>手机号</th><th>昵称</th><th>角色</th><th>注册时间</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td><input type="checkbox" :value="u.id" v-model="selected"></td>
            <td>{{ u.id }}</td>
            <td>{{ u.phone || '--' }}</td>
            <td>{{ u.nickname }}</td>
            <td><span :class="['role', u.role]">{{ u.role }}</span></td>
            <td>{{ fmt(u.createdAt) }}</td>
            <td>
              <button class="act edit" @click="editUser(u)">编辑</button>
              <button class="act del" @click="delUser(u.id)" :disabled="u.role==='admin'">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页 -->
    <div class="pager" v-if="pages>1">
      <button :disabled="page<=1" @click="page--;fetchUsers()">‹</button>
      <span>{{ page }} / {{ pages }}</span>
      <button :disabled="page>=pages" @click="page++;fetchUsers()">›</button>
    </div>

    <!-- 编辑弹窗 -->
    <div class="modal" v-if="showAdd">
      <div class="modal-card">
        <h3>{{ editing.id ? '编辑用户' : '新建用户' }}</h3>
        <div class="field"><label>手机号</label><input v-model="editing.phone"></div>
        <div class="field"><label>昵称</label><input v-model="editing.nickname"></div>
        <div class="field"><label>角色</label>
          <select v-model="editing.role"><option value="user">user</option><option value="vip">vip</option><option value="admin">admin</option></select>
        </div>
        <div class="modal-actions">
          <button class="m-btn cancel" @click="showAdd=false">取消</button>
          <button class="m-btn save" @click="saveUser">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const users = ref([]), selected = ref([]), keyword = ref('')
const page = ref(1), pages = ref(1)
const showAdd = ref(false), editing = ref({})
const stats = ref({ total: 0, admins: 0, today: 0 })
const token = localStorage.getItem('token') || ''

const headers = { 'Authorization': `Bearer ${token}`, 'Content-Type': 'application/json' }

const fetchUsers = async () => {
  const qs = `?page=${page.value}&size=20${keyword.value ? '&keyword='+keyword.value : ''}`
  const r = await fetch('/api/admin/users'+qs, { headers })
  const d = await r.json()
  if (d.code === 200) { users.value = d.data.list; pages.value = d.data.pages }
  else if (r.status === 401) { router.push('/login') }
}

const fetchStats = async () => {
  const r = await fetch('/api/admin/stats', { headers })
  const d = await r.json()
  if (d.code === 200) stats.value = d.data
}

const editUser = (u) => { editing.value = { ...u }; showAdd.value = true }
const saveUser = async () => {
  await fetch('/api/admin/users', { method:'POST', headers, body: JSON.stringify(editing.value) })
  showAdd.value = false; editing.value = {}; fetchUsers(); fetchStats()
}

const delUser = async (id) => {
  if (!confirm('确认删除？')) return
  await fetch(`/api/admin/users/${id}`, { method:'DELETE', headers })
  fetchUsers(); fetchStats()
}

const batchDel = async () => {
  if (!confirm(`确认删除 ${selected.value.length} 个用户？`)) return
  await fetch('/api/admin/users/batch-delete', { method:'POST', headers, body: JSON.stringify({ids:selected.value}) })
  selected.value = []; fetchUsers(); fetchStats()
}

const toggleAll = (e) => {
  selected.value = e.target.checked ? users.value.map(u => u.id) : []
}

const logout = () => { localStorage.removeItem('token'); router.push('/login') }
const fmt = (s) => s ? s.substring(0,10) : '--'

onMounted(() => {
  if (token) { fetchUsers(); fetchStats() } else router.push('/login')
})
</script>

<style scoped>
.header { background:#1e293b; color:#fff; padding:16px 20px; display:flex; justify-content:space-between; align-items:center; margin:-12px -12px 16px; }
.header h1 { font-size:20px; }
.h-right { display:flex; align-items:center; gap:12px; }
.h-badge { background:#334155; padding:4px 12px; border-radius:12px; font-size:13px; }
.h-btn { background:#475569; border:none; color:#fff; padding:6px 14px; border-radius:8px; cursor:pointer; }
.stats { display:grid; grid-template-columns:repeat(3,1fr); gap:12px; margin-bottom:16px; }
.st-card { background:#fff; padding:20px; border-radius:12px; text-align:center; }
.st-num { font-size:28px; font-weight:700; color:#2563eb; }
.st-label { font-size:13px; color:#94a3b8; margin-top:4px; }
.toolbar { display:flex; gap:8px; margin-bottom:12px; align-items:center; }
.tb-search { flex:1; padding:10px; border:1px solid #e2e8f0; border-radius:8px; font-size:14px; }
.tb-btn { padding:10px 16px; background:#f1f5f9; border:1px solid #e2e8f0; border-radius:8px; cursor:pointer; }
.tb-btn.primary { background:#2563eb; color:#fff; border:none; }
.table-wrap { background:#fff; border-radius:12px; overflow:hidden; }
table { width:100%; border-collapse:collapse; }
th, td { padding:12px 10px; text-align:left; font-size:13px; border-bottom:1px solid #f0f0f0; }
th { background:#f8fafc; font-weight:600; color:#64748b; }
.role { padding:2px 8px; border-radius:4px; font-size:11px; font-weight:500; }
.role.admin { background:#fef2f2; color:#dc2626; }
.role.vip { background:#fefce8; color:#ca8a04; }
.role.user { background:#f0fdf4; color:#16a34a; }
.act { border:none; padding:4px 10px; border-radius:4px; font-size:12px; cursor:pointer; margin-right:4px; }
.act.edit { background:#eff6ff; color:#2563eb; }
.act.del { background:#fef2f2; color:#dc2626; }
.act:disabled { opacity:.3; cursor:not-allowed; }
.pager { display:flex; justify-content:center; gap:16px; padding:16px; }
.pager button { padding:8px 20px; border:1px solid #e2e8f0; border-radius:8px; background:#fff; cursor:pointer; }
.pager button:disabled { opacity:.3; }
.modal { position:fixed; inset:0; background:rgba(0,0,0,.5); display:flex; align-items:center; justify-content:center; z-index:200; }
.modal-card { background:#fff; border-radius:16px; padding:24px; width:90%; max-width:400px; }
.modal-card h3 { font-size:18px; margin-bottom:16px; }
.field { margin-bottom:12px; }
.field label { display:block; font-size:13px; color:#64748b; margin-bottom:4px; }
.field input, .field select { width:100%; padding:10px; border:1px solid #e2e8f0; border-radius:8px; font-size:14px; }
.modal-actions { display:flex; gap:8px; justify-content:flex-end; margin-top:16px; }
.m-btn { padding:10px 24px; border:none; border-radius:8px; cursor:pointer; font-size:14px; }
.m-btn.cancel { background:#f1f5f9; color:#64748b; }
.m-btn.save { background:#2563eb; color:#fff; }
</style>
