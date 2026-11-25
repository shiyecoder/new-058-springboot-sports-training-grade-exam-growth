<template>
  <div>
    <div class="page-head">
      <div>
        <h2>个人中心</h2>
        <p class="sub">维护本人姓名、联系电话与头像，修改密码后需要重新登录</p>
      </div>
    </div>

    <div class="chart-grid" :style="{ gridTemplateColumns: '1fr 1fr' }">
      <div class="card">
        <div class="card-head"><b>基本资料</b><span>账号 {{ user.username }}</span></div>
        <div style="display: flex; gap: 18px; align-items: flex-start">
          <div style="text-align: center">
            <img :src="form.avatar || FALLBACK" alt="头像" style="width: 88px; height: 88px; border-radius: 14px; object-fit: cover" />
            <el-upload
              :show-file-list="false"
              :http-request="uploadAvatar"
              accept="image/jpeg,image/png,image/webp"
              style="margin-top: 8px"
            >
              <el-button size="small" :icon="Upload">更换头像</el-button>
            </el-upload>
          </div>
          <el-form :model="form" label-width="76px" style="flex: 1">
            <el-form-item label="姓名">
              <el-input v-model="form.realName" placeholder="真实姓名" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="form.phone" placeholder="11 位手机号" maxlength="11" />
            </el-form-item>
            <el-form-item label="角色">
              <span class="tag level">{{ ROLE_LABEL[user.roleCode] || user.roleCode }}</span>
            </el-form-item>
            <el-form-item label="上次登录">
              <span class="mono small">{{ fmtTime(profile.lastLoginAt) }}</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="save">保存资料</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <div class="card">
        <div class="card-head"><b>修改密码</b><span>至少 6 位</span></div>
        <el-form :model="pwd" label-width="86px" style="max-width: 420px">
          <el-form-item label="原密码">
            <el-input v-model="pwd.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="pwd.newPassword" type="password" show-password placeholder="至少 6 位" />
          </el-form-item>
          <el-form-item label="确认密码">
            <el-input v-model="pwd.confirm" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="changing" @click="changePassword">修改密码</el-button>
          </el-form-item>
        </el-form>
        <div class="hint">
          <span>ℹ</span>
          <div>密码修改成功后当前登录态会失效，需要用新密码重新登录。</div>
        </div>
      </div>
    </div>

    <div class="card" style="margin-top: 14px">
      <div class="card-head"><b>我的权限</b><span>由角色菜单授权动态下发</span></div>
      <div style="display: flex; flex-wrap: wrap; gap: 8px">
        <span v-for="p in permissions" :key="p" class="tag info">{{ p }}</span>
        <span v-if="!permissions.length" class="small muted">暂无授权菜单</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { api } from '../api'
import { ROLE_LABEL, clearSession, patchUser, state } from '../store/user'
import { fmtTime } from '../utils/format'

const router = useRouter()
const FALLBACK = '/uploads/seed/growth/01.jpg'
const saving = ref(false)
const changing = ref(false)
const profile = ref({})
const permissions = ref([])
const form = reactive({ realName: '', phone: '', avatar: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const user = state.user || {}

const MENU_TEXT = {
  'org:dashboard': '运营总览',
  'org:course': '课程管理',
  'org:level': '级别标准',
  'org:student': '学员档案',
  'org:enroll': '课程报名',
  'org:log': '上课记录',
  'org:exam': '考级安排',
  'org:apply': '考级报名',
  'org:result': '成绩录入',
  'org:cert': '证书管理',
  'org:coach': '教练管理',
  'org:notice': '公告管理',
  'org:user': '用户管理',
  'org:role': '角色权限',
  'org:menu': '菜单管理',
  'org:oplog': '操作日志',
  'coach:dashboard': '工作台',
  'coach:student': '我的学员',
  'coach:checkin': '上课打卡',
  'coach:scoring': '考级评定',
  'parent:home': '首页',
  'parent:course': '选课报名',
  'parent:growth': '成长档案',
  'parent:log': '课时记录',
  'parent:exam': '考级报名',
  'parent:result': '成绩证书',
  'parent:notice': '公告'
}

/** 把角色下发的菜单树摊平成菜单名，用于「我的权限」一栏（比显示权限点编码更可读） */
function flatten(nodes, out = []) {
  for (const n of nodes || []) {
    if (n.children && n.children.length) flatten(n.children, out)
    else if (n.name) out.push(n.name)
  }
  return out
}

async function uploadAvatar(options) {
  const data = await api.upload(options.file, 'avatar')
  form.avatar = data.url
  ElMessage.success('头像已上传，保存后生效')
}

async function save() {
  saving.value = true
  try {
    await api.auth.updateProfile({ realName: form.realName, phone: form.phone, avatar: form.avatar })
    patchUser({ realName: form.realName, phone: form.phone, avatar: form.avatar })
    ElMessage.success('资料已保存')
  } finally {
    saving.value = false
  }
}

async function changePassword() {
  if (!pwd.newPassword || pwd.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwd.newPassword !== pwd.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  changing.value = true
  try {
    await api.auth.password({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    ElMessage.success('密码已更新，请重新登录')
    clearSession()
    router.push('/login')
  } finally {
    changing.value = false
  }
}

onMounted(async () => {
  const data = await api.auth.profile()
  profile.value = data
  permissions.value = (data.permissions || []).map((p) => MENU_TEXT[p] || p)
  form.realName = data.realName || ''
  form.phone = data.phone || ''
  form.avatar = data.avatar || ''
  // 同时按真实下发的菜单树展示可访问功能，避免只显示粗粒度权限点编码
  try {
    const tree = await api.auth.menus()
    const names = flatten(tree)
    if (names.length) permissions.value = names
  } catch (e) {
    /* 菜单接口异常时保留权限点文案 */
  }
})
</script>
