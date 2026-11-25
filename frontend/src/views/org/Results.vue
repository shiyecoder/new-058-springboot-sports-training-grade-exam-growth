<template>
  <div>
    <div class="page-head">
      <div><h2>成绩录入</h2><p class="sub">机构 / 成绩录入 · 60 分及以上判定通过，通过后自动生成证书</p></div>
      <div class="page-actions">
        <el-select v-model="examId" placeholder="选择场次" style="width: 240px" @change="loadPending">
          <el-option v-for="e in exams" :key="e.id" :label="e.levelText + ' · ' + e.examDate" :value="e.id" />
        </el-select>
      </div>
    </div>

    <div class="card" style="margin-bottom: 14px">
      <div class="card-head"><b>待评定名单</b><span>已缴费且未出成绩</span></div>
      <el-table :data="pending" size="small" empty-text="该场次暂无待评定学员">
        <el-table-column prop="studentName" label="学员" min-width="100" />
        <el-table-column prop="studentNo" label="学员编号" min-width="140" />
        <el-table-column label="当前级别" width="100">
          <template #default="{ row }">{{ LEVEL_CN[row.currentLevel] || '未定级' }}</template>
        </el-table-column>
        <el-table-column prop="totalHours" label="累计课时" width="100" />
        <el-table-column label="操作" width="100" align="right">
          <template #default="{ row }"><el-button link type="primary" @click="openScore(row)">录入成绩</el-button></template>
        </el-table-column>
      </el-table>
    </div>

    <TablePage ref="table" :columns="columns" :fetch="api.org.results" :filters="filters">
      <template #student="{ row }"><div class="cell-main">{{ row.studentName }}</div><div class="cell-sub">{{ row.levelText }} · {{ row.examDate }}</div></template>
      <template #score="{ row }"><span class="mono">{{ row.score }}</span></template>
      <template #passed="{ row }">
        <span class="tag" :class="row.passed === 1 ? 'ok' : row.passed === 0 ? 'bad' : 'warn'">
          {{ row.passed === 1 ? '通过' : row.passed === 0 ? '未通过' : '待评定' }}
        </span>
      </template>
      <template #cert="{ row }">
        <span v-if="row.certNo" class="mono small">{{ row.certNo }}</span>
        <span v-else class="tag info">未发证</span>
      </template>
      <template #ops="{ row }">
        <el-button v-if="row.passed === 1 && !row.certUrl" link type="primary" @click="issue(row)">补发证书</el-button>
        <a v-else-if="row.certUrl" :href="row.certUrl" target="_blank" class="el-button el-button--primary is-link">下载</a>
      </template>
    </TablePage>

    <el-dialog v-model="visible" title="录入考级成绩" width="460px">
      <el-form label-width="88px">
        <el-form-item label="学员"><el-input :model-value="current.studentName" disabled /></el-form-item>
        <el-form-item label="得分">
          <el-input-number v-model="score" :min="0" :max="100" :step="0.5" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="判定">
          <el-tag :type="score >= 60 ? 'success' : 'danger'">{{ score >= 60 ? '通过' : '未通过' }}</el-tag>
          <span class="small muted" style="margin-left: 10px">60 分及以上判定通过</span>
        </el-form-item>
        <el-form-item label="评定说明"><el-input v-model="comment" type="textarea" :rows="2" placeholder="技能达标情况、待改进项" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { LEVEL_CN } from '../../utils/format'

const route = useRoute()
const table = ref(null)
const exams = ref([])
const examId = ref(null)
const pending = ref([])
const visible = ref(false)
const saving = ref(false)
const score = ref(80)
const comment = ref('')
const current = reactive({})

const columns = [
  { label: '学员 / 场次', slot: 'student', minWidth: 180 },
  { label: '得分', slot: 'score', minWidth: 80 },
  { label: '判定', slot: 'passed', minWidth: 90 },
  { label: '证书编号', slot: 'cert', minWidth: 140 },
  { label: '评定时间', prop: 'scoreTime', minWidth: 160 }
]
const filters = [
  { key: 'examId', label: '全部场次', type: 'select', options: [] },
  { key: 'passed', label: '全部结果', type: 'select', options: [{ value: 1, label: '通过' }, { value: 0, label: '未通过' }] },
  { key: 'keyword', label: '学员姓名 / 证书编号', type: 'input' }
]

async function loadPending() {
  if (!examId.value) {
    pending.value = []
    return
  }
  pending.value = await api.org.scoringList(examId.value)
}

function openScore(row) {
  Object.keys(current).forEach((k) => delete current[k])
  Object.assign(current, row, { examId: examId.value })
  score.value = 80
  comment.value = ''
  visible.value = true
}

async function submit() {
  saving.value = true
  try {
    const r = await api.org.score({ examId: examId.value, studentId: current.studentId, score: score.value, comment: comment.value })
    ElMessage.success(r.certNo ? '已录入，证书编号 ' + r.certNo : '已录入，判定未通过')
    visible.value = false
    await loadPending()
    table.value.reload()
  } finally {
    saving.value = false
  }
}

async function issue(row) {
  const r = await api.org.issueCert(row.id)
  ElMessage.success('已生成证书 ' + r.certNo)
  table.value.reload()
}

onMounted(async () => {
  exams.value = await api.org.examOptions()
  filters[0].options = exams.value.map((e) => ({ value: e.id, label: e.levelText + ' · ' + e.examDate }))
  const qExam = Number(route.query.examId)
  if (qExam) {
    examId.value = qExam
    await loadPending()
    return
  }
  // 默认落到「有已缴费待评定考生」的最近一场，避免首屏出现空表
  const sorted = [...exams.value].sort((a, b) => String(b.examDate).localeCompare(String(a.examDate)))
  for (const e of sorted.slice(0, 8)) {
    const rows = await api.org.scoringList(e.id)
    if (rows && rows.length) {
      examId.value = e.id
      pending.value = rows
      return
    }
  }
  if (sorted.length) {
    examId.value = sorted[0].id
    await loadPending()
  }
})
</script>
