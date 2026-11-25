<template>
  <div class="login-wrap">
    <div class="login-left">
      <div class="bg" :style="{ backgroundImage: 'url(' + bg + ')' }"></div>
      <div class="q">
        <span class="badge">2026 秋季学期 · 招生中</span>
        <h1>每一节课，<br />都长成看得见的成长</h1>
        <p>课时打卡、技能评语、考级成绩与电子证书，全部归档到一份可回溯的成长档案里。</p>
        <div class="nums">
          <div><b>48</b><span>在读学员</span></div>
          <div><b>3</b><span>培训项目</span></div>
          <div><b>90</b><span>累计发证</span></div>
        </div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-box">
        <h2>登录跃芽体育</h2>
        <p class="sub">机构、教练、家长共用一套账号体系</p>
        <el-form :model="form" label-position="top" @submit.prevent>
          <el-form-item label="登录账号">
            <el-input v-model="form.username" size="large" placeholder="请输入账号" @keyup.enter="submit" />
          </el-form-item>
          <el-form-item label="登录密码">
            <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" @keyup.enter="submit" />
          </el-form-item>
          <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">登 录</el-button>
        </el-form>
        <div class="login-demos">
          <div class="login-demo" @click="fill('org01')"><b>机构 org01</b>课程 / 考级 / 发证</div>
          <div class="login-demo" @click="fill('coach01')"><b>教练 coach01</b>点名 / 评语 / 评定</div>
          <div class="login-demo" @click="fill('parent01')"><b>家长 parent01</b>档案 / 报名 / 缴费</div>
        </div>
        <div class="login-lede">演示账号密码均为 123456 · 管理员 admin / admin123</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { homeOf, setSession } from '../store/user'
import bg from '../assets/login-bg.jpg'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const form = reactive({ username: 'org01', password: '123456' })

function fill(username) {
  form.username = username
  // 管理员口令与演示账号不同，填充时按账号区分，避免演示点击后登录失败
  form.password = username === 'admin' ? 'admin123' : '123456'
}

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await api.auth.login(form)
    setSession(data.token, data.userInfo)
    ElMessage.success('欢迎回来，' + (data.userInfo.realName || data.userInfo.username))
    const target = route.query.redirect || homeOf(data.userInfo.roleCode)
    router.push(String(target))
  } finally {
    loading.value = false
  }
}
</script>
