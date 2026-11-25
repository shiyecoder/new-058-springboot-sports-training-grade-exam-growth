<template>
  <div>
    <div class="page-head">
      <div><h2>学员档案</h2><p class="sub">机构 / 学员档案 · 建档后可安排教练与课程</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">学员建档</el-button></div>
    </div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.students" :filters="filters">
      <template #name="{ row }"><div class="cell-main">{{ row.name }}</div><div class="cell-sub mono">{{ row.studentNo }}</div></template>
      <template #gender="{ row }">{{ row.gender || '—' }} · {{ ageOf(row.birthDate) }}</template>
      <template #level="{ row }"><span class="tag level">{{ row.levelName }}</span></template>
      <template #hours="{ row }"><span class="mono">{{ row.totalHours }}</span></template>
      <template #status="{ row }"><span class="tag" :class="row.status ? 'ok' : 'info'">{{ row.status ? '在读' : '停课' }}</span></template>
      <template #ops="{ row }">
        <el-button link type="primary" @click="detail(row)">档案</el-button>
        <el-button link type="primary" @click="openForm(row)">编辑</el-button>
      </template>
    </TablePage>

    <el-dialog v-model="visible" :title="form.id ? '编辑学员' : '学员建档'" width="600px">
      <el-form :model="form" label-width="88px">
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="性别">
            <el-select v-model="form.gender" style="width: 100%"><el-option label="男" value="男" /><el-option label="女" value="女" /></el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="出生日期">
            <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="项目">
            <el-select v-model="form.sport" style="width: 100%"><el-option v-for="s in SPORTS" :key="s" :label="s" :value="s" /></el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="家长">
            <el-select v-model="form.parentId" filterable style="width: 100%">
              <el-option v-for="p in parents" :key="p.id" :label="p.name + '（' + p.phone + '）'" :value="p.id" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="教练">
            <el-select v-model="form.coachId" filterable style="width: 100%">
              <el-option v-for="c in coaches" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="课程">
            <el-select v-model="form.courseId" filterable style="width: 100%">
              <el-option v-for="c in courseOptions" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="当前级别">
            <el-select v-model="form.currentLevel" style="width: 100%">
              <el-option v-for="(t, i) in LEVEL_CN.slice(0, 6)" :key="i" :label="t" :value="i" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawer" title="学员档案" size="640px">
      <div v-if="detailData" v-loading="detailLoading">
        <div style="display: flex; gap: 14px; align-items: center; margin-bottom: 14px">
          <img :src="detailData.avatar" style="width: 64px; height: 64px; border-radius: 12px; object-fit: cover" alt="学员" />
          <div>
            <div style="font-size: 18px; font-weight: 600">{{ detailData.name }}</div>
            <div class="small muted">{{ detailData.studentNo }} · {{ detailData.sport }} · {{ detailData.levelName }}</div>
          </div>
          <div style="margin-left: auto; text-align: right">
            <div class="mono" style="font-size: 22px; font-weight: 700">{{ detailData.totalHours }}</div>
            <div class="small muted">累计课时</div>
          </div>
        </div>
        <div class="kv" style="margin-bottom: 16px">
          <div class="k">家长</div><div>{{ detailData.parentName }}</div>
          <div class="k">教练</div><div>{{ detailData.coachName }}</div>
          <div class="k">出生日期</div><div>{{ detailData.birthDate }}（{{ ageOf(detailData.birthDate) }}）</div>
          <div class="k">已获证书</div><div>{{ (detailData.certs || []).length }} 张</div>
        </div>
        <div class="card-head"><b>最近上课记录</b><span>最多 30 条</span></div>
        <el-table :data="detailData.logs || []" size="small" max-height="260">
          <el-table-column prop="classDate" label="日期" width="110" />
          <el-table-column prop="courseName" label="课程" min-width="140" show-overflow-tooltip />
          <el-table-column prop="hours" label="课时" width="70" />
          <el-table-column prop="skills" label="技能点" min-width="140" show-overflow-tooltip />
          <el-table-column prop="comment" label="评语" min-width="200" show-overflow-tooltip />
        </el-table>
        <div class="card-head" style="margin-top: 16px"><b>证书</b><span>可在线验真</span></div>
        <el-table :data="detailData.certs || []" size="small">
          <el-table-column prop="certNo" label="证书编号" width="150" />
          <el-table-column prop="score" label="得分" width="80" />
          <el-table-column prop="scoreTime" label="发证时间" min-width="150" />
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { LEVEL_CN, SPORTS, ageOf } from '../../utils/format'

const table = ref(null)
const visible = ref(false)
const saving = ref(false)
const drawer = ref(false)
const detailLoading = ref(false)
const detailData = ref(null)
const parents = ref([])
const coaches = ref([])
const courseOptions = ref([])
const form = reactive({})

const columns = [
  { label: '学员', slot: 'name', minWidth: 140 },
  { label: '性别 / 年龄', slot: 'gender', minWidth: 110 },
  { label: '项目', prop: 'sport', minWidth: 80 },
  { label: '当前级别', slot: 'level', minWidth: 90 },
  { label: '累计课时', slot: 'hours', minWidth: 90 },
  { label: '教练', prop: 'coachName', minWidth: 80 },
  { label: '家长', prop: 'parentName', minWidth: 80 },
  { label: '状态', slot: 'status', minWidth: 80 }
]
const filters = [
  { key: 'keyword', label: '姓名 / 学员编号', type: 'input' },
  { key: 'sport', label: '全部项目', type: 'select', options: SPORTS },
  { key: 'levelNo', label: '全部级别', type: 'select', options: [0, 1, 2, 3, 4].map((n) => ({ value: n, label: LEVEL_CN[n] })) },
  { key: 'coachId', label: '全部教练', type: 'select', options: [] }
]

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row } : { gender: '男', sport: '篮球', currentLevel: 0, status: 1, avatar: '/uploads/seed/growth/01.jpg' })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.org.saveStudent(form)
    ElMessage.success('已保存')
    visible.value = false
    table.value.reload()
  } finally {
    saving.value = false
  }
}

async function detail(row) {
  drawer.value = true
  detailLoading.value = true
  try {
    detailData.value = await api.org.studentDetail(row.id)
  } finally {
    detailLoading.value = false
  }
}

onMounted(async () => {
  parents.value = await api.org.parentOptions()
  coaches.value = await api.org.coachOptions()
  courseOptions.value = await api.org.courseOptions()
  filters[3].options = coaches.value.map((c) => ({ value: c.id, label: c.name }))
})
</script>
