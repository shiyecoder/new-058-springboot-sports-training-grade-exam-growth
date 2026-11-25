<template>
  <div v-loading="loading">
    <div class="sec-title" style="margin-top: 4px">
      <h3>成绩证书</h3>
      <el-select v-model="studentId" style="width: 200px" @change="load">
        <el-option v-for="s in children" :key="s.id" :label="s.name + '（' + s.sport + '）'" :value="s.id" />
      </el-select>
    </div>

    <div class="kpi-4">
      <div class="stat"><div class="lb">参加场次</div><div class="vl">{{ results.length }}<i>场</i></div><div class="ht">已出成绩的考级</div></div>
      <div class="stat green"><div class="lb">通过场次</div><div class="vl">{{ passCount }}<i>场</i></div><div class="ht">≥ 60 分判定通过</div></div>
      <div class="stat acc"><div class="lb">获得证书</div><div class="vl">{{ certs.length }}<i>张</i></div><div class="ht">通过后自动发放</div></div>
      <div class="stat gold"><div class="lb">最高得分</div><div class="vl">{{ maxScore }}<i>分</i></div><div class="ht">历史最好成绩</div></div>
    </div>

    <div class="sec-title"><h3>考级成绩</h3><span class="small muted">教练评定后实时同步</span></div>
    <div class="card">
      <el-table :data="results" empty-text="还没有考级成绩">
        <el-table-column label="考核日期" width="120">
          <template #default="{ row }">{{ fmtDate(row.examDate) }}</template>
        </el-table-column>
        <el-table-column prop="levelText" label="级别" min-width="120" />
        <el-table-column prop="venue" label="考点" min-width="160" show-overflow-tooltip />
        <el-table-column label="得分" width="90" align="right">
          <template #default="{ row }"><span class="mono" style="font-weight: 700">{{ row.score }}</span></template>
        </el-table-column>
        <el-table-column label="结论" width="96">
          <template #default="{ row }">
            <span class="tag" :class="row.passed === 1 ? 'ok' : 'bad'">{{ row.passed === 1 ? '通过' : '未通过' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="certNo" label="证书编号" min-width="150">
          <template #default="{ row }"><span class="mono">{{ row.certNo || '—' }}</span></template>
        </el-table-column>
        <el-table-column prop="comment" label="考官评语" min-width="220" show-overflow-tooltip />
      </el-table>
    </div>

    <div class="sec-title"><h3>我的证书</h3><span class="small muted">编号可在官网验真</span></div>
    <div class="course-grid" :style="{ gridTemplateColumns: 'repeat(4, 1fr)' }">
      <div v-for="c in certs" :key="c.certNo" class="card" style="padding: 14px">
        <div class="tag brand">{{ c.levelText }}</div>
        <div class="mono" style="font-size: 15px; font-weight: 700; margin: 8px 0 2px">{{ c.certNo }}</div>
        <div class="small muted">得分 {{ c.score }} · {{ fmtDate(c.issueDate) }}</div>
        <div style="display: flex; gap: 12px; margin-top: 8px">
          <el-button link type="primary" @click="verify(c)">在线验真</el-button>
          <a v-if="c.certUrl" :href="c.certUrl" target="_blank" class="small" style="color: var(--accent)">下载 PDF</a>
        </div>
      </div>
      <div v-if="!certs.length" class="small muted">通过考级后证书会出现在这里。</div>
    </div>

    <el-dialog v-model="visible" title="证书验真" width="480px">
      <div v-if="checked" class="kv">
        <div class="k">证书编号</div><div class="mono">{{ checked.certNo }}</div>
        <div class="k">持证人</div><div>{{ checked.studentName }}</div>
        <div class="k">级别</div><div>{{ checked.levelName }}</div>
        <div class="k">评定得分</div><div>{{ checked.score }}</div>
        <div class="k">评定日期</div><div>{{ fmtDate(checked.examDate) }}</div>
        <div class="k">发证机构</div><div>{{ checked.orgName }}</div>
      </div>
      <div v-else class="small muted">未查询到该证书。</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { api } from '../../api'
import { fmtDate } from '../../utils/format'

const loading = ref(false)
const children = ref([])
const studentId = ref(null)
const data = ref({})
const visible = ref(false)
const checked = ref(null)

const results = computed(() => data.value.results || [])
const certs = computed(() => data.value.certs || [])
const passCount = computed(() => results.value.filter((r) => r.passed === 1).length)
const maxScore = computed(() => (results.value.length ? Math.max(...results.value.map((r) => Number(r.score) || 0)) : 0))

async function load() {
  if (!studentId.value) return
  loading.value = true
  try {
    data.value = await api.parent.results(studentId.value)
  } finally {
    loading.value = false
  }
}

async function verify(c) {
  const res = await api.cert.verify(c.certNo).catch(() => null)
  checked.value = res
  visible.value = true
}

onMounted(async () => {
  children.value = await api.parent.students()
  if (children.value.length) {
    studentId.value = children.value[0].id
    await load()
  }
})
</script>
