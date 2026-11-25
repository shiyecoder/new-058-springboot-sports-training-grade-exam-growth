<template>
  <div v-loading="loading">
    <div class="sec-title" style="margin-top: 4px">
      <h3>成长档案</h3>
      <el-select v-model="studentId" style="width: 200px" @change="load">
        <el-option v-for="s in children" :key="s.id" :label="s.name + '（' + s.sport + '）'" :value="s.id" />
      </el-select>
    </div>

    <div v-if="student.id" class="card">
      <div style="display: flex; gap: 18px; align-items: center; flex-wrap: wrap">
        <img :src="student.avatar" alt="孩子头像" style="width: 78px; height: 78px; border-radius: 14px; object-fit: cover" />
        <div style="min-width: 180px">
          <div style="font-size: 19px; font-weight: 700">
            {{ student.name }}
            <span class="tag level" style="margin-left: 6px">{{ student.levelName }}</span>
          </div>
          <div class="small muted" style="margin-top: 3px">{{ student.studentNo }} · {{ student.sport }} · {{ student.age }} 岁</div>
          <div class="small muted">教练 {{ student.coachName }} · {{ student.courseName }}</div>
        </div>
        <div style="display: flex; gap: 30px; margin-left: auto">
          <div>
            <div class="mono" style="font-size: 22px; font-weight: 700">{{ student.totalHours }}</div>
            <div class="small muted">累计课时</div>
          </div>
          <div>
            <div class="mono" style="font-size: 22px; font-weight: 700">{{ certs.length }}</div>
            <div class="small muted">已获证书</div>
          </div>
          <div style="min-width: 180px">
            <div class="small muted" style="margin-bottom: 4px">
              {{ nextLevel ? '距' + (LEVEL_CN[nextLevel.levelNo] || nextLevel.name) + '报考还差 ' + nextNeed + ' 课时' : '已达最高级别' }}
            </div>
            <el-progress
              :percentage="progress"
              :stroke-width="8"
              :color="progress >= 100 ? '#2f8f6b' : '#ef7c34'"
              :show-text="false"
            />
          </div>
        </div>
      </div>
    </div>

    <div class="chart-grid" :style="{ gridTemplateColumns: '1.4fr 1fr', marginTop: '14px' }">
      <div class="card">
        <div class="card-head"><b>课时累积曲线</b><span>近 6 个月累计值</span></div>
        <ChartBox :option="hourOption" height="240px" />
      </div>
      <div class="card">
        <div class="card-head"><b>技能六维评估</b><span>依据教练评语关键词</span></div>
        <ChartBox v-if="hasRadar" :option="radarOption" height="240px" />
        <el-empty v-else description="暂无足够的评语数据" :image-size="72" />
      </div>
    </div>

    <div class="sec-title"><h3>证书墙</h3><span class="small muted">共 {{ certs.length }} 张 · 均可在线验真</span></div>
    <div class="course-grid" :style="{ gridTemplateColumns: 'repeat(4, 1fr)' }">
      <div v-for="c in certs" :key="c.certNo" class="card" style="padding: 14px">
        <div class="tag brand">{{ c.levelText }}</div>
        <div class="mono" style="font-size: 15px; font-weight: 700; margin: 8px 0 2px">{{ c.certNo }}</div>
        <div class="small muted">评定得分 {{ c.score }} · {{ fmtDate(c.issueDate) }}</div>
        <el-button link type="primary" style="margin-top: 8px" @click="openCert(c)">查看证书</el-button>
      </div>
      <div v-if="!certs.length" class="small muted">还没有证书，通过考级后自动发放。</div>
    </div>

    <div class="sec-title"><h3>训练相册</h3><span class="small muted">共 {{ photos.length }} 张</span></div>
    <div class="course-grid" :style="{ gridTemplateColumns: 'repeat(4, 1fr)' }">
      <div v-for="p in photos" :key="p.id" class="course-card">
        <div class="course-cover">
          <img :src="p.url" alt="训练照片" />
        </div>
        <div class="ft">
          <span>{{ p.title || '训练瞬间' }}</span>
          <span class="mono">{{ fmtDate(p.shootDate) }}</span>
        </div>
      </div>
    </div>

    <div class="sec-title"><h3>最近上课记录</h3><span class="small muted">最新 20 条</span></div>
    <div class="card">
      <el-table :data="logs" size="small">
        <el-table-column label="日期" width="110">
          <template #default="{ row }">{{ fmtDate(row.classDate) }}</template>
        </el-table-column>
        <el-table-column prop="courseName" label="课程" min-width="180" show-overflow-tooltip />
        <el-table-column prop="coachName" label="教练" width="90" />
        <el-table-column prop="hours" label="课时" width="70" align="right" />
        <el-table-column prop="skills" label="技能点" min-width="180" show-overflow-tooltip />
        <el-table-column prop="comment" label="教练评语" min-width="240" show-overflow-tooltip />
      </el-table>
    </div>

    <el-dialog v-model="certVisible" title="电子证书" width="660px">
      <div v-if="cert.certUrl">
        <iframe :src="cert.certUrl" title="电子证书" style="width: 100%; height: 430px; border: 1px solid var(--border); border-radius: 8px"></iframe>
        <div class="hint">
          <span>ℹ</span>
          <div>证书编号 <b>{{ cert.certNo }}</b> 可在考级机构官网输入编号验真，PDF 版可到店打印。</div>
        </div>
      </div>
      <el-empty v-else description="该证书暂未生成文件" :image-size="80" />
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { api } from '../../api'
import ChartBox from '../../components/ChartBox.vue'
import { LEVEL_CN, fmtDate } from '../../utils/format'

