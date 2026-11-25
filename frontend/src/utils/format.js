/**
 * 全系统统一的时间与金额格式化（模板要求 9：写一个全局格式化函数，全系统统一调用）。
 * 后端时间统一 yyyy-MM-dd HH:mm:ss，日期字段 yyyy-MM-dd。
 */

const pad = (n) => (n < 10 ? '0' + n : '' + n)

function toDate(v) {
  if (v === null || v === undefined || v === '') return null
  if (v instanceof Date) return v
  if (typeof v === 'number') return new Date(v)
  const s = String(v).trim()
  const d = new Date(s.replace(' ', 'T'))
  return isNaN(d.getTime()) ? null : d
}

/** 2026-11-01 09:20 */
export function fmtTime(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

/** 2026-11-01 */
export function fmtDate(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

/** 11-01 */
export function fmtDay(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

/** 3 天前 / 2 小时前 */
export function fromNow(v) {
  const d = toDate(v)
  if (!d) return '—'
  const diff = (Date.now() - d.getTime()) / 1000
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + ' 分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + ' 小时前'
  if (diff < 86400 * 30) return Math.floor(diff / 86400) + ' 天前'
  return fmtDate(v)
}

/** 金额：1680 → ¥1,680.00 */
export function money(v) {
  const n = Number(v)
  if (v === null || v === undefined || v === '' || isNaN(n)) return '¥ 0.00'
  return '¥ ' + n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

/** 年龄：2026-03-05 → 9 岁 */
export function ageOf(birth) {
  const d = toDate(birth)
  if (!d) return '—'
  const now = new Date()
  let age = now.getFullYear() - d.getFullYear()
  const m = now.getMonth() - d.getMonth()
  if (m < 0 || (m === 0 && now.getDate() < d.getDate())) age--
  return age + ' 岁'
}

/* ---------------- 状态字典（与后端 /api/dict 保持一致） ---------------- */

export const SPORTS = ['篮球', '游泳', '跆拳道']

export const COURSE_STATUS = ['未开班', '招生中', '已满班', '已结课']
export const COURSE_TAG = ['info', 'success', 'warning', 'info']

export const ENROLL_STATUS = ['待审核', '已通过', '已驳回']
export const ENROLL_TAG = ['warning', 'success', 'danger']

export const EXAM_STATUS = ['未开始', '报名中', '已结束']
export const EXAM_TAG = ['info', 'warning', 'success']

export const PAY_STATUS = ['待缴费', '已缴费']
export const PAY_TAG = ['warning', 'success']

export const RESULT_STATUS = ['待考试', '已通过', '未通过']
export const RESULT_TAG = ['info', 'success', 'danger']

export const NOTICE_STATUS = ['草稿', '已发布', '已下线']
export const NOTICE_TAG = ['warning', 'success', 'info']

export const LEVEL_CN = ['未定级', '一级', '二级', '三级', '四级', '五级', '六级']

export const ROLE_LABEL = { ORG: '机构管理员', COACH: '教练', PARENT: '家长' }
