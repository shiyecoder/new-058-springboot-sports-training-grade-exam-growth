<template>
  <div>
    <div class="page-head">
      <div><h2>教练管理</h2><p class="sub">机构 / 教练管理 · 带训量与考级通过率</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">新增教练</el-button></div>
    </div>
    <div class="card">
      <el-table :data="rows" stripe v-loading="loading" empty-text="暂无教练">
        <el-table-column label="教练" min-width="160">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 10px">
              <img :src="row.avatar" class="avatar" alt="教练" />
              <div><div class="cell-main">{{ row.name }}</div><div class="cell-sub mono">{{ row.username }}</div></div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="sport" label="项目" width="90" />
        <el-table-column label="在训学员" width="100"><template #default="{ row }"><span class="mono">{{ row.studentCount }}</span></template></el-table-column>
        <el-table-column label="近 30 天课时" width="130"><template #default="{ row }"><span class="mono">{{ row.monthHours }}</span></template></el-table-column>
        <el-table-column label="考级通过率" width="120">
          <template #default="{ row }"><span class="mono" :style="{ color: row.passRate >= 85 ? '#2f8f6b' : '#c08a1e' }">{{ row.passRate }}%</span></template>
        </el-table-column>
        <el-table-column prop="venue" label="驻馆" width="100" />
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }"><span class="tag" :class="row.status ? 'ok' : 'info'">{{ row.status ? '在职' : '停用' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="right">
          <template #default="{ row }"><el-button link type="primary" @click="openForm(row)">编辑</el-button></template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑教练' : '新增教练'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="登录账号"><el-input v-model="form.username" :disabled="!!form.id" placeholder="coach09" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%"><el-option label="在职" :value="1" /><el-option label="停用" :value="0" /></el-select>
        </el-form-item>
        <div class="hint"><b>初始密码</b>：新建教练账号默认 123456，首次登录后请自行修改。</div>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../api'

const rows = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({})

async function load() {
  loading.value = true
  try {
    rows.value = await api.org.coaches()
  } finally {
    loading.value = false
  }
}

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row, realName: row.name } : { roleCode: 'COACH', status: 1 })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.org.saveUser({ ...form, roleCode: 'COACH' })
    ElMessage.success('已保存')
    visible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.avatar { width: 34px; height: 34px; border-radius: 50%; object-fit: cover; }
</style>
