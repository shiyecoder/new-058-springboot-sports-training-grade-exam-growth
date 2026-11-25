<template>
  <div>
    <div class="page-head">
      <div><h2>考级安排</h2><p class="sub">机构 / 考级安排 · 按项目与级别安排场次、名额与主考</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">新增场次</el-button></div>
    </div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.exams" :filters="filters">
      <template #no="{ row }"><div class="cell-main mono">{{ row.examNo }}</div><div class="cell-sub">{{ row.levelText }}</div></template>
      <template #seat="{ row }"><span class="mono">{{ row.applied }} / {{ row.quota }}</span></template>
      <template #status="{ row }"><span class="tag" :class="EXAM_TAG[row.status]">{{ EXAM_STATUS[row.status] }}</span></template>
      <template #ops="{ row }">
        <el-button link type="primary" @click="openForm(row)">编辑</el-button>
        <el-button link type="primary" @click="goResults(row)">成绩</el-button>
      </template>
    </TablePage>
    <div class="hint"><b>名额规则</b>：报名人数达到名额后自动关闭报名；成绩录入通过后自动生成证书编号与证书 PDF。</div>

    <el-dialog v-model="visible" :title="form.id ? '编辑场次' : '新增场次'" width="560px">
      <el-form :model="form" label-width="88px">
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="项目">
            <el-select v-model="form.sport" style="width: 100%"><el-option v-for="s in SPORTS" :key="s" :label="s" :value="s" /></el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="级别">
            <el-select v-model="form.levelNo" style="width: 100%"><el-option v-for="n in 5" :key="n" :label="LEVEL_CN[n]" :value="n" /></el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="考试日期">
            <el-date-picker v-model="form.examDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="开始时间"><el-input v-model="form.startTime" placeholder="09:00" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="地点"><el-input v-model="form.venue" placeholder="城东馆 · 1 号场" /></el-form-item>
        <el-row :gutter="18">
          <el-col :span="8"><el-form-item label="名额"><el-input-number v-model="form.quota" :min="1" :max="60" controls-position="right" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="16"><el-form-item label="主考">
            <el-select v-model="form.examinerId" style="width: 100%">
              <el-option v-for="c in coaches" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option v-for="(t, i) in EXAM_STATUS" :key="i" :label="t" :value="i" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { EXAM_STATUS, EXAM_TAG, LEVEL_CN, SPORTS } from '../../utils/format'

const router = useRouter()
const table = ref(null)
const visible = ref(false)
const saving = ref(false)
const coaches = ref([])
const form = reactive({})

const columns = [
  { label: '场次 / 级别', slot: 'no', minWidth: 170 },
  { label: '考试日期', prop: 'examDate', minWidth: 110 },
  { label: '开始时间', prop: 'startTime', minWidth: 90 },
  { label: '地点', prop: 'venue', minWidth: 150 },
  { label: '报名 / 名额', slot: 'seat', minWidth: 100 },
  { label: '主考', prop: 'examinerName', minWidth: 100 },
  { label: '状态', slot: 'status', minWidth: 90 }
]
const filters = [
  { key: 'sport', label: '全部项目', type: 'select', options: SPORTS },
  { key: 'status', label: '全部状态', type: 'select', options: EXAM_STATUS.map((t, i) => ({ value: i, label: t })) },
  { key: 'date', label: '考试日期', type: 'date' }
]

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row } : { sport: '篮球', levelNo: 4, startTime: '09:00', quota: 20, status: 1 })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.org.saveExam(form)
    ElMessage.success('已保存')
    visible.value = false
    table.value.reload()
  } finally {
    saving.value = false
  }
}

function goResults(row) {
  router.push({ path: '/org/results', query: { examId: row.id } })
}

onMounted(async () => {
  coaches.value = await api.org.coachOptions()
})
</script>
