<template>
  <div>
    <div class="page-head"><div><h2>课程报名</h2><p class="sub">机构 / 课程报名 · 审核通过后写入学员课程</p></div></div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.enrolls" :filters="filters">
      <template #no="{ row }"><div class="cell-main mono">{{ row.enrollNo }}</div><div class="cell-sub">{{ row.createTime }}</div></template>
      <template #fee="{ row }"><span class="mono">{{ money(row.fee) }}</span></template>
      <template #status="{ row }"><span class="tag" :class="ENROLL_TAG[row.status]">{{ ENROLL_STATUS[row.status] }}</span></template>
      <template #ops="{ row }">
        <el-button v-if="row.status === 0" link type="primary" @click="audit(row)">审核</el-button>
        <span v-else class="small muted">{{ row.remark || '已处理' }}</span>
      </template>
    </TablePage>

    <el-dialog v-model="visible" title="审核课程报名" width="460px">
      <div class="kv" style="margin-bottom: 14px">
        <div class="k">报名号</div><div class="mono">{{ current.enrollNo }}</div>
        <div class="k">学员</div><div>{{ current.studentName }}</div>
        <div class="k">课程</div><div>{{ current.courseName }}</div>
        <div class="k">学费</div><div class="mono">{{ money(current.fee) }}</div>
      </div>
      <el-form label-width="76px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="pass"><el-radio :value="1">通过</el-radio><el-radio :value="0">驳回</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="remark" type="textarea" :rows="2" placeholder="驳回时请填写原因" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { ENROLL_STATUS, ENROLL_TAG, money } from '../../utils/format'

const table = ref(null)
const visible = ref(false)
const saving = ref(false)
const pass = ref(1)
const remark = ref('')
const current = reactive({})

const columns = [
  { label: '报名号 / 时间', slot: 'no', minWidth: 190 },
  { label: '学员', prop: 'studentName', minWidth: 90 },
  { label: '课程', prop: 'courseName', minWidth: 170 },
  { label: '学费', slot: 'fee', minWidth: 110 },
  { label: '状态', slot: 'status', minWidth: 90 },
  { label: '审核时间', prop: 'auditTime', minWidth: 160 }
]
const filters = [
  { key: 'keyword', label: '报名号 / 学员姓名', type: 'input' },
  { key: 'status', label: '全部状态', type: 'select', options: ENROLL_STATUS.map((t, i) => ({ value: i, label: t })) }
]

function audit(row) {
  Object.keys(current).forEach((k) => delete current[k])
  Object.assign(current, row)
  pass.value = 1
  remark.value = ''
  visible.value = true
}

async function submit() {
  saving.value = true
  try {
    await api.org.auditEnroll(current.id, { pass: pass.value, remark: remark.value })
    ElMessage.success('审核完成')
    visible.value = false
    table.value.reload()
  } finally {
    saving.value = false
  }
}
</script>
