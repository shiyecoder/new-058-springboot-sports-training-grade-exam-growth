<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h2>考级评定</h2>
        <p class="sub">教练 / 考级评定 · 仅列出我已缴费的报名学员，成绩 ≥ 60 分自动通过并发证</p>
      </div>
      <div class="page-actions">
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <div v-for="e in exams" :key="e.id" class="card">
      <div class="card-head">
        <b>{{ e.levelText }} · {{ fmtDate(e.examDate) }} {{ e.startTime }}</b>
        <span>{{ e.venue }} · 考官 {{ e.examinerName }} · 我的学员 {{ e.myStudents }} 人</span>
      </div>
      <el-table :data="e.candidates" size="small" empty-text="本场次暂无我的学员报名">
        <el-table-column label="学员" min-width="160">
          <template #default="{ row }">
            <div class="cell-main">{{ row.studentName }}</div>
            <div class="cell-sub mono">{{ row.studentNo }}</div>
          </template>
        </el-table-column>
        <el-table-column label="当前级别" width="100">
          <template #default="{ row }">{{ LEVEL_CN[row.currentLevel] || '未定级' }}</template>
        </el-table-column>
        <el-table-column label="累计课时" width="96" align="right">
          <template #default="{ row }"><span class="mono">{{ row.totalHours }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="tag" :class="row.scored ? 'ok' : 'warn'">{{ row.scored ? '已评定' : '待评定' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openScore(e, row)">{{ row.scored ? '重新评定' : '录入成绩' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div v-if="!loading && !exams.length" class="card">
      <el-empty description="暂无可评定的考级场次" />
    </div>

    <el-dialog v-model="visible" title="录入评定成绩" width="520px">
      <div class="kv" style="margin-bottom: 14px">
        <div class="k">学员</div>
        <div>{{ target.studentName }}（{{ target.studentNo }}）</div>
        <div class="k">场次</div>
        <div>{{ exam.levelText }} · {{ fmtDate(exam.examDate) }}</div>
      </div>
      <el-form label-width="88px">
        <el-form-item label="评定得分">
          <el-input-number v-model="score" :min="0" :max="100" :step="1" />
          <span class="small muted" style="margin-left: 10px">≥ 60 分判定为通过</span>
        </el-form-item>
        <el-form-item label="评定结论">
          <span class="tag" :class="score >= 60 ? 'ok' : 'bad'">{{ score >= 60 ? '通过 · 自动发证' : '未通过 · 30 天后可重考' }}</span>
        </el-form-item>
        <el-form-item label="考官评语">
          <el-input v-model="comment" type="textarea" :rows="3" placeholder="例：运球绕杆流畅，投篮命中 8/10，动作规范" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">提交评定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { api } from '../../api'
import { LEVEL_CN, fmtDate } from '../../utils/format'

const loading = ref(false)
const saving = ref(false)
const exams = ref([])
const visible = ref(false)
const score = ref(80)
const comment = ref('')
const target = reactive({})
const exam = ref({})

async function load() {
  loading.value = true
  try {
    exams.value = await api.coach.scoringExams()
  } finally {
    loading.value = false
  }
}

function openScore(e, row) {
  exam.value = e
  Object.keys(target).forEach((k) => delete target[k])
  Object.assign(target, row)
  score.value = 80
  comment.value = ''
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.coach.score({ examId: exam.value.id, studentId: target.studentId, score: score.value, comment: comment.value })
    ElMessage.success('评定已提交')
    visible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
