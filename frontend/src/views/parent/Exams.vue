<template>
  <div v-loading="loading">
    <div class="sec-title" style="margin-top: 4px">
      <h3>考级报名</h3>
      <el-select v-model="studentId" style="width: 200px" @change="load">
        <el-option v-for="s in children" :key="s.id" :label="s.name + '（' + s.sport + '）'" :value="s.id" />
      </el-select>
    </div>

    <div v-if="student.id" class="card">
      <div style="display: flex; align-items: center; gap: 16px; flex-wrap: wrap">
        <img :src="student.avatar" alt="孩子头像" style="width: 56px; height: 56px; border-radius: 12px; object-fit: cover" />
        <div>
          <div style="font-size: 17px; font-weight: 600">{{ student.name }}<span class="tag level" style="margin-left: 6px">{{ student.levelName }}</span></div>
          <div class="small muted">{{ student.sport }} · 累计 {{ student.totalHours }} 课时</div>
        </div>
        <div class="hint" style="margin: 0 0 0 auto; max-width: 560px">
          <span>ℹ</span>
          <div>报考需满足：<b>课时达到级别标准</b>、<b>逐级报考不能跳级</b>、<b>未通过需间隔 30 天</b>，报名后缴费成功才能参加评定。</div>
        </div>
      </div>
    </div>

    <div class="sec-title"><h3>可报名场次</h3><span class="small muted">仅显示本项目、报名中的场次</span></div>
    <div class="course-grid" :style="{ gridTemplateColumns: 'repeat(3, 1fr)' }">
      <div v-for="e in exams" :key="e.id" class="course-card">
        <div class="bd" style="padding-bottom: 10px">
          <h4>{{ e.levelText }}</h4>
          <div class="meta">{{ fmtDate(e.examDate) }} {{ e.startTime }} · {{ e.venue }}</div>
          <div class="meta">考官 {{ e.examinerName }} · 已报 {{ e.applied }}/{{ e.quota }} 人</div>
          <div class="meta">课时要求 {{ e.minHours }}，孩子已有 {{ e.myHours }}</div>
        </div>
        <div class="ft">
          <span v-if="!e.eligible" class="tag warn">{{ e.reason }}</span>
          <span v-else class="tag ok">符合报考条件</span>
          <el-button size="small" type="primary" :disabled="!e.eligible" @click="apply(e)">报名</el-button>
        </div>
      </div>
      <div v-if="!exams.length" class="small muted">当前没有可报名的考级场次，请留意公告。</div>
    </div>

    <div class="sec-title"><h3>我的报名</h3><span class="small muted">共 {{ applies.length }} 条</span></div>
    <div class="card">
      <el-table :data="applies" empty-text="还没有考级报名记录">
        <el-table-column prop="applyNo" label="报名号" min-width="170" />
        <el-table-column prop="examText" label="场次" min-width="230" show-overflow-tooltip />
        <el-table-column prop="venue" label="考点" min-width="150" show-overflow-tooltip />
        <el-table-column label="费用" width="110" align="right">
          <template #default="{ row }"><span class="mono">{{ money(row.fee) }}</span></template>
        </el-table-column>
        <el-table-column label="缴费状态" width="110">
          <template #default="{ row }">
            <span class="tag" :class="PAY_TAG[row.payStatus]">{{ PAY_STATUS[row.payStatus] }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评定状态" width="110">
          <template #default="{ row }">
            <span class="tag" :class="RESULT_TAG[row.resultStatus] || 'info'">{{ RESULT_STATUS[row.resultStatus] || '待考试' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="right">
          <template #default="{ row }">
            <el-button v-if="row.payStatus === 0" link type="primary" @click="pay(row)">在线缴费</el-button>
            <span v-else class="small muted">已缴费</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import { PAY_STATUS, PAY_TAG, RESULT_STATUS, RESULT_TAG, fmtDate, money } from '../../utils/format'

const loading = ref(false)
const children = ref([])
const studentId = ref(null)
const data = ref({})

const student = computed(() => data.value.student || {})
const exams = computed(() => data.value.exams || [])
const applies = computed(() => data.value.applies || [])

async function load() {
  if (!studentId.value) return
  loading.value = true
  try {
    data.value = await api.parent.exams(studentId.value)
  } finally {
    loading.value = false
  }
}

async function apply(e) {
  const ok = await ElMessageBox.confirm(
    '确认为 ' + student.value.name + ' 报名 ' + e.levelText + '（' + fmtDate(e.examDate) + '，费用 ' + money(e.fee) + '）？',
    '考级报名',
    { type: 'info' }
  )
    .then(() => true)
    .catch(() => false)
  if (!ok) return
  const res = await api.parent.apply({ examId: e.id, studentId: studentId.value })
  ElMessage.success('报名成功，报名号 ' + res.applyNo + '，请及时缴费')
  await load()
}

async function pay(row) {
  const ok = await ElMessageBox.confirm('确认支付 ' + money(row.fee) + ' 考级费？', '在线缴费', { type: 'warning' })
    .then(() => true)
    .catch(() => false)
  if (!ok) return
  await api.parent.pay(row.id)
  ElMessage.success('缴费成功，请按场次时间到场评定')
  await load()
}

onMounted(async () => {
  children.value = await api.parent.students()
  if (children.value.length) {
    studentId.value = children.value[0].id
    await load()
  }
})
</script>
