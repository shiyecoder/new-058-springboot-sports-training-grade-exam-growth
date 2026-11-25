<template>
  <div v-loading="loading">
    <div class="sec-title" style="margin-top: 4px">
      <h3>选课报名</h3>
      <div style="display: flex; gap: 10px">
        <el-select v-model="sport" placeholder="全部项目" clearable style="width: 150px" @change="load">
          <el-option v-for="s in SPORTS" :key="s" :label="s" :value="s" />
        </el-select>
        <el-select v-model="levelNo" placeholder="全部级别" clearable style="width: 150px" @change="load">
          <el-option v-for="n in [1, 2, 3, 4, 5]" :key="n" :label="LEVEL_CN[n]" :value="n" />
        </el-select>
      </div>
    </div>

    <div class="course-grid">
      <div v-for="c in courses" :key="c.id" class="course-card">
        <div class="course-cover">
          <img :src="c.cover || '/uploads/seed/course/01.jpg'" alt="课程封面" />
          <span class="tagline tag" :class="c.status === 2 ? 'warn' : 'brand'">{{ COURSE_STATUS[c.status] }}</span>
        </div>
        <div class="bd">
          <h4>{{ c.name }}</h4>
          <div class="meta">{{ c.coachName }} 教练 · {{ c.venue }}</div>
          <div class="meta">{{ c.weeks }} 周 · 每周 {{ c.hoursPerWeek }} 课时 · {{ c.sport }}{{ c.levelName }}</div>
          <div class="meta" style="margin-top: 6px; line-height: 1.5">{{ c.intro || '按级别标准授课，逐级考级认证。' }}</div>
        </div>
        <div class="ft">
          <span class="price">{{ money(c.fee) }}</span>
          <div style="display: flex; align-items: center; gap: 10px">
            <span>{{ c.enrolled }}/{{ c.capacity }}</span>
            <el-button size="small" type="primary" :disabled="c.status === 2" @click="openEnroll(c)">报名</el-button>
          </div>
        </div>
      </div>
    </div>
    <div v-if="!loading && !courses.length" class="card">
      <el-empty description="没有符合条件的课程" />
    </div>

    <div class="sec-title"><h3>我的报名</h3><span class="small muted">共 {{ enrolls.length }} 条</span></div>
    <div class="card">
      <el-table :data="enrolls" empty-text="还没有报名记录">
        <el-table-column prop="enrollNo" label="报名号" min-width="170" />
        <el-table-column prop="studentName" label="学员" width="100" />
        <el-table-column prop="courseName" label="课程" min-width="200" show-overflow-tooltip />
        <el-table-column label="费用" width="120" align="right">
          <template #default="{ row }"><span class="mono">{{ money(row.fee) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="tag" :class="ENROLL_TAG[row.status]">{{ ENROLL_STATUS[row.status] }}</span>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" min-width="150">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="visible" title="课程报名" width="480px">
      <div class="kv" style="margin-bottom: 16px">
        <div class="k">课程</div>
        <div>{{ current.name }}</div>
        <div class="k">教练</div>
        <div>{{ current.coachName }} · {{ current.venue }}</div>
        <div class="k">费用</div>
        <div class="price">{{ money(current.fee) }}</div>
      </div>
      <el-form label-width="76px">
        <el-form-item label="报名学员">
          <el-select v-model="studentId" placeholder="请选择孩子" style="width: 100%">
            <el-option v-for="s in children" :key="s.id" :label="s.name + '（' + s.sport + '）'" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="hint"><span>ℹ</span><div>提交后由机构审核，审核通过后按页面提示到店缴费即可。</div></div>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交报名</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import { COURSE_STATUS, ENROLL_STATUS, ENROLL_TAG, LEVEL_CN, SPORTS, fmtTime, money } from '../../utils/format'

const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const courses = ref([])
const enrolls = ref([])
const children = ref([])
const sport = ref('')
const levelNo = ref(null)
const studentId = ref(null)
const current = ref({})

async function load() {
  loading.value = true
  try {
    courses.value = await api.parent.courses({ sport: sport.value || undefined, levelNo: levelNo.value || undefined })
  } finally {
    loading.value = false
  }
}

function openEnroll(c) {
  if (!children.value.length) {
    ElMessage.warning('请先在首页添加孩子档案')
    return
  }
  current.value = c
  studentId.value = children.value[0].id
  visible.value = true
}

async function submit() {
  if (!studentId.value) {
    ElMessage.warning('请选择报名的孩子')
    return
  }
  saving.value = true
  try {
    const data = await api.parent.enroll({ courseId: current.value.id, studentId: studentId.value })
    ElMessage.success('报名已提交，报名号 ' + data.enrollNo)
    visible.value = false
    enrolls.value = await api.parent.enrolls()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await load()
  enrolls.value = await api.parent.enrolls()
  children.value = await api.parent.students()
})
</script>
