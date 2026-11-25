import { createRouter, createWebHistory } from 'vue-router'
import { state, homeOf } from '../store/user'

/**
 * 路由表：layout 决定用后台框架还是家长门户；roles 控制访问角色。
 * 页面与设计稿（design/pages/*.html）一一对应，保证实现与设计 1:1。
 */
const routes = [
  { path: '/', redirect: () => (state.user ? homeOf(state.user.roleCode) : '/login') },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { public: true } },

  // ---------- 机构后台 ----------
  { path: '/org/dashboard', component: () => import('../views/org/Dashboard.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '运营总览' } },
  { path: '/org/courses', component: () => import('../views/org/Courses.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '课程管理' } },
  { path: '/org/levels', component: () => import('../views/org/Levels.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '级别标准' } },
  { path: '/org/students', component: () => import('../views/org/Students.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '学员档案' } },
  { path: '/org/enrolls', component: () => import('../views/org/Enrolls.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '课程报名' } },
  { path: '/org/logs-course', component: () => import('../views/org/CourseLogs.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '上课记录' } },
  { path: '/org/exams', component: () => import('../views/org/Exams.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '考级安排' } },
  { path: '/org/applies', component: () => import('../views/org/Applies.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '考级报名' } },
  { path: '/org/results', component: () => import('../views/org/Results.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '成绩录入' } },
  { path: '/org/certs', component: () => import('../views/org/Certs.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '证书管理' } },
  { path: '/org/coaches', component: () => import('../views/org/Coaches.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '教练管理' } },
  { path: '/org/notices', component: () => import('../views/org/Notices.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '公告管理' } },
  { path: '/org/users', component: () => import('../views/org/Users.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '用户管理' } },
  { path: '/org/roles', component: () => import('../views/org/Roles.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '角色权限' } },
  { path: '/org/menus', component: () => import('../views/org/MenusPage.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '菜单管理' } },
  { path: '/org/logs', component: () => import('../views/org/Logs.vue'), meta: { layout: 'admin', roles: ['ORG'], title: '操作日志' } },

  // ---------- 教练工作台 ----------
  { path: '/coach/dashboard', component: () => import('../views/coach/Dashboard.vue'), meta: { layout: 'admin', roles: ['COACH'], title: '工作台' } },
  { path: '/coach/students', component: () => import('../views/coach/Students.vue'), meta: { layout: 'admin', roles: ['COACH'], title: '我的学员' } },
  { path: '/coach/checkin', component: () => import('../views/coach/Checkin.vue'), meta: { layout: 'admin', roles: ['COACH'], title: '上课打卡' } },
  { path: '/coach/scoring', component: () => import('../views/coach/Scoring.vue'), meta: { layout: 'admin', roles: ['COACH'], title: '考级评定' } },

  // ---------- 家长门户 ----------
  { path: '/parent/home', component: () => import('../views/parent/Home.vue'), meta: { layout: 'portal', roles: ['PARENT'], title: '首页' } },
  { path: '/parent/courses', component: () => import('../views/parent/Courses.vue'), meta: { layout: 'portal', roles: ['PARENT'], title: '选课报名' } },
  { path: '/parent/growth', component: () => import('../views/parent/Growth.vue'), meta: { layout: 'portal', roles: ['PARENT'], title: '成长档案' } },
  { path: '/parent/logs', component: () => import('../views/parent/Logs.vue'), meta: { layout: 'portal', roles: ['PARENT'], title: '课时记录' } },
  { path: '/parent/exams', component: () => import('../views/parent/Exams.vue'), meta: { layout: 'portal', roles: ['PARENT'], title: '考级报名' } },
  { path: '/parent/results', component: () => import('../views/parent/Results.vue'), meta: { layout: 'portal', roles: ['PARENT'], title: '成绩证书' } },
  { path: '/parent/notices', component: () => import('../views/parent/Notices.vue'), meta: { layout: 'portal', roles: ['PARENT'], title: '公告' } },

  // ---------- 通用 ----------
  { path: '/profile', component: () => import('../views/Profile.vue'), meta: { layout: 'auto', title: '个人中心' } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const token = localStorage.getItem('sport_token')
  const user = state.user || JSON.parse(localStorage.getItem('sport_user') || 'null')
  if (to.meta.public) {
    return true
  }
  if (!token || !user) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  const roles = to.meta.roles
  if (roles && !roles.includes(user.roleCode)) {
    return homeOf(user.roleCode)
  }
  return true
})

export default router
