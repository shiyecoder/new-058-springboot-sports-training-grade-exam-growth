<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>运营总览</h2>
        <p class="sub">机构 / 运营总览 · 数据实时统计</p>
      </div>
      <div class="page-actions">
        <el-button @click="load">刷新</el-button>
        <el-button type="primary" @click="router.push('/org/courses')">新增课程</el-button>
      </div>
    </div>

    <div class="stat-grid" style="grid-template-columns: repeat(6, 1fr)">
      <div class="stat"><div class="lb">在读学员</div><div class="vl">{{ s.studentCount ?? 0 }}<i>人</i></div><div class="ht">三馆合计</div></div>
      <div class="stat green"><div class="lb">本月课时</div><div class="vl">{{ s.monthHours ?? 0 }}<i>课时</i></div><div class="ht">按上课记录汇总</div></div>
      <div class="stat gold"><div class="lb">待审报名</div><div class="vl">{{ s.pendingEnrolls ?? 0 }}<i>条</i></div><div class="ht">课程报名待处理</div></div>
      <div class="stat acc"><div class="lb">本月考级</div><div class="vl">{{ s.monthExams ?? 0 }}<i>场</i></div><div class="ht">含报名中与已结束</div></div>
      <div class="stat"><div class="lb">待发证书</div><div class="vl">{{ s.pendingCerts ?? 0 }}<i>张</i></div><div class="ht">已通过未生成文件</div></div>
      <div class="stat green"><div class="lb">课时达标待考</div><div class="vl">{{ s.hourReady ?? 0 }}<i>人</i></div><div class="ht">可报名下一级别</div></div>
    </div>

    <div class="chart-grid" style="grid-template-columns: repeat(3, 1fr)">
      <div class="card"><div class="card-head"><b>近 6 个月课时</b><span>单位课时</span></div><ChartBox :option="hoursOpt" height="176px" /></div>
      <div class="card"><div class="card-head"><b>项目学员占比</b><span>篮球 / 游泳 / 跆拳道</span></div><ChartBox :option="sportOpt" height="176px" /></div>
      <div class="card"><div class="card-head"><b>考级通过率</b><span>近 6 场</span></div><ChartBox :option="rateOpt" height="176px" /></div>
      <div class="card"><div class="card-head"><b>各场馆在读人数</b><span>按课程场馆归集</span></div><ChartBox :option="venueOpt" height="176px" /></div>
      <div class="card"><div class="card-head"><b>课时达标进度</b><span>距下一级别最低课时</span></div>
        <div v-for="p in progress" :key="p.name" style="display: flex; align-items: center; gap: 10px; margin-bottom: 10px; font-size: 13px">
          <span style="width: 66px; color: #4d635c">{{ p.name }}</span>
          <el-progress :percentage="p.percent" :show-text="false" :stroke-width="8" :color="p.percent >= 100 ? '#2f8f6b' : '#15564a'" style="flex: 1" />
          <span class="mono small muted" style="width: 56px; text-align: right">{{ p.hours }}/{{ p.need }}</span>
        </div>
        <div v-if="!progress.length" class="muted small">暂无数据</div>
      </div>
      <div class="card"><div class="card-head"><b>教练带训量</b><span>近 30 天课时</span></div><ChartBox :option="coachOpt" height="176px" /></div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../../api'
import ChartBox from '../../components/ChartBox.vue'

const router = useRouter()
const s = ref({})
const months = ref([])
const hoursTrend = ref([])
const sportShare = ref([])
const rateLabels = ref([])
const passRates = ref([])
const venueShare = ref([])
const progress = ref([])
const coachHours = ref([])

async function load() {
  const d = await api.org.dashboard()
  s.value = d.stats || {}
  months.value = d.months || []
  hoursTrend.value = d.hoursTrend || []
  sportShare.value = d.sportShare || []
  rateLabels.value = d.rateLabels || []
  passRates.value = d.passRates || []
  venueShare.value = d.venueShare || []
  progress.value = d.progress || []
  coachHours.value = d.coachHours || []
}

const hoursOpt = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: months.value, axisLine: { lineStyle: { color: '#e3e1d8' } }, axisTick: { show: false } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0efe9' } } },
  series: [{
    type: 'line', smooth: true, symbolSize: 6, data: hoursTrend.value,
    itemStyle: { color: '#15564a' }, lineStyle: { width: 2.2 },
    areaStyle: { color: 'rgba(21,86,74,.12)' }
  }]
}))

const sportOpt = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, textStyle: { fontSize: 11 } },
  series: [{
    type: 'pie', radius: ['48%', '72%'], center: ['50%', '44%'], avoidLabelOverlap: true,
    label: { show: false }, labelLine: { show: false },
    data: sportShare.value
  }]
}))

const rateOpt = computed(() => ({
  tooltip: { trigger: 'axis', valueFormatter: (v) => v + '%' },
  xAxis: { type: 'category', data: rateLabels.value, axisTick: { show: false }, axisLine: { lineStyle: { color: '#e3e1d8' } } },
  yAxis: { type: 'value', max: 100, splitLine: { lineStyle: { color: '#f0efe9' } } },
  series: [{ type: 'bar', barWidth: 20, data: passRates.value, itemStyle: { color: '#ef7c34', borderRadius: [4, 4, 0, 0] } }]
}))

const venueOpt = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: venueShare.value.map((v) => v.name), axisTick: { show: false }, axisLine: { lineStyle: { color: '#e3e1d8' } } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0efe9' } } },
  series: [{ type: 'bar', barWidth: 26, data: venueShare.value.map((v) => v.value), itemStyle: { color: '#2f8f6b', borderRadius: [4, 4, 0, 0] } }]
}))

const coachOpt = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: coachHours.value.map((v) => v.name), axisTick: { show: false }, axisLine: { lineStyle: { color: '#e3e1d8' } } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0efe9' } } },
  series: [{ type: 'bar', barWidth: 20, data: coachHours.value.map((v) => v.hours), itemStyle: { color: '#c39434', borderRadius: [4, 4, 0, 0] } }]
}))

onMounted(load)
</script>
