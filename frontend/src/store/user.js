import { reactive } from 'vue'

/**
 * 极简登录态仓库：令牌与用户资料存 localStorage，刷新不丢；角色决定首页与菜单。
 * 角色（需求文档 1.3）：ORG 机构 / COACH 教练 / PARENT 家长
 */
const TOKEN_KEY = 'sport_token'
const USER_KEY = 'sport_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readUser()
})

export function setSession(token, user) {
  state.token = token
  state.user = user
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function patchUser(patch) {
  state.user = { ...(state.user || {}), ...patch }
  localStorage.setItem(USER_KEY, JSON.stringify(state.user))
}

export function clearSession() {
  state.token = ''
  state.user = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

/** 各角色登录后的默认落地页 */
export function homeOf(roleCode) {
  switch (roleCode) {
    case 'ORG':
      return '/org/dashboard'
    case 'COACH':
      return '/coach/dashboard'
    default:
      return '/parent/home'
  }
}

export const ROLE_LABEL = {
  ORG: '机构',
  COACH: '教练',
  PARENT: '家长'
}

export const TOKEN_KEY_NAME = TOKEN_KEY
