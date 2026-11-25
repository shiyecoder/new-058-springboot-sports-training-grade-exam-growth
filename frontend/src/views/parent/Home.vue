<template>
  <div v-loading="loading">
    <section class="hero">
      <span class="badge">家长门户</span>
      <h1>{{ greeting }}，{{ state.user?.realName || '家长' }}</h1>
      <p>每一次训练的评语、每一节课的课时、每一级的考级进度都会沉淀在这里，孩子的成长看得见。</p>
      <div class="nums">
        <div><b>{{ children.length }}</b><span>在读孩子</span></div>
        <div><b>{{ totalHours }}</b><span>累计课时</span></div>
        <div><b>{{ certTotal }}</b><span>已获证书</span></div>
        <div><b>{{ data.unpaidTotal || 0 }}</b><span>待缴考级费</span></div>
      </div>
    </section>

    <div class="sec-title">
      <h3>我的孩子</h3>
      <a class="small muted" @click="openAdd">＋ 添加孩子档案</a>
    </div>

    <div v-if="children.length" class="course-grid" :style="{ gridTemplateColumns: 'repeat(2, 1fr)' }">
      <div v-for="c in children" :key="c.id" class="course-card">
        <div class="bd" style="display: flex; gap: 14px; padding-bottom: 12px">
          <img :src="c.avatar" alt="孩子头像" style="width: 62px; height: 62px; border-radius: 12px; object-fit: cover" />
          <div style="min-width: 0">
            <h4>{{ c.name }} <span class="tag level" style="margin-left: 4px">{{ c.levelName }}</span></h4>
            <div class="meta">{{ c.sport }} · {{ c.age }} 岁 · {{ c.courseName }}</div>
            <div class="meta">带训教练：{{ c.coachName }}</div>
          </div>
        </div>
        <div style="padding: 0 14px 12px; display: flex; gap: 26px">
          <div>
            <div class="mono" style="font-size: 20px; font-weight: 700">{{ c.totalHours }}</div>
            <div class="small muted">累计课时</div>
          </div>
          <div>
            <div class="mono" style="font-size: 20px; font-weight: 700">{{ c.certCount }}</div>
            <div class="small muted">证书</div>
          </div>
          <div>
            <div class="mono" style="font-size: 20px; font-weight: 700" :style="{ color: c.unpaid ? 'var(--danger)' : 'var(--text)' }">{{ c.unpaid }}</div>
            <div class="small muted">待缴报名费</div>
          </div>
        </div>
        <div class="ft">
          <span v-if="c.lastLog">最近上课 {{ fmtDate(c.lastLog.classDate) }} · {{ c.lastLog.hours }} 课时</span>
          <span v-else>暂无上课记录</span>
          <el-button link type="primary" @click="router.push('/parent/growth')">成长档案 →</el-button>
        </div>
      </div>
    </div>
    <div v-else class="card">
      <el-empty description="还没有孩子档案，先添加一个吧">
        <el-button type="primary" @click="openAdd">添加孩子档案</el-button>
      </el-empty>
    </div>

    <div class="sec-title">
      <h3>推荐课程</h3>
      <a class="small muted" @click="router.push('/parent/courses')">查看全部课程 →</a>
    </div>
    <div class="course-grid">
      <div v-for="c in recommend" :key="c.id" class="course-card">
        <div class="course-cover">
          <img :src="c.cover || '/uploads/seed/course/01.jpg'" alt="课程封面" />
          <span class="tagline tag brand">{{ c.sport }}{{ c.levelName }}</span>
        </div>
        <div class="bd">
          <h4>{{ c.name }}</h4>
          <div class="meta">{{ c.coachName }} · {{ c.venue }}</div>
          <div class="meta">{{ c.weeks }} 周 · 每周 {{ c.hoursPerWeek }} 课时</div>
        </div>
        <div class="ft">
          <span class="price">{{ money(c.fee) }}</span>
          <span>{{ c.enrolled }}/{{ c.capacity }} 人</span>
        </div>
      </div>
    </div>

    <div class="sec-title"><h3>最新公告</h3><a class="small muted" @click="router.push('/parent/notices')">全部公告 →</a></div>
    <div class="card">
      <div v-for="n in notices" :key="n.id" class="notice-item">
        <div class="d">
          <b>{{ fmtDate(n.publishAt).slice(8) }}</b>
          {{ fmtDate(n.publishAt).slice(0, 7) }}
        </div>
        <div>
          <div style="font-weight: 600">{{ n.title }}</div>
          <div class="small muted" style="margin-top: 2px">{{ n.content }}</div>
        </div>
      </div>
      <el-empty v-if="!notices.length" description="暂无公告" :image-size="72" />
    </div>

    <el-dialog v-model="visible" title="添加孩子档案" width="520px">
      <el-form label-width="88px">
        <el-form-item label="姓名"><el-input v-model="form.name" placeholder="孩子真实姓名" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-select v-model="form.gender" style="width: 100%">
                <el-option label="男" value="男" /><el-option label="女" value="女" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="培训项目">
          <el-select v-model="form.sport" style="width: 100%">
            <el-option v-for="s in SPORTS" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">提交建档</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import { state } from '../../store/user'
import { SPORTS, fmtDate, money } from '../../utils/format'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const data = ref({})
const visible = ref(false)
const form = reactive({ name: '', gender: '男', birthDate: '', sport: '篮球' })

const children = computed(() => data.value.children || [])
const recommend = computed(() => data.value.recommend || [])
const notices = computed(() => data.value.notices || [])
const totalHours = computed(() => children.value.reduce((s, c) => s + (c.totalHours || 0), 0))
const certTotal = computed(() => children.value.reduce((s, c) => s + (c.certCount || 0), 0))
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 11) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

function openAdd() {
  Object.assign(form, { name: '', gender: '男', birthDate: '', sport: '篮球' })
  visible.value = true
}

async function save() {
  if (!form.name || !form.birthDate || !form.sport) {
    ElMessage.warning('姓名、出生日期、项目不能为空')
    return
  }
  saving.value = true
  try {
    await api.parent.addChild({ ...form })
    ElMessage.success('建档成功，可前往选课报名')
    visible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function load() {
  loading.value = true
  try {
    data.value = await api.parent.home()
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
