import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 统一请求封装：自动带令牌、统一解包 { code, message, data }、401 跳登录。
 * 后端业务失败返回 4xx + message（需求文档 5.1），这里直接弹出提示，页面只处理成功分支。
 */
const http = axios.create({ baseURL: '/api', timeout: 30000 })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('sport_token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

http.interceptors.response.use(
  (res) => res.data,
  (err) => {
    const res = err.response
    const msg = res?.data?.message || err.message || '网络异常，请稍后重试'
    if (res?.status === 401) {
      localStorage.removeItem('sport_token')
      localStorage.removeItem('sport_user')
      if (!location.pathname.includes('/login')) {
        location.href = '/login'
      }
      ElMessage.error('登录已过期，请重新登录')
      return Promise.reject(new Error(msg))
    }
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  }
)

const get = (url, params) => http.get(url, { params }).then((r) => r.data)
const post = (url, data) => http.post(url, data || {}).then((r) => r.data)
const put = (url, data) => http.put(url, data || {}).then((r) => r.data)
const del = (url) => http.delete(url).then((r) => r.data)

export const api = {
  auth: {
    login: (d) => post('/auth/login', d),
    logout: () => post('/auth/logout'),
    profile: () => get('/auth/profile'),
    updateProfile: (d) => put('/auth/profile', d),
    password: (d) => put('/auth/password', d),
    menus: () => get('/auth/menus')
  },
  dict: (type) => get('/dict/' + type),
  notices: {
    list: (p) => get('/notice/list', p)
  },
  cert: {
    verify: (no) => get('/cert/verify/' + no)
  },
  org: {
    dashboard: () => get('/org/dashboard'),
    courses: (p) => get('/org/courses', p),
    courseOptions: () => get('/org/course-options'),
    saveCourse: (d) => post('/org/courses', d),
    deleteCourse: (id) => del('/org/courses/' + id),
    levels: (p) => get('/org/levels', p),
    levelOptions: () => get('/org/level-options'),
    saveLevel: (d) => post('/org/levels', d),
    deleteLevel: (id) => del('/org/levels/' + id),
    students: (p) => get('/org/students', p),
    studentDetail: (id) => get('/org/students/' + id),
    saveStudent: (d) => post('/org/students', d),
    parentOptions: () => get('/org/parent-options'),
    coachOptions: () => get('/org/coach-options'),
    enrolls: (p) => get('/org/enrolls', p),
    auditEnroll: (id, d) => put('/org/enrolls/' + id + '/audit', d),
    courseLogs: (p) => get('/org/course-logs', p),
    exams: (p) => get('/org/exams', p),
    examOptions: () => get('/org/exam-options'),
    saveExam: (d) => post('/org/exams', d),
    scoringList: (examId) => get('/org/scoring-list', { examId }),
    applies: (p) => get('/org/applies', p),
    confirmPay: (id) => put('/org/applies/' + id + '/confirm-pay'),
    results: (p) => get('/org/results', p),
    score: (d) => post('/org/results', d),
    issueCert: (id) => post('/org/results/' + id + '/issue-cert'),
    certs: (p) => get('/org/certs', p),
    coaches: () => get('/org/coaches'),
    notices: (p) => get('/org/notices', p),
    saveNotice: (d) => post('/org/notices', d),
    deleteNotice: (id) => del('/org/notices/' + id),
    users: (p) => get('/org/users', p),
    saveUser: (d) => post('/org/users', d),
    userStatus: (id, d) => put('/org/users/' + id + '/status', d),
    resetPassword: (id) => put('/org/users/' + id + '/reset-password'),
    roles: () => get('/org/roles'),
    roleMenus: (id) => get('/org/roles/' + id + '/menus'),
    saveRoleMenus: (id, d) => put('/org/roles/' + id + '/menus', d),
    menus: (all) => get('/org/menus', { all }),
    saveMenu: (d) => post('/org/menus', d),
    deleteMenu: (id) => del('/org/menus/' + id),
    logs: (p) => get('/org/logs', p)
  },
  coach: {
    dashboard: () => get('/coach/dashboard'),
    students: (p) => get('/coach/students', p),
    checkinSheet: (courseId) => get('/coach/checkin-sheet', { courseId }),
    submitLogs: (d) => post('/coach/course-log', d),
    logs: (p) => get('/coach/logs', p),
    scoringExams: () => get('/coach/scoring-exams'),
    score: (d) => post('/coach/score', d)
  },
  parent: {
    home: () => get('/parent/home'),
    students: () => get('/parent/students'),
    addChild: (d) => post('/parent/students', d),
    growth: (id) => get('/parent/growth/' + id),
    logs: (p) => get('/parent/logs', p),
    courses: (p) => get('/parent/courses', p),
    enroll: (d) => post('/parent/enroll', d),
    enrolls: () => get('/parent/enrolls'),
    exams: (studentId) => get('/parent/exams', { studentId }),
    apply: (d) => post('/parent/apply', d),
    pay: (id) => post('/parent/pay/' + id),
    applies: () => get('/parent/applies'),
    results: (studentId) => get('/parent/results', { studentId }),
    notices: () => get('/parent/notices')
  },
  upload: (file, bizType) => {
    const fd = new FormData()
    fd.append('file', file)
    if (bizType) fd.append('bizType', bizType)
    return http.post('/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } }).then((r) => r.data)
  }
}
