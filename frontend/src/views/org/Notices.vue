<template>
  <div>
    <div class="page-head">
      <div><h2>公告管理</h2><p class="sub">机构 / 公告管理 · 按角色定向推送</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">新建公告</el-button></div>
    </div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.notices" :filters="filters">
      <template #title="{ row }"><div class="cell-main">{{ row.title }}</div><div class="cell-sub">{{ (row.content || '').slice(0, 40) }}…</div></template>
      <template #target="{ row }">{{ targetLabel(row.targetRole) }}</template>
      <template #status="{ row }"><span class="tag" :class="NOTICE_TAG[row.publishStatus]">{{ NOTICE_STATUS[row.publishStatus] }}</span></template>
      <template #ops="{ row }">
        <el-button link type="primary" @click="openForm(row)">编辑</el-button>
        <el-button link type="danger" @click="remove(row)">删除</el-button>
      </template>
    </TablePage>

    <el-dialog v-model="visible" :title="form.id ? '编辑公告' : '新建公告'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" maxlength="60" show-word-limit /></el-form-item>
        <el-form-item label="推送对象">
          <el-select v-model="form.targetRole" style="width: 100%">
            <el-option label="全体" value="ALL" />
            <el-option label="家长" value="PARENT" />
            <el-option label="教练" value="COACH" />
          </el-select>
        </el-form-item>
        <el-form-item label="正文"><el-input v-model="form.content" type="textarea" :rows="6" maxlength="1000" show-word-limit /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.publishStatus" style="width: 100%">
            <el-option v-for="(t, i) in NOTICE_STATUS" :key="i" :label="t" :value="i" />
          </el-select>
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
import { NOTICE_STATUS, NOTICE_TAG } from '../../utils/format'

const table = ref(null)
const visible = ref(false)
const saving = ref(false)
const form = reactive({})
const columns = [
  { label: '标题', slot: 'title', minWidth: 320 },
  { label: '推送对象', slot: 'target', minWidth: 100 },
  { label: '状态', slot: 'status', minWidth: 90 },
  { label: '发布时间', prop: 'publishAt', minWidth: 160 },
  { label: '创建时间', prop: 'createTime', minWidth: 160 }
]
const filters = [{ key: 'status', label: '全部状态', type: 'select', options: NOTICE_STATUS.map((t, i) => ({ value: i, label: t })) }]

const targetLabel = (v) => (v === 'PARENT' ? '家长' : v === 'COACH' ? '教练' : '全体')

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row } : { targetRole: 'ALL', publishStatus: 1 })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.org.saveNotice(form)
    ElMessage.success('已保存')
    visible.value = false
    table.value.reload()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!(await confirmBox(`确定删除公告「${row.title}」？`))) return
  await api.org.deleteNotice(row.id)
  ElMessage.success('已删除')
  table.value.reload()
}
</script>
