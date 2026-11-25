import { ElMessageBox } from 'element-plus'

/**
 * 二次确认：点「确定」返回 true，点「取消」或关闭返回 false。
 *
 * 注意不能写成 `await ElMessageBox.confirm(...).catch(() => null)` —— 那样点取消只是把
 * 异常吞掉，后面的删除 / 缴费 / 退出登录仍会照常执行（本系统早期版本踩过）。
 */
export function confirmBox(message, title = '提示', type = 'warning') {
  return ElMessageBox.confirm(message, title, { type })
    .then(() => true)
    .catch(() => false)
}