const loading = ref(false)
const children = ref([])
const studentId = ref(null)
const data = ref({})
const certVisible = ref(false)
const cert = ref({})

const student = computed(() => data.value.student || {})
const certs = computed(() => data.value.certs || [])
const photos = computed(() => data.value.photos || [])
const logs = computed(() => data.value.logs || [])
const nextLevel = computed(() => data.value.nextLevel)
const nextNeed = computed(() => data.value.nextNeed || 0)
// 雷达图必须有指标才能初始化，数据未就绪时先不挂载，避免 ECharts 空 indicator 报错
const hasRadar = computed(() => Object.keys(data.value.radar || {}).length >= 3)

const progress = computed(() => {
  const lv = nextLevel.value
  if (!lv || !lv.minHours) return 100
  const total = student.value.totalHours || 0
  return Math.min(100, Math.round((total / lv.minHours) * 100))
})

const hourOption = computed(() => ({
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
      data: data.value.hourSeries || [],
      areaStyle: { opacity: 0.16 },
      lineStyle: { width: 2.4 },
      label: { show: true, position: 'top', color: '#4d635c', fontSize: 11 }
    }
  ]
}))

const radarOption = computed(() => {
  const r = data.value.radar || {}
  const keys = Object.keys(r)
  return {
    tooltip: {},
    radar: {
      indicator: keys.map((k) => ({ name: k, max: 100 })),
      radius: '66%',
      center: ['50%', '52%'],
      axisName: { color: '#4d635c', fontSize: 12 },
      splitLine: { lineStyle: { color: '#e2e5e3' } },
      splitArea: { areaStyle: { color: ['#ffffff', '#faf9f5'] } },
      axisLine: { lineStyle: { color: '#e2e5e3' } }
    },
    series: [
      {
        type: 'radar',
        symbolSize: 5,
        areaStyle: { opacity: 0.22 },
        lineStyle: { width: 2 },
        data: [{ value: keys.map((k) => r[k]), name: '技能评估' }]
      }
    ]
  }
})

function openCert(c) {
  cert.value = c
  certVisible.value = true
}

async function load() {
  if (!studentId.value) return
  loading.value = true
  try {
    data.value = await api.parent.growth(studentId.value)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  children.value = await api.parent.students()
  if (children.value.length) {
    studentId.value = children.value[0].id
    await load()
  }
})
</script>
