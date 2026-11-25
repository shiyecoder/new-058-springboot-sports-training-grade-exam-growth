<template>
  <div>
    <div class="page-head"><div><h2>上课记录</h2><p class="sub">机构 / 上课记录 · 教练打卡实时累加课时</p></div></div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.courseLogs" :filters="filters" :ops-width="0">
      <template #date="{ row }"><div class="cell-main">{{ row.classDate }}</div><div class="cell-sub">{{ row.startTime }}</div></template>
      <template #hours="{ row }"><span class="mono">{{ row.hours }}</span></template>
      <template #comment="{ row }"><span class="small">{{ row.comment || '—' }}</span></template>
    </TablePage>
    <div class="hint"><b>数据来源</b>：每节课由教练在「上课打卡」提交，一个学员一条记录，家长端课时记录与成长档案同步更新。</div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { SPORTS } from '../../utils/format'

const table = ref(null)
const columns = [
  { label: '上课时间', slot: 'date', minWidth: 130 },
  { label: '学员', prop: 'studentName', minWidth: 90 },
  { label: '课程', prop: 'courseName', minWidth: 170 },
  { label: '项目', prop: 'sport', minWidth: 80 },
  { label: '课时', slot: 'hours', minWidth: 70 },
  { label: '技能点', prop: 'skills', minWidth: 180 },
  { label: '教练评语', slot: 'comment', minWidth: 240 },
  { label: '教练', prop: 'coachName', minWidth: 80 }
]
const filters = [
  { key: 'date', label: '上课日期', type: 'date' },
  { key: 'sport', label: '全部项目', type: 'select', options: SPORTS },
  { key: 'coachId', label: '全部教练', type: 'select', options: [] },
  { key: 'keyword', label: '学员姓名', type: 'input' }
]

onMounted(async () => {
  const coaches = await api.org.coachOptions()
  filters[2].options = coaches.map((c) => ({ value: c.id, label: c.name }))
})
</script>
