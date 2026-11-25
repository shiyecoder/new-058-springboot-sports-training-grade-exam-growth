<template>
  <div>
    <div class="page-head">
      <div><h2>课程管理</h2><p class="sub">机构 / 课程管理 · 课程与级别标准绑定</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">新增课程</el-button></div>
    </div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.courses" :filters="filters">
      <template #cover="{ row }"><img :src="row.cover" class="cover" alt="封面" /></template>
      <template #status="{ row }"><span class="tag" :class="COURSE_TAG[row.status]">{{ COURSE_STATUS[row.status] }}</span></template>
      <template #fee="{ row }"><span class="mono">{{ money(row.fee) }}</span></template>
      <template #seat="{ row }"><span class="mono">{{ row.enrolled }} / {{ row.capacity }}</span></template>
      <template #ops="{ row }">
        <el-button link type="primary" @click="openForm(row)">编辑</el-button>
        <el-button link type="danger" @click="remove(row)">删除</el-button>
      </template>
    </TablePage>

    <el-dialog v-model="visible" :title="form.id ? '编辑课程' : '新增课程'" width="640px">
      <el-form :model="form" label-width="88px">
        <el-form-item label="课程名称"><el-input v-model="form.name" placeholder="如：篮球基础提高班" /></el-form-item>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="项目">
            <el-select v-model="form.sport" style="width: 100%"><el-option v-for="s in SPORTS" :key="s" :label="s" :value="s" /></el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="级别">
            <el-select v-model="form.levelNo" style="width: 100%">
              <el-option v-for="n in 5" :key="n" :label="LEVEL_CN[n]" :value="n" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="主教">
            <el-select v-model="form.coachId" style="width: 100%" filterable>
              <el-option v-for="c in coaches" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="场馆">
            <el-select v-model="form.venue" style="width: 100%">
              <el-option v-for="v in venues" :key="v" :label="v" :value="v" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="8"><el-form-item label="周数"><el-input-number v-model="form.weeks" :min="1" :max="52" controls-position="right" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="每周课时"><el-input-number v-model="form.hoursPerWeek" :min="1" :max="12" controls-position="right" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="学费"><el-input-number v-model="form.fee" :min="0" :step="100" controls-position="right" style="width: 100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="8"><el-form-item label="容量"><el-input-number v-model="form.capacity" :min="1" :max="60" controls-position="right" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="16"><el-form-item label="状态">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="(t, i) in COURSE_STATUS" :key="i" :label="t" :value="i" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-form-item label="课程封面">
          <el-upload :show-file-list="false" :http-request="uploadCover" accept="image/*">
            <img v-if="form.cover" :src="form.cover" class="cover-lg" alt="课程封面" />
            <div v-else class="cover-empty">点击上传封面（JPG/PNG）</div>
          </el-upload>
        </el-form-item>
        <el-form-item label="课程简介"><el-input v-model="form.intro" type="textarea" :rows="3" maxlength="200" show-word-limit /></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { COURSE_STATUS, COURSE_TAG, LEVEL_CN, SPORTS, money } from '../../utils/format'

const table = ref(null)
const visible = ref(false)
const saving = ref(false)
const coaches = ref([])
const venues = ['城东馆', '高新馆', '锦江馆']
const form = reactive({})

const columns = [
  { label: '封面', slot: 'cover', minWidth: 84 },
  { label: '课程', prop: 'name', minWidth: 160 },
  { label: '项目', prop: 'sport', minWidth: 70 },
  { label: '级别', prop: 'levelName', minWidth: 70 },
  { label: '主教', prop: 'coachName', minWidth: 80 },
  { label: '场馆', prop: 'venue', minWidth: 90 },
  { label: '周期', minWidth: 110, formatter: (r) => `${r.weeks} 周 / ${r.weeks * r.hoursPerWeek} 课时` },
  { label: '学费', slot: 'fee', minWidth: 100 },
  { label: '报名 / 容量', slot: 'seat', minWidth: 100 },
  { label: '状态', slot: 'status', minWidth: 90 }
]
const filters = [
  { key: 'sport', label: '全部项目', type: 'select', options: SPORTS },
  { key: 'levelNo', label: '全部级别', type: 'select', options: [1, 2, 3, 4, 5].map((n) => ({ value: n, label: LEVEL_CN[n] })) },
  { key: 'status', label: '全部状态', type: 'select', options: COURSE_STATUS.map((t, i) => ({ value: i, label: t })) },
  { key: 'keyword', label: '课程名称 / 编号', type: 'input' }
]

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row } : { sport: '篮球', levelNo: 1, weeks: 12, hoursPerWeek: 2, fee: 1680, capacity: 20, status: 1, venue: '城东馆' })
  visible.value = true
}

async function uploadCover({ file }) {
  const r = await api.upload(file, 'course')
  form.cover = r.url
  ElMessage.success('封面已上传')
}

async function save() {
  saving.value = true
  try {
    await api.org.saveCourse(form)
    ElMessage.success('已保存')
    visible.value = false
    table.value.reload()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!(await confirmBox(`确定删除课程「${row.name}」？`))) return
  await api.org.deleteCourse(row.id)
  ElMessage.success('已删除')
  table.value.reload()
}

onMounted(async () => {
  coaches.value = await api.org.coachOptions()
})
</script>

<style scoped>
.cover { width: 56px; height: 42px; border-radius: 6px; object-fit: cover; display: block; }
.cover-lg { width: 168px; height: 118px; border-radius: 8px; object-fit: cover; display: block; }
.cover-empty {
  width: 168px; height: 118px; border: 1px dashed #d8d6cc; border-radius: 8px;
  display: grid; place-items: center; font-size: 12px; color: #77857f; text-align: center; padding: 0 12px;
}
</style>
