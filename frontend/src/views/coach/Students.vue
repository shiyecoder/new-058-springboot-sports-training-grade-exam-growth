<template>
  <div>
    <div class="page-head">
      <div>
        <h2>我的学员</h2>
        <p class="sub">教练 / 我的学员 · 只展示分配到我名下的在训学员</p>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="router.push('/coach/checkin')">上课打卡</el-button>
      </div>
    </div>

    <TablePage ref="table" :columns="columns" :fetch="api.coach.students" :filters="filters">
      <template #name="{ row }">
        <div style="display: flex; align-items: center; gap: 10px">
          <img :src="row.avatar || FALLBACK" alt="学员" style="width: 34px; height: 34px; border-radius: 8px; object-fit: cover" />
          <div>
            <div class="cell-main">{{ row.name }}</div>
            <div class="cell-sub mono">{{ row.studentNo }}</div>
          </div>
        </div>
      </template>
      <template #gender="{ row }">{{ row.gender || '—' }} · {{ row.age }} 岁</template>
      <template #level="{ row }"><span class="tag level">{{ row.levelName }}</span></template>
      <template #hours="{ row }"><span class="mono">{{ row.totalHours }}</span></template>
    </TablePage>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { LEVEL_CN, SPORTS } from '../../utils/format'

const router = useRouter()
const table = ref(null)
const FALLBACK = '/uploads/seed/growth/01.jpg'

const columns = [
  { label: '学员', slot: 'name', minWidth: 170 },
  { label: '性别 / 年龄', slot: 'gender', minWidth: 110 },
  { label: '项目', prop: 'sport', minWidth: 80 },
  { label: '当前级别', slot: 'level', minWidth: 90 },
  { label: '累计课时', slot: 'hours', minWidth: 90 },
  { label: '所在课程', prop: 'courseName', minWidth: 190 }
]

const filters = [
  { key: 'keyword', label: '姓名 / 学员编号', type: 'input' },
  { key: 'sport', label: '全部项目', type: 'select', options: SPORTS },
  { key: 'levelNo', label: '全部级别', type: 'select', options: [0, 1, 2, 3, 4].map((n) => ({ value: n, label: LEVEL_CN[n] })) }
]
</script>
