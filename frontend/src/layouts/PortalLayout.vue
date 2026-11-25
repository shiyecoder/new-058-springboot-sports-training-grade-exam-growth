<template>
  <div class="portal-shell">
    <header class="portal-nav">
      <div class="portal-brand" @click="router.push('/parent/home')">
        <div class="portal-logo">跃</div>
        <div>
          <div class="portal-name">跃芽体育</div>
          <div class="portal-sub">青少年体育培训 · 成长档案</div>
        </div>
      </div>
      <nav class="portal-links">
        <a
          v-for="l in links"
          :key="l.path"
          :class="{ on: route.path === l.path }"
          @click="router.push(l.path)"
          >{{ l.name }}</a
        >
        <a :class="{ on: route.path === '/profile' }" @click="router.push('/profile')">个人中心</a>
      </nav>
      <div class="portal-right">
        <el-dropdown trigger="click" @command="onCommand">
          <div class="portal-user">
            <img :src="avatar" alt="头像" />
            <span>{{ state.user?.realName || '家长' }}</span>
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

    <main class="portal-body">
      <slot></slot>
    </main>

    <footer class="portal-foot">
      跃芽体育 · 青少年体育培训考级与成长档案系统 · 成都跃芽体育文化发展有限公司
    </footer>

    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form label-width="86px">
        <el-form-item label="原密码">
          <el-input v-model="pwd.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwd.newPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="pwd.confirm" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="changePassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { api } from '../api'
import { clearSession, state } from '../store/user'

const route = useRoute()
const router = useRouter()

const links = [
  { path: '/parent/home', name: '首页' },
  { path: '/parent/courses', name: '选课报名' },
  { path: '/parent/growth', name: '成长档案' },
  { path: '/parent/logs', name: '课时记录' },
  { path: '/parent/exams', name: '考级报名' },
  { path: '/parent/results', name: '成绩证书' },
  { path: '/parent/notices', name: '公告' }
]

const pwdVisible = ref(false)
const pwd = ref({ oldPassword: '', newPassword: '', confirm: '' })
const avatar = computed(() => state.user?.avatar || '/uploads/seed/growth/01.jpg')

async function changePassword() {
  if (!pwd.value.newPassword || pwd.value.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwd.value.newPassword !== pwd.value.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  await api.auth.password({ oldPassword: pwd.value.oldPassword, newPassword: pwd.value.newPassword })
  ElMessage.success('密码已更新，请重新登录')
  pwdVisible.value = false
  clearSession()
  router.push('/login')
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
</script>
