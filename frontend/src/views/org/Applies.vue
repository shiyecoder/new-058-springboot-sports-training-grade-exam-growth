<template>
  <div>
    <div class="page-head"><div><h2>考级报名</h2><p class="sub">机构 / 考级报名 · 查看报考校验结果与缴费状态</p></div></div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.applies" :filters="filters">
      <template #no="{ row }"><div class="cell-main mono">{{ row.applyNo }}</div><div class="cell-sub">{{ row.createTime }}</div></template>
      <template #student="{ row }"><div class="cell-main">{{ row.studentName }}</div><div class="cell-sub mono">{{ row.studentNo }}</div></template>
      <template #fee="{ row }"><span class="mono">{{ money(row.fee) }}</span></template>
      <template #pay="{ row }"><span class="tag" :class="PAY_TAG[row.payStatus]">{{ PAY_STATUS[row.payStatus] }}</span></template>
      <template #result="{ row }"><span class="tag" :class="RESULT_TAG[row.resultStatus]">{{ RESULT_STATUS[row.resultStatus] }}</span></template>
      <template #ops="{ row }">
        <el-button v-if="row.payStatus === 0" link type="primary" @click="pay(row)">确认缴费</el-button>
        <span v-else class="small muted">{{ row.payTime }}</span>
      </template>
    </TablePage>
    <div class="hint"><b>报名校验</b>：课时达标 + 逐级报考 + 距上次未通过满 30 天，三条同时满足才能提交报名；缴费后进入待考名单。</div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { PAY_STATUS, PAY_TAG, RESULT_STATUS, RESULT_TAG, money } from '../../utils/format'

const table = ref(null)
const columns = [
  { label: '报名号 / 时间', slot: 'no', minWidth: 190 },
  { label: '学员', slot: 'student', minWidth: 140 },
  { label: '场次', prop: 'examText', minWidth: 180 },
  { label: '费用', slot: 'fee', minWidth: 100 },
  { label: '缴费', slot: 'pay', minWidth: 90 },
  { label: '考试结果', slot: 'result', minWidth: 100 }
]
const filters = [
  { key: 'examId', label: '全部场次', type: 'select', options: [] },
  { key: 'payStatus', label: '全部缴费状态', type: 'select', options: PAY_STATUS.map((t, i) => ({ value: i, label: t })) },
  { key: 'keyword', label: '报名号 / 学员姓名', type: 'input' }
]

async function pay(row) {
  if (!(await confirmBox(`确认「${row.studentName}」已缴纳考级费用 ${money(row.fee)}？`, '确认缴费'))) return
  await api.org.confirmPay(row.id)
  ElMessage.success('已确认缴费')
  table.value.reload()
}

onMounted(async () => {
  const exams = await api.org.examOptions()
  filters[0].options = exams.map((e) => ({ value: e.id, label: e.levelText + ' · ' + e.examDate }))
})
</script>
