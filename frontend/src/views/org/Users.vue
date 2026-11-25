<template>
  <div>
    <div class="page-head">
      <div><h2>用户管理</h2><p class="sub">机构 / 用户管理 · 三类角色共用账号表</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">新增用户</el-button></div>
    </div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.users" :filters="filters">
      <template #username="{ row }"><div class="cell-main mono">{{ row.username }}</div><div class="cell-sub">{{ row.realName }}</div></template>
      <template #role="{ row }"><span class="tag level">{{ row.roleName }}</span></template>
      <template #status="{ row }"><span class="tag" :class="row.status ? 'ok' : 'bad'">{{ row.status ? '正常' : '禁用' }}</span></template>
      <template #ops="{ row }">
        <el-button link type="primary" @click="openForm(row)">编辑</el-button>
        <el-button link type="warning" @click="reset(row)">重置密码</el-button>
        <el-button link :type="row.status ? 'danger' : 'success'" @click="toggle(row)">{{ row.status ? '禁用' : '启用' }}</el-button>
      </template>
    </TablePage>

    <el-dialog v-model="visible" :title="form.id ? '编辑用户' : '新增用户'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="登录账号"><el-input v-model="form.username" :disabled="!!form.id" placeholder="如 parent17" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleCode" style="width: 100%">
            <el-option label="机构管理员" value="ORG" />
            <el-option label="教练" value="COACH" />
            <el-option label="家长" value="PARENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%"><el-option label="正常" :value="1" /><el-option label="禁用" :value="0" /></el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { ROLE_LABEL } from '../../utils/format'

const table = ref(null)
const visible = ref(false)
const saving = ref(false)
const form = reactive({})
const columns = [
  { label: '账号', slot: 'username', minWidth: 160 },
  { label: '角色', slot: 'role', minWidth: 110 },
  { label: '手机号', prop: 'phone', minWidth: 130 },
  { label: '状态', slot: 'status', minWidth: 80 },
  { label: '最后登录', prop: 'lastLoginAt', minWidth: 160 }
]
const filters = [
  { key: 'keyword', label: '账号 / 姓名', type: 'input' },
  { key: 'role', label: '全部角色', type: 'select', options: Object.entries(ROLE_LABEL).map(([v, l]) => ({ value: v, label: l })) }
]

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row } : { roleCode: 'PARENT', status: 1 })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.org.saveUser(form)
    ElMessage.success('已保存，初始密码 123456')
    visible.value = false
    table.value.reload()
  } finally {
    saving.value = false
  }
}

async function reset(row) {
  if (!(await confirmBox(`将「${row.username}」的密码重置为 123456？`))) return
  await api.org.resetPassword(row.id)
  ElMessage.success('密码已重置为 123456')
}

async function toggle(row) {
  await api.org.userStatus(row.id, { status: row.status ? 0 : 1 })
  ElMessage.success('状态已更新')
  table.value.reload()
}
</script>
