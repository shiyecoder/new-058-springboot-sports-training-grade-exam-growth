<template>
  <div>
    <div class="page-head">
      <div>
        <h2>上课打卡</h2>
        <p class="sub">教练 / 上课打卡 · 一次点名生成全班上课记录，课时自动累加到成长档案</p>
      </div>
      <div class="page-actions">
        <el-button :disabled="!rows.length" :loading="saving" type="primary" @click="submit">提交点名</el-button>
      </div>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-select v-model="courseId" placeholder="请选择要打卡的课程" style="width: 260px" @change="loadSheet">
          <el-option v-for="c in courses" :key="c.id" :label="c.name + '（' + c.sport + c.levelName + '）'" :value="c.id" />
        </el-select>
        <el-date-picker v-model="form.classDate" type="date" value-format="YYYY-MM-DD" placeholder="上课日期" style="width: 150px" />
        <el-input v-model="form.startTime" placeholder="18:30" style="width: 110px" />
        <el-input-number v-model="form.hours" :min="0.5" :max="8" :step="0.5" style="width: 118px" />
        <el-input v-model="form.skills" placeholder="本节技能点，例：原地运球 / 双手胸前传球" style="width: 300px" />
        <div class="spacer"></div>
        <el-button :icon="Check" @click="allPresent">全部出勤</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" stripe empty-text="请选择课程后开始点名">
        <el-table-column label="学员" min-width="180">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 10px">
              <img :src="row.avatar || FALLBACK" alt="学员" style="width: 32px; height: 32px; border-radius: 8px; object-fit: cover" />
              <div>
                <div class="cell-main">{{ row.name }}</div>
                <div class="cell-sub mono">{{ row.studentNo }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="级别" width="92">
          <template #default="{ row }"><span class="tag level">{{ row.levelName }}</span></template>
        </el-table-column>
        <el-table-column label="累计课时" width="96" align="right">
          <template #default="{ row }"><span class="mono">{{ row.totalHours }}</span></template>
        </el-table-column>
        <el-table-column label="本周已上" width="96" align="right">
          <template #default="{ row }"><span class="mono">{{ row.weekCount }} 节</span></template>
        </el-table-column>
        <el-table-column label="出勤" width="88" align="center">
          <template #default="{ row }"><el-switch v-model="row.present" /></template>
        </el-table-column>
        <el-table-column label="课堂评语" min-width="320">
          <template #default="{ row }">
            <el-input v-model="row.comment" :disabled="!row.present" placeholder="例：投篮手型稳定，左手运球需加强" size="small" />
          </template>
        </el-table-column>
      </el-table>

      <div class="hint">
        <span>ℹ</span>
        <div>
          本次将写入 <b>{{ presentCount }}</b> 条上课记录，每人累加 <b>{{ form.hours }}</b> 课时；
          评语会同步到家长端成长档案的技能雷达，请尽量带上技能点关键词（运球 / 投篮 / 步法 / 对抗等）。
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { api } from '../../api'
import { LEVEL_CN } from '../../utils/format'

const FALLBACK = '/uploads/seed/growth/01.jpg'
const courses = ref([])
const courseId = ref(null)
const rows = ref([])
const loading = ref(false)
const saving = ref(false)

const today = new Date()
const pad = (n) => (n < 10 ? '0' + n : '' + n)
const form = reactive({
  classDate: `${today.getFullYear()}-${pad(today.getMonth() + 1)}-${pad(today.getDate())}`,
  startTime: '18:30',
  hours: 2,
  skills: ''
})

const presentCount = computed(() => rows.value.filter((r) => r.present).length)

async function loadSheet() {
  if (!courseId.value) return
  loading.value = true
  try {
    const data = await api.coach.checkinSheet(courseId.value)
    const course = data.course || {}
    const lvText = course.levelNo ? LEVEL_CN[course.levelNo] || '' : ''
    form.skills = form.skills || (course.sport || '') + lvText + '常规训练'
    rows.value = (data.students || []).map((s) => ({ ...s, present: true, comment: '' }))
  } finally {
    loading.value = false
  }
}

function allPresent() {
  rows.value.forEach((r) => (r.present = true))
}

async function submit() {
  const items = rows.value
    .filter((r) => r.present)
    .map((r) => ({ studentId: r.id, present: true, comment: r.comment }))
  if (!items.length) {
    ElMessage.warning('请至少勾选一名出勤学员')
    return
  }
  saving.value = true
  try {
    const data = await api.coach.submitLogs({ courseId: courseId.value, ...form, items })
    ElMessage.success(`已保存 ${data.saved} 条上课记录`)
    rows.value.forEach((r) => (r.comment = ''))
    await loadSheet()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  const dash = await api.coach.dashboard()
  courses.value = dash.courses || []
  if (courses.value.length) {
    courseId.value = courses.value[0].id
    await loadSheet()
  }
})
</script>
