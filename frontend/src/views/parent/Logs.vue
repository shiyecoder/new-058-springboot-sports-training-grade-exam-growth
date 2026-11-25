<template>
  <div>
    <div class="sec-title" style="margin-top: 4px">
      <h3>课时记录</h3>
      <el-select v-model="studentId" style="width: 200px" @change="reload">
        <el-option v-for="s in children" :key="s.id" :label="s.name + '（' + s.sport + '）'" :value="s.id" />
      </el-select>
    </div>

    <TablePage ref="table" :columns="columns" :fetch="fetchLogs" :params="{ studentId }">
      <template #date="{ row }">
        <div class="cell-main mono">{{ fmtDate(row.classDate) }}</div>
        <div class="cell-sub">{{ row.startTime || '—' }}</div>
      </template>
      <template #hours="{ row }"><span class="mono">{{ row.hours }}</span></template>
      <template #comment="{ row }">
        <span :class="{ muted: !row.comment }">{{ row.comment || '教练未填写评语' }}</span>
      </template>
    </TablePage>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { fmtDate } from '../../utils/format'

const table = ref(null)
const children = ref([])
const studentId = ref(null)

const columns = [
  { label: '上课日期', slot: 'date', minWidth: 120 },
  { label: '课程', prop: 'courseName', minWidth: 190 },
  { label: '教练', prop: 'coachName', minWidth: 90 },
  { label: '课时', slot: 'hours', minWidth: 76, align: 'right' },
  { label: '技能点', prop: 'skills', minWidth: 190 },
  { label: '教练评语', slot: 'comment', minWidth: 240 }
]

const fetchLogs = (p) => api.parent.logs(p)

function reload() {
  if (table.value) table.value.reload(1)
}

onMounted(async () => {
  children.value = await api.parent.students()
  if (children.value.length) {
    studentId.value = children.value[0].id
    reload()
  }
})
</script>
