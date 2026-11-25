<template>
  <div class="admin-shell">
    <aside class="admin-side" :class="themeClass">
      <div class="brand">
        <div class="brand-mark">
          <div class="brand-logo">跃</div>
          <div>
            <div class="brand-name">{{ role === 'COACH' ? '跃芽教练' : '跃芽体育' }}</div>
            <div class="brand-sub">{{ role === 'COACH' ? 'COACH WORKBENCH' : 'YUEYA SPORTS' }}</div>
          </div>
        </div>
      </div>

      <div class="side-role">
        <span class="dot"></span>
        {{ roleLabel }} · {{ scopeText }}
      </div>

      <nav class="side-menu">
        <template v-for="node in menus" :key="node.id">
          <template v-if="node.children && node.children.length">
            <div class="menu-group">{{ node.name }}</div>
            <div
              v-for="c in node.children"
              :key="c.id"
              class="menu-item"
              :class="{ active: isActive(c.path) }"
              @click="go(c.path)"
            >
              <el-icon><component :is="iconOf(c.icon)" /></el-icon>
              <span>{{ c.name }}</span>
            </div>
          </template>
          <div v-else class="menu-item" :class="{ active: isActive(node.path) }" @click="go(node.path)">
            <el-icon><component :is="iconOf(node.icon)" /></el-icon>
            <span>{{ node.name }}</span>
          </div>
        </template>
      </nav>

      <div class="side-foot">
        <span class="dot"></span>
        {{ role === 'COACH' ? '2026 秋季学期 · 我的学员' : '2026 秋季学期 · 三馆运营' }}
      </div>
    </aside>

    <div class="admin-main">
      <header class="admin-top">
        <div>
          <div class="top-title">{{ pageTitle }}</div>
          <div class="top-crumb">{{ roleLabel }} / {{ pageTitle }}</div>
        </div>
        <div class="top-right">
          <el-tag effect="plain" round size="small">{{ today }}</el-tag>
          <el-dropdown trigger="click" @command="onCommand">
            <div class="avatar-btn">
              <img :src="avatar" alt="头像" />
              <div>
                <div class="avatar-name">{{ state.user?.realName || state.user?.username }}</div>
                <div class="avatar-role">{{ roleLabel }}</div>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="admin-body">
        <slot></slot>
      </main>
    </div>

    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form :model="pwd" label-width="86px">
        <el-form-item label="原密码">
          <el-input v-model="pwd.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwd.newPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="pwd.confirm" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="changePassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowDown, Bell, Calendar, Checked, Coin, DataAnalysis, Document, Menu as MenuIcon,
  Odometer, Reading, Stamp, TrendCharts, Trophy, User, UserFilled
} from '@element-plus/icons-vue'
import { api } from '../api'
import { confirmBox } from '../utils/confirm'
import { clearSession, ROLE_LABEL, state } from '../store/user'

const route = useRoute()
const router = useRouter()

/** 菜单图标标识 → Element Plus 图标（与 design/components.md 的图标表一致） */
const ICONS = {
  odometer: Odometer,
  book: Reading,
  medal: Trophy,
  user: User,
  'user-filled': UserFilled,
  calendar: Calendar,
  'check-circle': Checked,
  target: TrendCharts,
  wallet: Coin,
  bell: Bell,
  lock: Stamp,
  menu: MenuIcon,
  document: Document,
  chart: DataAnalysis
}

const menus = ref([])
const pwdVisible = ref(false)
const saving = ref(false)
const pwd = ref({ oldPassword: '', newPassword: '', confirm: '' })

const role = computed(() => state.user?.roleCode || 'ORG')
const roleLabel = computed(() => ROLE_LABEL[role.value] || '机构')
const themeClass = computed(() => (role.value === 'COACH' ? 'coach' : ''))
const pageTitle = computed(() => route.meta.title || '工作台')
const avatar = computed(() => state.user?.avatar || '/uploads/seed/avatar/08.jpg')
const scopeText = computed(() => (role.value === 'COACH' ? '我的班级' : '全机构'))
const today = computed(() => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
})

const iconOf = (name) => ICONS[name] || Odometer
const isActive = (path) => path && (route.path === path || route.path.startsWith(path + '/'))

function go(path) {
  if (path) router.push(path)
}

async function changePassword() {
  if (!pwd.value.newPassword || pwd.value.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwd.value.newPassword !== pwd.value.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  saving.value = true
  try {
    await api.auth.password({ oldPassword: pwd.value.oldPassword, newPassword: pwd.value.newPassword })
    ElMessage.success('密码已更新，请重新登录')
    pwdVisible.value = false
    clearSession()
    router.push('/login')
  } finally {
    saving.value = false
  }
}

async function onCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'password') {
    pwd.value = { oldPassword: '', newPassword: '', confirm: '' }
    pwdVisible.value = true
  } else if (cmd === 'logout') {
    if (!(await confirmBox('确定退出登录？'))) return
    await api.auth.logout().catch(() => null)
    clearSession()
    router.push('/login')
  }
}

onMounted(async () => {
  try {
    menus.value = await api.auth.menus()
  } catch (e) {
    menus.value = []
  }
  // 头像与资料以服务端为准，避免换设备后本地缓存过期
  try {
    const p = await api.auth.profile()
    state.user = { ...(state.user || {}), ...p }
    localStorage.setItem('sport_user', JSON.stringify(state.user))
  } catch (e) {
    /* 令牌失效由拦截器统一处理 */
  }
})
</script>
