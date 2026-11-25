<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h2>工作台</h2>
        <p class="sub">教练 / 工作台 · 我的学员、课时与考级评定一览</p>
      </div>
      <div class="page-actions">
        <el-button @click="router.push('/coach/scoring')">考级评定</el-button>
        <el-button type="primary" @click="router.push('/coach/checkin')">上课打卡</el-button>
      </div>
    </div>

    <div class="stat-grid" :style="{ gridTemplateColumns: 'repeat(6, 1fr)' }">
      <div class="stat">
        <div class="lb">我的学员</div>
        <div class="vl">{{ stats.studentCount || 0 }}<i>人</i></div>
        <div class="ht">在训学员总数</div>
      </div>
      <div class="stat acc">
        <div class="lb">我的课程</div>
        <div class="vl">{{ stats.courseCount || 0 }}<i>门</i></div>
        <div class="ht">当前带训课程</div>
      </div>
      <div class="stat gold">
        <div class="lb">本月课时</div>
        <div class="vl">{{ stats.monthHours || 0 }}<i>节</i></div>
        <div class="ht">本月已完成</div>
      </div>
      <div class="stat">
        <div class="lb">待填评语</div>
        <div class="vl">{{ stats.pendingComments || 0 }}<i>条</i></div>
        <div class="ht">近 7 天未填</div>
      </div>
      <div class="stat green">
        <div class="lb">待评定</div>
        <div class="vl">{{ stats.pendingScores || 0 }}<i>人</i></div>
        <div class="ht">已缴费待出成绩</div>
      </div>
      <div class="stat">
        <div class="lb">考级通过率</div>
        <div class="vl">{{ stats.passRate || 0 }}<i>%</i></div>
        <div class="ht">历史累计</div>
      </div>
    </div>

    <div class="chart-grid" :style="{ gridTemplateColumns: '1.5fr 1fr' }">
      <div class="card">
        <div class="card-head"><b>近 6 个月课时走势</b><span>单位：课时</span></div>
        <ChartBox :option="hoursOption" height="248px" />
      </div>
      <div class="card">
        <div class="card-head"><b>学员级别分布</b><span>单位：人</span></div>
        <ChartBox :option="levelOption" height="248px" />
      </div>
    </div>

    <div class="chart-grid" :style="{ gridTemplateColumns: '1fr 1.5fr', marginTop: '14px' }">
      <div class="card">
        <div class="card-head"><b>近 6 场考级通过率</b><span>我的学员</span></div>
        <ChartBox :option="passOption" height="228px" />
      </div>
      <div class="card">
        <div class="card-head"><b>我带的课程</b><span>共 {{ courses.length }} 门</span></div>
        <el-table :data="courses" size="small" max-height="228" empty-text="尚未分配课程">
          <el-table-column label="课程" min-width="180">
            <template #default="{ row }">
              <div class="cell-main">{{ row.name }}</div>
              <div class="cell-sub">{{ row.sport }} · {{ row.levelName }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="venue" label="场地" min-width="120" show-overflow-tooltip />
          <el-table-column label="课时" width="96">
            <template #default="{ row }"><span class="mono">{{ row.weeks }} 周 × {{ row.hoursPerWeek }}</span></template>
          </el-table-column>
          <el-table-column label="学员" width="70" align="right">
            <template #default="{ row }"><span class="mono">{{ row.studentCount }}</span></template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../../api'
import ChartBox from '../../components/ChartBox.vue'

const router = useRouter()
const loading = ref(false)
const data = ref({})

const stats = computed(() => data.value.stats || {})
const courses = computed(() => data.value.courses || [])

const hoursOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: data.value.months || [],
    axisLine: { lineStyle: { color: '#e2e5e3' } },
    axisLabel: { color: '#6b8079' }
  },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#eef0ee' } }, axisLabel: { color: '#6b8079' } },
  series: [
    {
      type: 'line',
      smooth: true,
      symbolSize: 7,
      data: data.value.hoursTrend || [],
      areaStyle: { opacity: 0.14 },
      lineStyle: { width: 2.4 },
      label: { show: true, position: 'top', color: '#4d635c', fontSize: 11 }
    }
  ]
}))

const levelOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}：{c} 人（{d}%）' },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 12 } },
  series: [
    {
      type: 'pie',
      radius: ['48%', '70%'],
      center: ['50%', '44%'],
      avoidLabelOverlap: true,
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{c} 人', fontSize: 11, color: '#4d635c' },
      data: data.value.levelShare || []
    }
  ]
}))

const passOption = computed(() => ({
  tooltip: { trigger: 'axis', formatter: '{b}<br/>通过率 {c}%' },
  grid: { left: 6, right: 12, top: 26, bottom: 2, containLabel: true },
  xAxis: {
    type: 'category',
    data: data.value.rateLabels || [],
    axisLine: { lineStyle: { color: '#e2e5e3' } },
    axisLabel: { color: '#6b8079' }
  },
  yAxis: { type: 'value', max: 100, splitLine: { lineStyle: { color: '#eef0ee' } }, axisLabel: { color: '#6b8079', formatter: '{value}%' } },
  series: [
    {
      type: 'bar',
      barWidth: 18,
      itemStyle: { borderRadius: [6, 6, 0, 0] },
      label: { show: true, position: 'top', formatter: '{c}%', fontSize: 11, color: '#4d635c' },
      data: data.value.passRates || []
    }
  ]
}))

onMounted(async () => {
  loading.value = true
  try {
    data.value = await api.coach.dashboard()
  } finally {
    loading.value = false
  }
})
</script>
