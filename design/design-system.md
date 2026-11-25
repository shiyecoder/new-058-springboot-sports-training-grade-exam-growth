# 跃芽体育 · 设计系统（design-system）

> 项目：NEW-058 基于 SpringBoot+Vue 的青少年体育培训考级与成长档案系统
> 视觉方向：**运动场上的一块记分牌**——克制的深林绿作底、跃橙作强调，纸张感米白背景，数字用等宽字形强调「课时 / 级别 / 分数」这类可量化的成长指标。

## 1. 色彩

| 变量 | 色值 | 用途 |
| --- | --- | --- |
| `--primary` | `#15564a` | 主色，机构后台侧边栏、主按钮、表头强调 |
| `--primary-dark` | `#0d3a32` | 侧边栏渐变终点、深色区块 |
| `--primary-soft` | `#e6f0ed` | 主色浅底（卡片装饰、选中态） |
| `--accent` | `#ef7c34` | 强调色，关键动作（报名、录入、发证）、图表第二色 |
| `--accent-soft` | `#fdeee4` | 强调浅底 |
| `--gold` | `#c39434` | 等级徽章、证书、达标提示 |
| `--success` | `#2f8f6b` | 通过、已缴费、已发证 |
| `--warn` | `#c08a1e` | 待处理、待缴费、课时临近 |
| `--danger` | `#b6452f` | 未通过、驳回、超期 |
| `--bg` | `#f7f6f1` | 页面底色（暖米白，区别于纯白卡片） |
| `--surface` | `#ffffff` | 卡片、表格、弹窗 |
| `--border` | `#e3e1d8` | 1px 分隔线 |
| `--text` | `#1b2a26` | 正文（近黑带绿调） |
| `--muted` | `#77857f` | 次要文字、表头 |
| `--steel` | `#4d635c` | 表单标签、说明文字 |

角色侧栏底色：

| 角色 | 侧栏 | 说明 |
| --- | --- | --- |
| 机构 ORG | `#123f38 → #0d3a32` | 深林绿，最稳重 |
| 教练 COACH | `#7a4a1e → #5d3714` | 古铜色，与机构区分明显 |
| 家长 PARENT | 顶部导航 `#15564a` | 门户式，不用侧栏 |

## 2. 字体阶梯

| 层级 | 字号 / 行高 | 字重 | 用法 |
| --- | --- | --- | --- |
| 页面标题 h2 | 22 / 1.4 | 600 | 每个页面唯一 |
| 区块标题 h3 | 17 / 1.45 | 600 | 门户内容区 |
| 卡片标题 | 14 / 1.4 | 600 | 卡片头 |
| 正文 | 14 / 1.6 | 400 | 表格、表单 |
| 次要 | 13 / 1.55 | 400 | 说明、单元格副行 |
| 标注 | 12 / 1.5 | 400 | 表头、标签、分页 |
| 数字 | 26 / 1.25 | 700 | 统计卡数值，`tabular-nums` |

字体族：`'PingFang SC','Microsoft YaHei','Helvetica Neue',Arial,sans-serif`
数字族：`ui-monospace,Consolas,'Courier New',monospace`（仅编号、课时、分数）

## 3. 形状与间距

- 圆角：卡片 `10px`，按钮/输入 `8px`，标签 `999px`，门户大图 `14px`
- 阴影：`0 6px 20px rgba(21,42,38,.07)`，仅弹窗与悬浮卡使用，普通卡片只用 1px 边框
- 间距基数 2px：页面内边距 `18px 22px 22px`，卡片内 `16px 18px`，卡片间距 `14px`
- 栅格：后台内容区自适应，统计卡 6 列（<1280px 折成 3 列），图表 3 列

## 4. 组件规范（尺寸要点）

| 组件 | 高度 | 说明 |
| --- | --- | --- |
| 按钮 | 34px（小号 26px） | 主按钮实心 primary，强调动作实心 accent，次按钮白底描边 |
| 输入框 / 下拉 | 34px | 下拉宽度 200–240px，日期 168px |
| 表格行 | 46px | 表头 40px，表头底色 `#fafaf8` |
| 标签 | 22px | 圆角胶囊，四类语义色 |
| 分页 | 26px | 方形页码，当前页实心 primary |
| 弹窗 | 560px 宽 | 表单 label 88px 左对齐 |

## 5. 图表色序

`['#15564a', '#ef7c34', '#2f8f6b', '#c39434', '#6b8079', '#b6452f']`

- 折线 / 面积：课时趋势用 primary，考级通过率用 accent
- 饼图 / 环图：项目占比（篮球 / 游泳 / 跆拳道）依次取前三色
- 雷达图：技能维度固定 6 轴（体能、技术、协调、专注、对抗、礼仪），填充透明度 0.18

## 6. 图标

24×24 线性图标，`stroke-width 1.6`，圆角端点，颜色继承 `currentColor`。
图标集见 `icons.svg`，命名前缀 `i-`，与前端 `@element-plus/icons-vue` 里同名语义图标对应。

## 7. 页面清单（与实现 1:1）

| 角色 | 页面 | 文件 |
| --- | --- | --- |
| 公共 | 登录 | `pages/login.html` |
| 机构 | 运营总览 | `pages/org-dashboard.html` |
| 机构 | 课程管理 | `pages/org-courses.html` |
| 机构 | 级别标准 | `pages/org-levels.html` |
| 机构 | 学员档案 | `pages/org-students.html` |
| 机构 | 课程报名 | `pages/org-enrolls.html` |
| 机构 | 上课记录 | `pages/org-logs-course.html` |
| 机构 | 考级安排 | `pages/org-exams.html` |
| 机构 | 考级报名 | `pages/org-applies.html` |
| 机构 | 成绩录入 | `pages/org-results.html` |
| 机构 | 证书管理 | `pages/org-certs.html` |
| 机构 | 教练管理 | `pages/org-coaches.html` |
| 机构 | 公告管理 | `pages/org-notices.html` |
| 机构 | 用户管理 | `pages/org-users.html` |
| 机构 | 角色权限 | `pages/org-roles.html` |
| 机构 | 菜单管理 | `pages/org-menus.html` |
| 机构 | 操作日志 | `pages/org-logs.html` |
| 教练 | 教练工作台 | `pages/coach-dashboard.html` |
| 教练 | 我的学员 | `pages/coach-students.html` |
| 教练 | 上课打卡 | `pages/coach-checkin.html` |
| 教练 | 考级评定 | `pages/coach-scoring.html` |
| 家长 | 家长首页 | `pages/parent-home.html` |
| 家长 | 成长档案 | `pages/parent-growth.html` |
| 家长 | 选课报名 | `pages/parent-courses.html` |
| 家长 | 课时记录 | `pages/parent-logs.html` |
| 家长 | 考级报名 | `pages/parent-exams.html` |
| 家长 | 成绩证书 | `pages/parent-results.html` |
| 家长 | 公告 | `pages/parent-notices.html` |
| 公共 | 个人中心 | `pages/profile.html` |
