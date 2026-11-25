"""生成 NEW-058 全部设计稿页面（design/pages/*.html）与索引页。

运行：python design/gen_mocks.py
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import mock_lib as M  # noqa: E402

OUT = Path(__file__).parent / "pages"
OUT.mkdir(exist_ok=True)
PAGES = {}


def add(name, title, body):
    PAGES[name] = (title, body)


# ============================ 公共 ============================

LOGIN = """
<div class="login">
  <div class="left"><div class="q">
    <span class="badge">2026 秋季学期 · 招生中</span>
    <h1>每一节课，<br/>都长成看得见的成长</h1>
    <p>课时打卡、技能评语、考级成绩与电子证书，全部归档到一份可回溯的成长档案里。</p>
    <div class="nums"><div><b>1,286</b><span>在读学员</span></div><div><b>3</b><span>合作场馆</span></div><div><b>942</b><span>累计发证</span></div></div>
  </div></div>
  <div class="right"><div class="box">
    <h2>登录跃芽体育</h2>
    <p class="sub">机构、教练、家长共用一套账号体系</p>
    <div class="tabs"><a class="on" href="#">账号登录</a><a href="#">手机验证码</a></div>
    <div class="field"><label>登录账号</label><input class="inp" value="org01" /></div>
    <div class="field"><label>登录密码</label><input class="inp" type="password" value="123456" /></div>
    <button class="btn primary" style="width:100%;height:40px;justify-content:center">登 录</button>
    <div class="demos">
      <a href="org-dashboard.html"><b>机构 org01</b>课程 / 考级 / 发证</a>
      <a href="coach-dashboard.html"><b>教练 coach01</b>点名 / 评语 / 评定</a>
      <a href="parent-home.html"><b>家长 parent01</b>档案 / 报名 / 缴费</a>
    </div>
    <div class="lede">演示账号密码均为 123456</div>
  </div></div>
</div>
"""
add("login", "登录", LOGIN)


# ============================ 机构后台 ============================

ORG_DASH = M.head("运营总览", "机构 / 运营总览 · 数据截至今日 11:30",
                  '<button class="btn">导出月报</button><button class="btn primary">新增课程</button>') + M.stats([
    ("在读学员", "486", "人"), ("本月课时", "1,932", "课时", "green"),
    ("待审报名", "17", "条", "gold"), ("本月考级", "3", "场", "acc"),
    ("待发证书", "6", "张"), ("课时达标待考", "24", "人", "green"),
]) + '<div class="chart-row" style="grid-template-columns:repeat(3,1fr)">' + M.card(
    "近 6 个月课时", "按上课记录汇总", M.line_chart(["5月", "6月", "7月", "8月", "9月", "10月"], [1180, 1360, 1540, 1280, 1725, 1932], "#15564a")
) + M.card("项目学员占比", "篮球 / 游泳 / 跆拳道", M.donut([("篮球", 198), ("游泳", 164), ("跆拳道", 124)], "486")) + M.card(
    "考级通过率", "近 6 场", M.bar_chart(["6月", "7月", "8月", "9月", "10月", "11月"], [78, 82, 74, 86, 81, 88], "#ef7c34")
) + "</div>" + '<div class="chart-row" style="grid-template-columns:repeat(3,1fr)">' + M.card(
    "各场馆在读人数", "城东 / 高新 / 锦江", M.bar_chart(["城东馆", "高新馆", "锦江馆"], [212, 168, 106], "#2f8f6b")
) + M.card("课时达标进度", "距下一级别最低课时", '<div style="font-size:13px">' + "".join(
    f'<div style="display:flex;align-items:center;gap:10px;margin-bottom:12px"><span style="width:74px;color:#4d635c">{n}</span>'
    f'<div style="flex:1;height:8px;border-radius:99px;background:#f1f0ea;overflow:hidden"><div style="width:{p}%;height:100%;background:{c}"></div></div>'
    f'<span class="mono" style="font-size:12px;color:#77857f">{h}</span></div>'
    for n, p, h, c in [("林一诺", 90, "86/96", "#15564a"), ("王梓萱", 81, "78/96", "#15564a"),
                       ("刘子墨", 54, "52/96", "#ef7c34"), ("张思远", 43, "41/96", "#c08a1e")]) + "</div>"
) + M.card("教练带训量", "近 30 天课时", M.bar_chart(["李振宇", "陈思远", "赵鹏", "王浩然", "周敏"], [86, 78, 72, 64, 58], "#c39434")
) + "</div>"
add("org-dashboard", "运营总览", M.shell("org", "org-dashboard", "运营总览", ORG_DASH))


COURSE_ROWS = [
    ['<div class="b">篮球启蒙周末班</div><div class="s">KC2026030101</div>', "篮球", '<span class="tag level">一级</span>',
     "李振宇", "12 周 / 24 课时", '<span class="mono">¥1,680</span>', "21 / 24", '<span class="tag ok">招生中</span>',
     '<a class="link" href="#">编辑</a>'],
    ['<div class="b">篮球基础提高班</div><div class="s">KC2026030102</div>', "篮球", '<span class="tag level">二级</span>',
     "王浩然", "16 周 / 32 课时", '<span class="mono">¥2,160</span>', "18 / 20", '<span class="tag ok">招生中</span>',
     '<a class="link" href="#">编辑</a>'],
    ['<div class="b">篮球精英特训班</div><div class="s">KC2026030103</div>', "篮球", '<span class="tag level">四级</span>',
     "李振宇", "20 周 / 40 课时", '<span class="mono">¥3,200</span>', "12 / 16", '<span class="tag ok">招生中</span>',
     '<a class="link" href="#">编辑</a>'],
    ['<div class="b">游泳初级蛙泳班</div><div class="s">KC2026030201</div>', "游泳", '<span class="tag level">二级</span>',
     "陈思远", "12 周 / 24 课时", '<span class="mono">¥1,440</span>', "18 / 18", '<span class="tag info">已满班</span>',
     '<a class="link" href="#">编辑</a>'],
    ['<div class="b">游泳自由泳进阶</div><div class="s">KC2026030202</div>', "游泳", '<span class="tag level">三级</span>',
     "陈思远", "14 周 / 28 课时", '<span class="mono">¥1,680</span>', "13 / 16", '<span class="tag ok">招生中</span>',
     '<a class="link" href="#">编辑</a>'],
    ['<div class="b">跆拳道白带入门</div><div class="s">KC2026030301</div>', "跆拳道", '<span class="tag level">一级</span>',
     "赵鹏", "12 周 / 24 课时", '<span class="mono">¥1,320</span>', "19 / 20", '<span class="tag ok">招生中</span>',
     '<a class="link" href="#">编辑</a>'],
    ['<div class="b">跆拳道黄带晋级</div><div class="s">KC2026030302</div>', "跆拳道", '<span class="tag level">二级</span>',
     "赵鹏", "14 周 / 28 课时", '<span class="mono">¥1,560</span>', "15 / 18", '<span class="tag ok">招生中</span>',
     '<a class="link" href="#">编辑</a>'],
    ['<div class="b">篮球体能专项班</div><div class="s">KC2026030104</div>', "篮球", '<span class="tag level">三级</span>',
     "王浩然", "10 周 / 20 课时", '<span class="mono">¥1,200</span>', "8 / 22", '<span class="tag warn">即将开班</span>',
     '<a class="link" href="#">编辑</a>'],
]
ORG_COURSES = M.head("课程管理", "机构 / 课程管理 · 课程与级别标准绑定，报名后不可更改级别", '<button class="btn">导出</button><button class="btn primary">新增课程</button>') + (
    '<div class="toolbar"><select class="inp w200"><option>全部项目</option><option>篮球</option><option>游泳</option><option>跆拳道</option></select>'
    '<select class="inp w200"><option>全部级别</option><option>一级</option><option>二级</option><option>三级</option></select>'
    '<input class="inp w240" placeholder="课程名称 / 课程编号" /><button class="btn primary">查询</button><button class="btn">重置</button></div>'
) + M.table(["课程", "项目", "级别", "主教", "周期", "学费", "报名 / 容量", "状态", "操作"], COURSE_ROWS, 10, "1 / 1")
add("org-courses", "课程管理", M.shell("org", "org-courses", "课程管理", ORG_COURSES))


LEVEL_ROWS = [
    ['<span class="tag level">篮球一级</span>', "启蒙班", "原地运球、双手胸前传球、三步上篮分解动作", '<span class="mono">0</span>', '<span class="mono">¥180</span>', "6-9 岁"],
    ['<span class="tag level">篮球二级</span>', "基础班", "行进间运球、变向运球、定点投篮 10 投 5 中", '<span class="mono">24</span>', '<span class="mono">¥200</span>', "7-10 岁"],
    ['<span class="tag level">篮球三级</span>', "提高班", "体前变向、急停跳投、半场三对三战术执行", '<span class="mono">48</span>', '<span class="mono">¥240</span>', "9-12 岁"],
    ['<span class="tag level">篮球四级</span>', "精英班", "全场攻防转换、挡拆配合、罚球命中率 70%", '<span class="mono">72</span>', '<span class="mono">¥280</span>', "10-14 岁"],
    ['<span class="tag level">篮球五级</span>', "竞技班", "实战对抗 30 分钟、战术板复盘、区域联防", '<span class="mono">96</span>', '<span class="mono">¥320</span>', "12-16 岁"],
    ['<span class="tag level">游泳二级</span>', "蛙泳班", "连续蛙泳 25 米、换气节奏稳定", '<span class="mono">20</span>', '<span class="mono">¥220</span>', "6-12 岁"],
    ['<span class="tag level">游泳三级</span>', "自由泳班", "连续自由泳 50 米、触壁转身", '<span class="mono">40</span>', '<span class="mono">¥260</span>', "7-13 岁"],
    ['<span class="tag level">跆拳道二级</span>', "黄带", "太极一章、前踢与横踢定型、礼仪口令", '<span class="mono">24</span>', '<span class="mono">¥200</span>', "6-11 岁"],
]
ORG_LEVELS = M.head("级别标准", "机构 / 级别标准 · 课时达标是考级报名的前置条件", '<button class="btn primary">新增级别</button>') + (
    '<div class="toolbar"><select class="inp w200"><option>全部项目</option><option>篮球</option></select><button class="btn primary">查询</button></div>'
) + M.table(["级别", "级别名", "达标要求", "最低课时", "考级费用", "适龄", "操作"], [r + ['<a class="link" href="#">编辑</a>'] for r in LEVEL_ROWS], 14, "1 / 2") + (
    '<div class="hint"><b>报考校验规则</b>：学员累计课时 ≥ 该级别最低课时，且距上次未通过满 30 天，家长端才显示「可报名」。</div>'
)
add("org-levels", "级别标准", M.shell("org", "org-levels", "级别标准", ORG_LEVELS))


STUDENT_ROWS = [
    ['<div class="b">林一诺</div><div class="s">XY20260301001</div>', "男 · 9 岁", "篮球", '<span class="tag level">三级</span>',
     '<span class="mono">86</span>', "李振宇", "林晓", '<span class="tag ok">在读</span>', '<a class="link" href="#">档案</a>'],
    ['<div class="b">张思远</div><div class="s">XY20260301002</div>', "男 · 8 岁", "游泳", '<span class="tag level">二级</span>',
     '<span class="mono">41</span>', "陈思远", "张岚", '<span class="tag ok">在读</span>', '<a class="link" href="#">档案</a>'],
    ['<div class="b">王梓萱</div><div class="s">XY20260301003</div>', "女 · 10 岁", "跆拳道", '<span class="tag level">三级</span>',
     '<span class="mono">78</span>', "赵鹏", "王敏", '<span class="tag ok">在读</span>', '<a class="link" href="#">档案</a>'],
    ['<div class="b">陈可欣</div><div class="s">XY20260301004</div>', "女 · 7 岁", "游泳", '<span class="tag level">一级</span>',
     '<span class="mono">18</span>', "周敏", "陈静", '<span class="tag ok">在读</span>', '<a class="link" href="#">档案</a>'],
    ['<div class="b">刘子墨</div><div class="s">XY20260301005</div>', "男 · 11 岁", "篮球", '<span class="tag level">二级</span>',
     '<span class="mono">52</span>', "王浩然", "刘洋", '<span class="tag ok">在读</span>', '<a class="link" href="#">档案</a>'],
    ['<div class="b">赵梓涵</div><div class="s">XY20260301006</div>', "女 · 9 岁", "跆拳道", '<span class="tag level">二级</span>',
     '<span class="mono">46</span>', "孙雅琴", "赵蕾", '<span class="tag ok">在读</span>', '<a class="link" href="#">档案</a>'],
    ['<div class="b">黄雨桐</div><div class="s">XY20260301007</div>', "女 · 6 岁", "篮球", '<span class="tag level">一级</span>',
     '<span class="mono">12</span>', "何俊", "黄伟", '<span class="tag warn">课时不足</span>', '<a class="link" href="#">档案</a>'],
    ['<div class="b">周子轩</div><div class="s">XY20260301008</div>', "男 · 12 岁", "游泳", '<span class="tag level">三级</span>',
     '<span class="mono">69</span>', "陈思远", "周婷", '<span class="tag ok">在读</span>', '<a class="link" href="#">档案</a>'],
]
ORG_STUDENTS = M.head("学员档案", "机构 / 学员档案 · 建档后由教练带训、家长查看", '<button class="btn">导出名单</button><button class="btn primary">学员建档</button>') + (
    '<div class="toolbar"><input class="inp w240" placeholder="姓名 / 学员编号" /><select class="inp w200"><option>全部项目</option><option>篮球</option></select>'
    '<select class="inp w200"><option>全部级别</option><option>一级</option><option>二级</option><option>三级</option></select>'
    '<select class="inp w200"><option>全部教练</option><option>李振宇</option></select><button class="btn primary">查询</button><button class="btn">重置</button></div>'
) + M.table(["学员", "性别 / 年龄", "项目", "当前级别", "累计课时", "教练", "家长", "状态", "操作"], STUDENT_ROWS, 486, "1 / 49")
add("org-students", "学员档案", M.shell("org", "org-students", "学员档案", ORG_STUDENTS))


ENROLL_ROWS = [
    ['<div class="b">BM20260901003</div><div class="s">2026-09-01 10:22</div>', "林一诺", "篮球基础提高班", '<span class="mono">¥2,160</span>', '<span class="tag ok">已通过</span>', "2026-09-02", '<a class="link" href="#">详情</a>'],
    ['<div class="b">BM20260903007</div><div class="s">2026-09-03 16:40</div>', "张思远", "游泳自由泳进阶", '<span class="mono">¥1,680</span>', '<span class="tag ok">已通过</span>', "2026-09-03", '<a class="link" href="#">详情</a>'],
    ['<div class="b">BM20261012001</div><div class="s">2026-10-12 09:05</div>', "王梓萱", "跆拳道绿带实战", '<span class="mono">¥1,800</span>', '<span class="tag warn">待审核</span>', "—", '<a class="link" href="#">审核</a>'],
    ['<div class="b">BM20261015002</div><div class="s">2026-10-15 14:18</div>', "陈可欣", "游泳初级蛙泳班", '<span class="mono">¥1,440</span>', '<span class="tag ok">已通过</span>', "2026-10-15", '<a class="link" href="#">详情</a>'],
    ['<div class="b">BM20261021005</div><div class="s">2026-10-21 19:32</div>', "刘子墨", "篮球体能专项班", '<span class="mono">¥1,200</span>', '<span class="tag warn">待审核</span>', "—", '<a class="link" href="#">审核</a>'],
    ['<div class="b">BM20261023006</div><div class="s">2026-10-23 08:47</div>', "赵梓涵", "跆拳道黄带晋级", '<span class="mono">¥1,560</span>', '<span class="tag bad">已驳回</span>', "—", '<a class="link" href="#">详情</a>'],
]
ORG_ENROLLS = M.head("课程报名", "机构 / 课程报名 · 审核通过后写入课时账户", "") + (
    '<div class="toolbar"><input class="inp w240" placeholder="报名号 / 学员姓名" /><select class="inp w200"><option>全部状态</option><option>待审核</option><option>已通过</option><option>已驳回</option></select>'
    '<button class="btn primary">查询</button><button class="btn">重置</button></div>'
) + M.table(["报名号 / 时间", "学员", "课程", "学费", "状态", "审核时间", "操作"], ENROLL_ROWS, 137, "1 / 14")
add("org-enrolls", "课程报名", M.shell("org", "org-enrolls", "课程报名", ORG_ENROLLS))


CLOG_ROWS = [
    ['2026-11-01 18:00', "林一诺", "篮球基础提高班", '<span class="mono">2.0</span>', "体前变向、急停跳投", "变向重心还偏高，下周加练低重心运球。", "李振宇"],
    ['2026-11-01 17:00', "张思远", "游泳自由泳进阶", '<span class="mono">1.5</span>', "划手入水点、六次打腿", "换气时抬头过高，已纠正为侧转换气。", "陈思远"],
    ['2026-10-31 18:30', "王梓萱", "跆拳道绿带实战", '<span class="mono">2.0</span>', "横踢、组合步法", "横踢收腿速度明显加快，实战意识提升。", "孙雅琴"],
    ['2026-10-31 16:00', "刘子墨", "篮球体能专项班", '<span class="mono">1.5</span>', "折返跑、核心力量", "折返跑成绩 18.6s，比上月快 1.2s。", "王浩然"],
    ['2026-10-30 18:30', "林一诺", "篮球基础提高班", '<span class="mono">2.0</span>', "半场三对三", "传球选择合理，防守脚步需加强。", "李振宇"],
    ['2026-10-30 17:30', "周子轩", "游泳混合泳提高", '<span class="mono">1.5</span>', "蝶泳划手、转身", "转身贴壁不够，单独加练 10 组。", "陈思远"],
]
ORG_CLOGS = M.head("上课记录", "机构 / 上课记录 · 教练打卡后实时累加学员课时", '<button class="btn">导出课时表</button>') + (
    '<div class="toolbar"><input class="inp w168" type="date" value="2026-11-01" /><select class="inp w200"><option>全部教练</option><option>李振宇</option></select>'
    '<select class="inp w200"><option>全部项目</option><option>篮球</option></select><input class="inp w240" placeholder="学员姓名" /><button class="btn primary">查询</button></div>'
) + M.table(["上课时间", "学员", "课程", "课时", "技能点", "教练评语", "教练"], CLOG_ROWS, 1284, "1 / 129")
add("org-logs-course", "上课记录", M.shell("org", "org-logs-course", "上课记录", ORG_CLOGS))


EXAM_ROWS = [
    ['<div class="b">KJ20261115001</div><div class="s">篮球四级</div>', "2026-11-15 09:00", "城东馆 · 1 号场", '<span class="mono">12 / 20</span>', "李振宇（主考）", '<span class="tag warn">报名中</span>', '<a class="link" href="#">编辑</a>'],
    ['<div class="b">KJ20261108002</div><div class="s">跆拳道三级</div>', "2026-11-08 14:00", "锦江馆 · 品势区", '<span class="mono">21 / 28</span>', "赵鹏（主考）", '<span class="tag warn">报名中</span>', '<a class="link" href="#">编辑</a>'],
    ['<div class="b">KJ20261206003</div><div class="s">跆拳道四级</div>', "2026-12-06 09:30", "锦江馆 · 品势区", '<span class="mono">3 / 18</span>', "孙雅琴（主考）", '<span class="tag info">未开始</span>', '<a class="link" href="#">编辑</a>'],
    ['<div class="b">KJ20261018004</div><div class="s">篮球三级</div>', "2026-10-18 09:00", "城东馆 · 1 号场", '<span class="mono">30 / 30</span>', "李振宇（主考）", '<span class="tag ok">已结束</span>', '<a class="link" href="#">成绩</a>'],
    ['<div class="b">KJ20261025005</div><div class="s">游泳二级</div>', "2026-10-25 10:00", "高新馆 · 泳池 A", '<span class="mono">24 / 24</span>', "陈思远（主考）", '<span class="tag ok">已结束</span>', '<a class="link" href="#">成绩</a>'],
    ['<div class="b">KJ20260920006</div><div class="s">游泳一级</div>', "2026-09-20 10:00", "高新馆 · 泳池 B", '<span class="mono">26 / 26</span>', "周敏（主考）", '<span class="tag ok">已结束</span>', '<a class="link" href="#">成绩</a>'],
    ['<div class="b">KJ20260816007</div><div class="s">篮球二级</div>', "2026-08-16 09:00", "城东馆 · 2 号场", '<span class="mono">28 / 30</span>', "王浩然（主考）", '<span class="tag ok">已结束</span>', '<a class="link" href="#">成绩</a>'],
]
ORG_EXAMS = M.head("考级安排", "机构 / 考级安排 · 按项目与级别安排场次、名额与主考", '<button class="btn primary">新增场次</button>') + (
    '<div class="toolbar"><select class="inp w200"><option>全部项目</option><option>篮球</option></select><select class="inp w200"><option>全部状态</option><option>报名中</option><option>已结束</option></select>'
    '<input class="inp w168" type="date" /><button class="btn primary">查询</button></div>'
) + M.table(["场次 / 级别", "考试时间", "地点", "报名 / 名额", "主考", "状态", "操作"], EXAM_ROWS, 10, "1 / 1") + (
    '<div class="hint"><b>名额规则</b>：报名人数达到名额后自动关闭报名；通过名单确认后由机构统一生成电子证书。</div>'
)
add("org-exams", "考级安排", M.shell("org", "org-exams", "考级安排", ORG_EXAMS))


APPLY_ROWS = [
    ['<div class="b">KB202610180012</div><div class="s">2026-10-03 11:20</div>', "林一诺", "篮球三级 · 2026-10-18", '<span class="mono">¥240</span>', '<span class="tag ok">已缴费</span>', '<span class="tag ok">已通过</span>', '<a class="link" href="#">成绩</a>'],
    ['<div class="b">KB202610250009</div><div class="s">2026-10-09 15:32</div>', "张思远", "游泳二级 · 2026-10-25", '<span class="mono">¥220</span>', '<span class="tag ok">已缴费</span>', '<span class="tag bad">未通过</span>', '<a class="link" href="#">成绩</a>'],
    ['<div class="b">KB202611080004</div><div class="s">2026-10-28 20:14</div>', "王梓萱", "跆拳道三级 · 2026-11-08", '<span class="mono">¥240</span>', '<span class="tag warn">待缴费</span>', '<span class="tag info">待考试</span>', '<a class="link" href="#">催缴</a>'],
    ['<div class="b">KB202611150007</div><div class="s">2026-10-30 09:41</div>', "刘子墨", "篮球四级 · 2026-11-15", '<span class="mono">¥280</span>', '<span class="tag ok">已缴费</span>', '<span class="tag info">待考试</span>', '<a class="link" href="#">详情</a>'],
    ['<div class="b">KB202611080011</div><div class="s">2026-11-01 08:12</div>', "赵梓涵", "跆拳道三级 · 2026-11-08", '<span class="mono">¥240</span>', '<span class="tag warn">待缴费</span>', '<span class="tag info">待考试</span>', '<a class="link" href="#">催缴</a>'],
    ['<div class="b">KB202612060002</div><div class="s">2026-11-01 10:05</div>', "周子轩", "跆拳道四级 · 2026-12-06", '<span class="mono">¥280</span>', '<span class="tag ok">已缴费</span>', '<span class="tag info">待考试</span>', '<a class="link" href="#">详情</a>'],
]
ORG_APPLIES = M.head("考级报名", "机构 / 考级报名 · 查看报考校验结果与缴费状态", '<button class="btn">导出缴费表</button>') + (
    '<div class="toolbar"><select class="inp w200"><option>全部场次</option><option>篮球三级</option></select><select class="inp w200"><option>全部缴费状态</option><option>待缴费</option><option>已缴费</option></select>'
    '<input class="inp w240" placeholder="报名号 / 学员姓名" /><button class="btn primary">查询</button></div>'
) + M.table(["报名号 / 时间", "学员", "场次", "费用", "缴费", "考试结果", "操作"], APPLY_ROWS, 96, "1 / 10")
add("org-applies", "考级报名", M.shell("org", "org-applies", "考级报名", ORG_APPLIES))


RESULT_ROWS = [
    ['<div class="b">林一诺</div><div class="s">篮球三级 · 2026-10-18</div>', '<span class="mono">87.5</span>', '<span class="tag ok">通过</span>', "JS-2026-0182", '<span class="tag ok">已发证</span>', '<a class="link" href="#">证书</a>'],
    ['<div class="b">张思远</div><div class="s">游泳二级 · 2026-10-25</div>', '<span class="mono">56.0</span>', '<span class="tag bad">未通过</span>', "—", '<span class="tag info">未发证</span>', '<a class="link" href="#">重考</a>'],
    ['<div class="b">王梓萱</div><div class="s">跆拳道三级 · 2026-11-08</div>', '<span class="mono">—</span>', '<span class="tag warn">待评定</span>', "—", '<span class="tag info">未发证</span>', '<a class="link" href="#">录入</a>'],
    ['<div class="b">陈可欣</div><div class="s">游泳一级 · 2026-09-20</div>', '<span class="mono">91.0</span>', '<span class="tag ok">通过</span>', "JS-2026-0158", '<span class="tag ok">已发证</span>', '<a class="link" href="#">证书</a>'],
    ['<div class="b">刘子墨</div><div class="s">篮球四级 · 2026-11-15</div>', '<span class="mono">—</span>', '<span class="tag warn">待评定</span>', "—", '<span class="tag info">未发证</span>', '<a class="link" href="#">录入</a>'],
    ['<div class="b">周子轩</div><div class="s">游泳三级 · 2026-05-17</div>', '<span class="mono">78.5</span>', '<span class="tag ok">通过</span>', "JS-2026-0087", '<span class="tag ok">已发证</span>', '<a class="link" href="#">证书</a>'],
]
ORG_RESULTS = M.head("成绩录入", "机构 / 成绩录入 · 60 分及以上判定通过，通过后可生成证书", '<button class="btn accent">批量录入</button>') + M.table(
    ["学员 / 场次", "得分", "判定", "证书编号", "证书", "操作"], RESULT_ROWS, 58, "1 / 6") + (
    '<div class="hint"><b>不通过规则</b>：成绩低于 60 分判定未通过，系统记录考核日期，30 天内该级别不可再次报名。</div>'
)
add("org-results", "成绩录入", M.shell("org", "org-results", "成绩录入", ORG_RESULTS))


CERT_ROWS = [
    ['<div class="b">JS-2026-0182</div><div class="s">2026-10-20 生成</div>', "林一诺", "篮球三级", '<span class="mono">87.5</span>', '<span class="tag ok">已发证</span>', "2026-10-20", '<a class="link" href="#">下载</a>'],
    ['<div class="b">JS-2026-0158</div><div class="s">2026-09-22 生成</div>', "陈可欣", "游泳一级", '<span class="mono">91.0</span>', '<span class="tag ok">已发证</span>', "2026-09-22", '<a class="link" href="#">下载</a>'],
    ['<div class="b">JS-2026-0087</div><div class="s">2026-05-19 生成</div>', "周子轩", "游泳三级", '<span class="mono">78.5</span>', '<span class="tag ok">已发证</span>', "2026-05-19", '<a class="link" href="#">下载</a>'],
    ['<div class="b">JS-2026-0143</div><div class="s">2026-08-18 生成</div>', "王梓萱", "跆拳道二级", '<span class="mono">82.0</span>', '<span class="tag ok">已发证</span>', "2026-08-18", '<a class="link" href="#">下载</a>'],
    ['<div class="b">JS-2026-0121</div><div class="s">2026-07-14 生成</div>', "刘子墨", "篮球二级", '<span class="mono">74.0</span>', '<span class="tag ok">已发证</span>', "2026-07-14", '<a class="link" href="#">下载</a>'],
]
ORG_CERTS = M.head("证书管理", "机构 / 证书管理 · 证书编号唯一，可对外在线验真", '<button class="btn">验真查询</button>') + (
    '<div class="toolbar"><input class="inp w240" placeholder="证书编号 / 学员姓名" /><select class="inp w200"><option>全部项目</option><option>篮球</option></select>'
    '<button class="btn primary">查询</button><button class="btn">重置</button></div>'
) + M.table(["证书编号", "学员", "级别", "得分", "状态", "发证日期", "操作"], CERT_ROWS, 42, "1 / 5") + (
    '<div class="hint"><b>验真入口</b>：/api/cert/verify/{证书编号}，返回学员姓名、项目级别、得分、发证日期与机构名称。</div>'
)
add("org-certs", "证书管理", M.shell("org", "org-certs", "证书管理", ORG_CERTS))


COACH_ROWS = [
    ['<div class="b">李振宇</div><div class="s">CO2026010101</div>', "篮球", "5 年", '<span class="mono">42</span>', '<span class="mono">86</span>', '<span class="mono">89.5%</span>', "城东馆", '<span class="tag ok">在职</span>'],
    ['<div class="b">陈思远</div><div class="s">CO2026010102</div>', "游泳", "6 年", '<span class="mono">36</span>', '<span class="mono">78</span>', '<span class="mono">91.2%</span>', "高新馆", '<span class="tag ok">在职</span>'],
    ['<div class="b">赵鹏</div><div class="s">CO2026010103</div>', "跆拳道", "7 年", '<span class="mono">31</span>', '<span class="mono">72</span>', '<span class="mono">85.4%</span>', "锦江馆", '<span class="tag ok">在职</span>'],
    ['<div class="b">王浩然</div><div class="s">CO2026010104</div>', "篮球", "3 年", '<span class="mono">28</span>', '<span class="mono">64</span>', '<span class="mono">79.8%</span>', "城东馆", '<span class="tag ok">在职</span>'],
    ['<div class="b">周敏</div><div class="s">CO2026010105</div>', "游泳", "4 年", '<span class="mono">24</span>', '<span class="mono">58</span>', '<span class="mono">88.0%</span>', "高新馆", '<span class="tag ok">在职</span>'],
    ['<div class="b">孙雅琴</div><div class="s">CO2026010106</div>', "跆拳道", "3 年", '<span class="mono">22</span>', '<span class="mono">46</span>', '<span class="mono">83.1%</span>', "锦江馆", '<span class="tag ok">在职</span>'],
]
ORG_COACHES = M.head("教练管理", "机构 / 教练管理 · 带训量与考级通过率按月统计", '<button class="btn primary">新增教练</button>') + (
    '<div class="toolbar"><select class="inp w200"><option>全部项目</option><option>篮球</option></select><input class="inp w240" placeholder="教练姓名" /><button class="btn primary">查询</button></div>'
) + M.table(["教练", "项目", "教龄", "在训学员", "近 30 天课时", "考级通过率", "驻馆", "状态"], COACH_ROWS, 8, "1 / 1")
add("org-coaches", "教练管理", M.shell("org", "org-coaches", "教练管理", ORG_COACHES))


NOTICE_ROWS = [
    ['<div class="b">2026 秋季考级安排与报名须知</div><div class="s">面向家长 · 已发布</div>', "全体", '<span class="tag ok">已发布</span>', "2026-10-08 09:00", "周芸", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">11 月 8 日跆拳道考级场次调整通知</div><div class="s">锦江馆 · 已发布</div>', "家长", '<span class="tag ok">已发布</span>', "2026-10-26 16:20", "周芸", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">教练评语填写规范（内部）</div><div class="s">含技能点命名约定 · 已发布</div>', "教练", '<span class="tag ok">已发布</span>', "2026-09-28 10:00", "周芸", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">国庆假期场馆开放时间</div><div class="s">三馆通用 · 已下线</div>', "全体", '<span class="tag info">已下线</span>', "2026-09-25 14:30", "周芸", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">游泳馆水质检测结果公示（10 月）</div><div class="s">草稿 · 待发布</div>', "全体", '<span class="tag warn">草稿</span>', "—", "周芸", '<a class="link" href="#">发布</a>'],
]
ORG_NOTICES = M.head("公告管理", "机构 / 公告管理 · 按角色定向推送", '<button class="btn primary">新建公告</button>') + M.table(
    ["标题", "推送对象", "状态", "发布时间", "创建人", "操作"], NOTICE_ROWS, 18, "1 / 2")
add("org-notices", "公告管理", M.shell("org", "org-notices", "公告管理", ORG_NOTICES))


USER_ROWS = [
    ['<div class="b">org01</div><div class="s">周芸</div>', "机构管理员", "13800000000", '<span class="tag ok">正常</span>', "2026-11-02 09:12", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">coach01</div><div class="s">李振宇</div>', "教练", "13800000011", '<span class="tag ok">正常</span>', "2026-11-02 08:40", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">coach02</div><div class="s">陈思远</div>', "教练", "13800000012", '<span class="tag ok">正常</span>', "2026-11-01 18:05", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">coach03</div><div class="s">赵鹏</div>', "教练", "13800000013", '<span class="tag ok">正常</span>', "2026-11-01 17:22", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">parent01</div><div class="s">林晓</div>', "家长", "13800000021", '<span class="tag ok">正常</span>', "2026-11-02 07:58", '<a class="link" href="#">编辑</a>'],
    ['<div class="b">parent02</div><div class="s">张岚</div>', "家长", "13800000022", '<span class="tag warn">禁用</span>', "2026-10-30 20:11", '<a class="link" href="#">编辑</a>'],
]
ORG_USERS = M.head("用户管理", "机构 / 用户管理 · 三类角色共用账号表", '<button class="btn primary">新增用户</button>') + (
    '<div class="toolbar"><input class="inp w240" placeholder="账号 / 姓名" /><select class="inp w200"><option>全部角色</option><option>机构</option><option>教练</option><option>家长</option></select>'
    '<button class="btn primary">查询</button></div>'
) + M.table(["账号", "角色", "手机号", "状态", "最后登录", "操作"], USER_ROWS, 64, "1 / 7")
add("org-users", "用户管理", M.shell("org", "org-users", "用户管理", ORG_USERS))


ORG_ROLES = M.head("角色权限", "机构 / 角色权限 · 为角色分配菜单与按钮权限", '<button class="btn primary">保存权限</button>') + M.two_col(
    M.card("角色列表", "3 个内置角色", '<div class="tree">' + "".join(
        f'<div style="{"background:#e6f0ed" if i == 0 else ""}"><span class="cb on">✓</span>{n}</div>'
        for i, n in enumerate(["机构管理员（ORG）", "教练（COACH）", "家长（PARENT）"])) + "</div>"),
    M.card("菜单权限 · 机构管理员", "勾选后该角色登录可见", '<div class="tree">' + "".join(
        f'<div><span class="cb on">✓</span>{n}</div>' if lvl == 1 else f'<div class="l2"><span class="cb on">✓</span>{n}</div>'
        for n, lvl in [("教学运营", 1), ("运营总览", 2), ("课程管理", 2), ("级别标准", 2),
                       ("学员与课时", 1), ("学员档案", 2), ("课程报名", 2), ("上课记录", 2),
                       ("考级与证书", 1), ("考级安排", 2), ("考级报名", 2), ("成绩录入", 2), ("证书管理", 2),
                       ("机构设置", 1), ("教练管理", 2), ("公告管理", 2), ("用户管理", 2), ("角色权限", 2), ("操作日志", 2)]) + "</div>")
)
add("org-roles", "角色权限", M.shell("org", "org-roles", "角色权限", ORG_ROLES))


ORG_MENUS = M.head("菜单管理", "机构 / 菜单管理 · 维护菜单树与路由地址（菜单管理本身不外露）", '<button class="btn primary">新增菜单</button>') + M.table(
    ["菜单名称", "上级", "路由地址", "图标", "排序", "可见", "操作"],
    [["运营总览", "教学运营", "/org/dashboard", "odometer", "1", '<span class="tag ok">显示</span>', '<a class="link" href="#">编辑</a>'],
     ["课程管理", "教学运营", "/org/courses", "book", "2", '<span class="tag ok">显示</span>', '<a class="link" href="#">编辑</a>'],
     ["级别标准", "教学运营", "/org/levels", "medal", "3", '<span class="tag ok">显示</span>', '<a class="link" href="#">编辑</a>'],
     ["学员档案", "学员与课时", "/org/students", "user", "4", '<span class="tag ok">显示</span>', '<a class="link" href="#">编辑</a>'],
     ["成绩录入", "考级与证书", "/org/results", "target", "9", '<span class="tag ok">显示</span>', '<a class="link" href="#">编辑</a>'],
     ["操作日志", "机构设置", "/org/logs", "document", "16", '<span class="tag ok">显示</span>', '<a class="link" href="#">编辑</a>']],
    18, "1 / 2")
add("org-menus", "菜单管理", M.shell("org", "org-menus", "菜单管理", ORG_MENUS))


LOG_ROWS = [
    ['2026-11-02 11:12', "周芸", "考级报名", "确认缴费（KB202611080004）", "PUT /api/org/applies/34/confirm-pay", "127.0.0.1", '<span class="mono">36ms</span>'],
    ['2026-11-02 10:48', "周芸", "成绩录入", "录入成绩（跆拳道三级）", "POST /api/org/results", "127.0.0.1", '<span class="mono">52ms</span>'],
    ['2026-11-02 09:30', "李振宇", "上课打卡", "新增上课记录（林一诺 2.0 课时）", "POST /api/coach/course-log", "127.0.0.1", '<span class="mono">41ms</span>'],
    ['2026-11-01 20:05', "周芸", "证书管理", "生成电子证书（JS-2026-0182）", "POST /api/org/certs", "127.0.0.1", '<span class="mono">188ms</span>'],
    ['2026-11-01 18:22', "陈思远", "上课打卡", "新增上课记录（周子轩 1.5 课时）", "POST /api/coach/course-log", "127.0.0.1", '<span class="mono">39ms</span>'],
]
ORG_LOGS = M.head("操作日志", "机构 / 操作日志 · AOP 统一记录后台写操作", "") + (
    '<div class="toolbar"><input class="inp w168" type="date" value="2026-11-02" /><select class="inp w200"><option>全部模块</option><option>考级报名</option><option>成绩录入</option></select>'
    '<input class="inp w240" placeholder="操作人 / 关键字" /><button class="btn primary">查询</button><button class="btn">重置</button></div>'
) + M.table(["时间", "操作人", "模块", "操作", "请求", "IP", "耗时"], LOG_ROWS, 326, "1 / 33")
add("org-logs", "操作日志", M.shell("org", "org-logs", "操作日志", ORG_LOGS))


# ============================ 教练工作台 ============================

COACH_DASH = M.head("教练工作台", "教练 / 工作台 · 今日 3 节课 · 城东馆", '<button class="btn primary">开始点名</button>') + M.stats([
    ("我的学员", "42", "人"), ("今日课程", "3", "节", "acc"), ("待填评语", "5", "条", "gold"),
    ("待评定考级", "8", "人", "green"), ("本月课时", "86", "课时"), ("本月通过率", "89.5", "%", "green"),
], 6) + '<div class="chart-row" style="grid-template-columns:1.4fr 1fr 1fr">' + M.card(
    "我的课时趋势", "近 6 个月，单位课时", M.line_chart(["5月", "6月", "7月", "8月", "9月", "10月"], [64, 71, 78, 66, 82, 86], "#15564a")
) + M.card("学员级别分布", "篮球 · 42 人", M.donut([("一级", 12), ("二级", 14), ("三级", 10), ("四级", 6)], "42")) + M.card(
    "考级通过率", "近 6 场", M.bar_chart(["6月", "7月", "8月", "9月", "10月", "11月"], [80, 84, 78, 90, 86, 92], "#ef7c34")
) + "</div>" + M.card("今日课程", "2026-11-02 周一", M.table(
    ["时间", "课程", "场馆", "应到", "已点名", "状态"],
    [["16:00-18:00", "篮球启蒙周末班", "城东馆 · 1 号场", "21", "21", '<span class="tag ok">已完成</span>'],
     ["18:00-20:00", "篮球基础提高班", "城东馆 · 1 号场", "18", "0", '<span class="tag warn">待点名</span>'],
     ["19:00-20:30", "篮球体能专项班", "城东馆 · 2 号场", "8", "0", '<span class="tag info">未开始</span>']], 3, "1 / 1"))
add("coach-dashboard", "教练工作台", M.shell("coach", "coach-dashboard", "工作台", COACH_DASH))


COACH_STUDENTS = M.head("我的学员", "教练 / 我的学员 · 42 人 · 篮球", '<button class="btn">导出名单</button>') + (
    '<div class="toolbar"><input class="inp w240" placeholder="学员姓名" /><select class="inp w200"><option>全部级别</option><option>一级</option><option>二级</option><option>三级</option></select>'
    '<select class="inp w200"><option>全部课程</option><option>篮球启蒙周末班</option></select><button class="btn primary">查询</button></div>'
) + M.table(["学员", "年龄", "当前级别", "累计课时", "距下一级", "本周出勤", "最近评语", "操作"], [
    ['<div class="b">林一诺</div><div class="s">XY20260301001</div>', "9 岁", '<span class="tag level">三级</span>', '<span class="mono">86</span>', '<span class="mono">10</span>', "2 / 2", "变向重心还偏高", '<a class="link" href="#">评语</a>'],
    ['<div class="b">刘子墨</div><div class="s">XY20260301005</div>', "11 岁", '<span class="tag level">二级</span>', '<span class="mono">52</span>', '<span class="mono">44</span>', "1 / 2", "折返跑成绩提升明显", '<a class="link" href="#">评语</a>'],
    ['<div class="b">黄雨桐</div><div class="s">XY20260301007</div>', "6 岁", '<span class="tag level">一级</span>', '<span class="mono">12</span>', '<span class="mono">12</span>', "2 / 2", "球感好，注意力需引导", '<a class="link" href="#">评语</a>'],
    ['<div class="b">徐子豪</div><div class="s">XY20260301012</div>', "10 岁", '<span class="tag level">三级</span>', '<span class="mono">74</span>', '<span class="mono">22</span>', "0 / 2", "请病假，注意恢复", '<a class="link" href="#">评语</a>'],
    ['<div class="b">马嘉懿</div><div class="s">XY20260301015</div>', "8 岁", '<span class="tag level">二级</span>', '<span class="mono">38</span>', '<span class="mono">58</span>', "2 / 2", "投篮姿势已纠正", '<a class="link" href="#">评语</a>'],
], 42, "1 / 5")
add("coach-students", "我的学员", M.shell("coach", "coach-students", "我的学员", COACH_STUDENTS))


CHECKIN = M.head("上课打卡", "教练 / 上课打卡 · 点名后自动累加课时", '<button class="btn primary">提交点名</button>') + (
    M.card("课程信息", "2026-11-02 18:00-20:00", '<div class="kv">'
           '<div class="k">课程</div><div>篮球基础提高班（二级 · 16 周）</div>'
           '<div class="k">场馆</div><div>城东馆 · 1 号场</div>'
           '<div class="k">应到人数</div><div>18 人</div>'
           '<div class="k">本次课时</div><div><input class="inp w168" value="2.0" /> 课时 / 人</div>'
           '<div class="k">技能点</div><div><input class="inp w240" value="体前变向、急停跳投" style="width:420px;min-width:0" /></div>'
           '</div>')
) + '<div style="height:14px"></div>' + M.table(
    ["学员", "当前级别", "累计课时", "本周出勤", "点名", "评语"],
    [['<div class="b">林一诺</div><div class="s">XY20260301001</div>', '<span class="tag level">三级</span>', '<span class="mono">86</span>', "2 / 2", '<span class="tag ok">出勤</span>', '<input class="inp" style="min-width:0;width:100%" value="变向重心还偏高，加练低重心运球" />'],
     ['<div class="b">刘子墨</div><div class="s">XY20260301005</div>', '<span class="tag level">二级</span>', '<span class="mono">52</span>', "1 / 2", '<span class="tag ok">出勤</span>', '<input class="inp" style="min-width:0;width:100%" value="折返跑成绩提升明显" />'],
     ['<div class="b">徐子豪</div><div class="s">XY20260301012</div>', '<span class="tag level">三级</span>', '<span class="mono">74</span>', "0 / 2", '<span class="tag bad">请假</span>', '<input class="inp" style="min-width:0;width:100%" value="病假，本周补课一次" />'],
     ['<div class="b">马嘉懿</div><div class="s">XY20260301015</div>', '<span class="tag level">二级</span>', '<span class="mono">38</span>', "2 / 2", '<span class="tag ok">出勤</span>', '<input class="inp" style="min-width:0;width:100%" value="投篮姿势已纠正，命中率 6/10" />']],
    18, "1 / 2") + '<div class="hint"><b>说明</b>：请假学员不计课时，仍保留一条出勤记录；提交后家长端「课时记录」立即可见。</div>'
add("coach-checkin", "上课打卡", M.shell("coach", "coach-checkin", "上课打卡", CHECKIN))


SCORING = M.head("考级评定", "教练 / 考级评定 · 60 分及以上判定通过", '<button class="btn accent">提交评定</button>') + (
    M.card("场次信息", "篮球四级 · 2026-11-15 09:00", '<div class="kv">'
           '<div class="k">场次</div><div>KJ20261115001 · 城东馆 1 号场</div>'
           '<div class="k">主考</div><div>李振宇</div>'
           '<div class="k">报考人数</div><div>12 / 20</div>'
           '<div class="k">评定规则</div><div>按达标要求逐项评分，总分 100，60 分通过</div>'
           '</div>')
) + '<div style="height:14px"></div>' + M.table(
    ["学员", "累计课时", "达标要求核对", "得分", "判定"],
    [['<div class="b">林一诺</div><div class="s">篮球三级 → 四级</div>', '<span class="mono">86</span>', '<span class="tag ok">课时达标</span>',
      '<input class="inp" style="min-width:0;width:88px" value="87.5" />', '<span class="tag ok">通过</span>'],
     ['<div class="b">刘子墨</div><div class="s">篮球二级 → 三级</div>', '<span class="mono">52</span>', '<span class="tag ok">课时达标</span>',
      '<input class="inp" style="min-width:0;width:88px" value="—" />', '<span class="tag warn">待评定</span>'],
     ['<div class="b">马嘉懿</div><div class="s">篮球二级 → 三级</div>', '<span class="mono">38</span>', '<span class="tag bad">课时未达标</span>',
      '<input class="inp" style="min-width:0;width:88px" value="—" />', '<span class="tag info">不可评定</span>']],
    12, "1 / 2") + '<div class="hint"><b>说明</b>：课时未达标的学员不进入评定名单；提交后系统自动生成证书编号，由机构确认发证。</div>'
add("coach-scoring", "考级评定", M.shell("coach", "coach-scoring", "考级评定", SCORING))


# ============================ 家长门户 ============================

PARENT_HOME = """
<div class="hero"><span class="badge">2026 秋季学期 · 第 10 周</span>
<h1>林一诺，篮球三级<br/>本周再上 2 节课就满 88 课时</h1>
<p>距篮球四级报考门槛还差 10 课时，教练建议 11 月中旬参加城东馆场次。</p>
<div class="nums"><div><b>86</b><span>累计课时</span></div><div><b>三级</b><span>当前级别</span></div><div><b>3</b><span>已获证书</span></div><div><b>2/2</b><span>本周出勤</span></div></div></div>
<div class="sec-title"><h3>我的孩子</h3><a class="link" href="parent-growth.html">查看成长档案 ›</a></div>
<div class="kpi">
  <div class="card" style="display:flex;gap:12px;align-items:center"><div class="avatar" style="width:44px;height:44px;font-size:16px">诺</div><div><div class="b">林一诺</div><div class="sub">篮球 · 三级 · 李振宇</div></div></div>
  <div class="card"><div class="sub">最近一次课</div><div class="b" style="margin-top:4px">11-01 · 体前变向、急停跳投</div></div>
  <div class="card"><div class="sub">下次考级</div><div class="b" style="margin-top:4px">2026-11-15 · 篮球四级</div></div>
  <div class="card"><div class="sub">待办</div><div class="b" style="margin-top:4px;color:#c08a1e">1 笔报名待缴费</div></div>
</div>
<div class="sec-title"><h3>推荐课程</h3><a class="link" href="parent-courses.html">全部课程 ›</a></div>
<div class="course-grid">
  <div class="course-card"><div class="course-cover"><span class="tagline tag brand">热门</span>课程封面 · 篮球精英特训班</div><div class="bd"><h4>篮球精英特训班</h4><div class="meta">李振宇 · 城东馆 · 20 周 40 课时</div><div class="meta" style="margin-top:6px">适合三级以上学员，强化全场攻防与战术执行</div></div><div class="ft"><span class="price">¥3,200</span><button class="btn sm primary">查看详情</button></div></div>
  <div class="course-card"><div class="course-cover"><span class="tagline tag ok">剩余 2 席</span>课程封面 · 篮球体能专项班</div><div class="bd"><h4>篮球体能专项班</h4><div class="meta">王浩然 · 城东馆 · 10 周 20 课时</div><div class="meta" style="margin-top:6px">折返跑、核心力量与弹跳训练，配合主课提升对抗</div></div><div class="ft"><span class="price">¥1,200</span><button class="btn sm">立即报名</button></div></div>
  <div class="course-card"><div class="course-cover">课程封面 · 游泳自由泳进阶</div><div class="bd"><h4>游泳自由泳进阶</h4><div class="meta">陈思远 · 高新馆 · 14 周 28 课时</div><div class="meta" style="margin-top:6px">适合已掌握蛙泳的学员，目标连续自由泳 50 米</div></div><div class="ft"><span class="price">¥1,680</span><button class="btn sm">立即报名</button></div></div>
</div>
<div class="sec-title"><h3>最新公告</h3><a class="link" href="parent-notices.html">更多 ›</a></div>
<div class="card">
  <div class="notice-item"><div class="d"><b>08</b>10月</div><div><div class="b">2026 秋季考级安排与报名须知</div><div class="sub">考级报名需满足课时要求，报名后 48 小时内完成缴费</div></div></div>
  <div class="notice-item"><div class="d"><b>26</b>10月</div><div><div class="b">11 月 8 日跆拳道考级场次调整通知</div><div class="sub">锦江馆品势区，签到时间提前至 13:30</div></div></div>
  <div class="notice-item"><div class="d"><b>28</b>09月</div><div><div class="b">国庆假期场馆开放时间</div><div class="sub">10 月 1-3 日闭馆，4 日起恢复正常课表</div></div></div>
</div>
"""
add("parent-home", "家长首页", M.portal("parent-home", "家长首页", PARENT_HOME))


GROWTH = """
<div class="page-head"><div><h2>成长档案</h2><p class="sub">林一诺 · 篮球 · 9 岁 · 教练 李振宇</p></div>
<div class="acts"><select class="inp w200"><option>林一诺（篮球）</option><option>林子涵（游泳）</option></select><button class="btn primary">导出 PDF 档案</button></div></div>
<div class="kpi">
  <div class="card"><div class="sub">累计课时</div><div class="stat" style="border:none;padding:0;margin-top:4px"><div class="vl">86<i>课时</i></div></div></div>
  <div class="card"><div class="sub">当前级别</div><div class="stat" style="border:none;padding:0;margin-top:4px"><div class="vl" style="color:#15564a">三级<i>篮球</i></div></div></div>
  <div class="card"><div class="sub">已获证书</div><div class="stat" style="border:none;padding:0;margin-top:4px"><div class="vl" style="color:#c39434">3<i>张</i></div></div></div>
  <div class="card"><div class="sub">出勤率</div><div class="stat" style="border:none;padding:0;margin-top:4px"><div class="vl">96<i>%</i></div></div></div>
</div>
<div class="chart-row" style="grid-template-columns:1.35fr 1fr">
  <div class="card"><div class="card-h"><b>课时累积曲线</b><span>近 6 个月，单位课时</span></div>
  <svg viewBox="0 0 420 210" width="100%" height="210">
    <defs><linearGradient id="gc" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#15564a" stop-opacity=".22"/><stop offset="1" stop-color="#15564a" stop-opacity="0"/></linearGradient></defs>
    <line x1="34" y1="16" x2="408" y2="16" stroke="#eef0f2"/><line x1="34" y1="70" x2="408" y2="70" stroke="#eef0f2"/><line x1="34" y1="124" x2="408" y2="124" stroke="#eef0f2"/><line x1="34" y1="178" x2="408" y2="178" stroke="#eef0f2"/>
    <polygon points="34,178 34,160 108.8,140 183.6,118 258.4,96 333.2,62 408,38 408,178" fill="url(#gc)"/>
    <polyline points="34,160 108.8,140 183.6,118 258.4,96 333.2,62 408,38" fill="none" stroke="#15564a" stroke-width="2.2"/>
    <circle cx="34" cy="160" r="3" fill="#fff" stroke="#15564a" stroke-width="1.8"/><circle cx="108.8" cy="140" r="3" fill="#fff" stroke="#15564a" stroke-width="1.8"/>
    <circle cx="183.6" cy="118" r="3" fill="#fff" stroke="#15564a" stroke-width="1.8"/><circle cx="258.4" cy="96" r="3" fill="#fff" stroke="#15564a" stroke-width="1.8"/>
    <circle cx="333.2" cy="62" r="3" fill="#fff" stroke="#15564a" stroke-width="1.8"/><circle cx="408" cy="38" r="3" fill="#fff" stroke="#15564a" stroke-width="1.8"/>
    <text x="34" y="196" text-anchor="middle" font-size="10" fill="#77857f">5月</text><text x="108.8" y="196" text-anchor="middle" font-size="10" fill="#77857f">6月</text>
    <text x="183.6" y="196" text-anchor="middle" font-size="10" fill="#77857f">7月</text><text x="258.4" y="196" text-anchor="middle" font-size="10" fill="#77857f">8月</text>
    <text x="333.2" y="196" text-anchor="middle" font-size="10" fill="#77857f">9月</text><text x="408" y="196" text-anchor="middle" font-size="10" fill="#77857f">10月</text>
    <text x="34" y="201" font-size="0">.</text>
  </svg></div>
  <div class="card"><div class="card-h"><b>技能雷达</b><span>教练最近一次评估</span></div>
  <svg viewBox="0 0 360 210" width="100%" height="210">
    <polygon points="180,36 237,69 237,135 180,168 123,135 123,69" fill="none" stroke="#e8e7df"/>
    <polygon points="180,53 223,78 223,126 180,151 137,126 137,78" fill="none" stroke="#e8e7df"/>
    <polygon points="180,70 208,85 208,119 180,134 152,119 152,85" fill="none" stroke="#e8e7df"/>
    <line x1="180" y1="104" x2="180" y2="36" stroke="#e8e7df"/><line x1="180" y1="104" x2="237" y2="69" stroke="#e8e7df"/>
    <line x1="180" y1="104" x2="237" y2="135" stroke="#e8e7df"/><line x1="180" y1="104" x2="180" y2="168" stroke="#e8e7df"/>
    <line x1="180" y1="104" x2="123" y2="135" stroke="#e8e7df"/><line x1="180" y1="104" x2="123" y2="69" stroke="#e8e7df"/>
    <polygon points="180,45 231,75 226,129 180,155 137,129 132,75" fill="#15564a" fill-opacity=".18" stroke="#15564a" stroke-width="1.8"/>
    <text x="180" y="24" text-anchor="middle" font-size="10" fill="#4d635c">体能</text><text x="252" y="66" text-anchor="middle" font-size="10" fill="#4d635c">技术</text>
    <text x="252" y="146" text-anchor="middle" font-size="10" fill="#4d635c">协调</text><text x="180" y="186" text-anchor="middle" font-size="10" fill="#4d635c">专注</text>
    <text x="108" y="146" text-anchor="middle" font-size="10" fill="#4d635c">对抗</text><text x="108" y="66" text-anchor="middle" font-size="10" fill="#4d635c">礼仪</text>
  </svg></div>
</div>
<div class="sec-title"><h3>证书墙</h3><span class="sub">共 3 张 · 可在线验真</span></div>
<div class="course-grid">
  <div class="card" style="border-left:4px solid #c39434"><div class="card-h"><b>篮球三级</b><span class="tag ok">已发证</span></div><div class="kv"><div class="k">证书编号</div><div class="mono">JS-2026-0182</div><div class="k">得分</div><div class="mono">87.5</div><div class="k">发证日期</div><div>2026-10-20</div></div></div>
  <div class="card" style="border-left:4px solid #c39434"><div class="card-h"><b>篮球二级</b><span class="tag ok">已发证</span></div><div class="kv"><div class="k">证书编号</div><div class="mono">JS-2026-0096</div><div class="k">得分</div><div class="mono">82.0</div><div class="k">发证日期</div><div>2026-07-14</div></div></div>
  <div class="card" style="border-left:4px solid #c39434"><div class="card-h"><b>篮球一级</b><span class="tag ok">已发证</span></div><div class="kv"><div class="k">证书编号</div><div class="mono">JS-2026-0031</div><div class="k">得分</div><div class="mono">90.0</div><div class="k">发证日期</div><div>2026-06-16</div></div></div>
</div>
<div class="sec-title"><h3>成长相册</h3><span class="sub">最近一次考级现场</span></div>
<div class="course-grid">
  <div class="course-cover" style="border-radius:12px;height:150px">成长照片 · 考级现场</div>
  <div class="course-cover" style="border-radius:12px;height:150px">成长照片 · 日常训练</div>
  <div class="course-cover" style="border-radius:12px;height:150px">成长照片 · 证书颁发</div>
</div>
"""
add("parent-growth", "成长档案", M.portal("parent-growth", "成长档案", GROWTH))


PARENT_COURSES = """
<div class="page-head"><div><h2>选课报名</h2><p class="sub">按项目与级别筛选，报名后由机构审核</p></div>
<div class="acts"><select class="inp w200"><option>全部项目</option><option>篮球</option><option>游泳</option><option>跆拳道</option></select>
<select class="inp w200"><option>全部级别</option><option>一级</option><option>二级</option><option>三级</option></select></div></div>
<div class="course-grid">
  <div class="course-card"><div class="course-cover"><span class="tagline tag brand">热门</span>课程封面 · 篮球启蒙周末班</div><div class="bd"><h4>篮球启蒙周末班</h4><div class="meta">李振宇 · 城东馆 · 12 周 24 课时</div><div class="meta" style="margin-top:6px">一级 · 6-9 岁 · 剩 3 席</div></div><div class="ft"><span class="price">¥1,680</span><button class="btn sm primary">立即报名</button></div></div>
  <div class="course-card"><div class="course-cover"><span class="tagline tag ok">剩余 2 席</span>课程封面 · 篮球基础提高班</div><div class="bd"><h4>篮球基础提高班</h4><div class="meta">王浩然 · 城东馆 · 16 周 32 课时</div><div class="meta" style="margin-top:6px">二级 · 7-10 岁 · 剩 2 席</div></div><div class="ft"><span class="price">¥2,160</span><button class="btn sm primary">立即报名</button></div></div>
  <div class="course-card"><div class="course-cover">课程封面 · 篮球精英特训班</div><div class="bd"><h4>篮球精英特训班</h4><div class="meta">李振宇 · 城东馆 · 20 周 40 课时</div><div class="meta" style="margin-top:6px">四级 · 10-14 岁 · 剩 4 席</div></div><div class="ft"><span class="price">¥3,200</span><button class="btn sm">立即报名</button></div></div>
  <div class="course-card"><div class="course-cover">课程封面 · 游泳初级蛙泳班</div><div class="bd"><h4>游泳初级蛙泳班</h4><div class="meta">陈思远 · 高新馆 · 12 周 24 课时</div><div class="meta" style="margin-top:6px">二级 · 6-12 岁 · 已满班</div></div><div class="ft"><span class="price">¥1,440</span><button class="btn sm" disabled>已满班</button></div></div>
  <div class="course-card"><div class="course-cover">课程封面 · 游泳自由泳进阶</div><div class="bd"><h4>游泳自由泳进阶</h4><div class="meta">陈思远 · 高新馆 · 14 周 28 课时</div><div class="meta" style="margin-top:6px">三级 · 7-13 岁 · 剩 3 席</div></div><div class="ft"><span class="price">¥1,680</span><button class="btn sm primary">立即报名</button></div></div>
  <div class="course-card"><div class="course-cover">课程封面 · 跆拳道白带入门</div><div class="bd"><h4>跆拳道白带入门</h4><div class="meta">赵鹏 · 锦江馆 · 12 周 24 课时</div><div class="meta" style="margin-top:6px">一级 · 6-11 岁 · 剩 1 席</div></div><div class="ft"><span class="price">¥1,320</span><button class="btn sm primary">立即报名</button></div></div>
</div>
<div class="hint" style="margin-top:14px"><b>报名说明</b>：提交后 1 个工作日内审核，通过后按课程表开始上课；课时在教练点名后自动累加。</div>
"""
add("parent-courses", "选课报名", M.portal("parent-courses", "选课报名", PARENT_COURSES))


PARENT_LOGS = """
<div class="page-head"><div><h2>课时记录</h2><p class="sub">林一诺 · 篮球 · 累计 86 课时</p></div>
<div class="acts"><input class="inp w168" type="date" /><button class="btn primary">查询</button></div></div>
<div class="card" style="margin-bottom:14px"><div class="card-h"><b>近 6 个月课时</b><span>单位课时</span></div>
<svg viewBox="0 0 1000 160" width="100%" height="160">
  <line x1="30" y1="20" x2="990" y2="20" stroke="#eef0f2"/><line x1="30" y1="66" x2="990" y2="66" stroke="#eef0f2"/><line x1="30" y1="112" x2="990" y2="112" stroke="#eef0f2"/><line x1="30" y1="134" x2="990" y2="134" stroke="#e8e7df"/>
  <rect x="60" y="88" width="26" height="46" rx="4" fill="#15564a"/><text x="73" y="82" text-anchor="middle" font-size="11" fill="#4d635c">12</text>
  <rect x="220" y="74" width="26" height="60" rx="4" fill="#15564a"/><text x="233" y="68" text-anchor="middle" font-size="11" fill="#4d635c">16</text>
  <rect x="380" y="98" width="26" height="36" rx="4" fill="#15564a"/><text x="393" y="92" text-anchor="middle" font-size="11" fill="#4d635c">9.5</text>
  <rect x="540" y="52" width="26" height="82" rx="4" fill="#15564a"/><text x="553" y="46" text-anchor="middle" font-size="11" fill="#4d635c">22</text>
  <rect x="700" y="58" width="26" height="76" rx="4" fill="#15564a"/><text x="713" y="52" text-anchor="middle" font-size="11" fill="#4d635c">20</text>
  <rect x="860" y="82" width="26" height="52" rx="4" fill="#15564a"/><text x="873" y="76" text-anchor="middle" font-size="11" fill="#4d635c">13.5</text>
  <text x="73" y="152" text-anchor="middle" font-size="10" fill="#77857f">5月</text><text x="233" y="152" text-anchor="middle" font-size="10" fill="#77857f">6月</text>
  <text x="393" y="152" text-anchor="middle" font-size="10" fill="#77857f">7月</text><text x="553" y="152" text-anchor="middle" font-size="10" fill="#77857f">8月</text>
  <text x="713" y="152" text-anchor="middle" font-size="10" fill="#77857f">9月</text><text x="873" y="152" text-anchor="middle" font-size="10" fill="#77857f">10月</text>
</svg></div>
<div class="tbl-wrap"><table><thead><tr><th>上课日期</th><th>课程</th><th>教练</th><th>课时</th><th>技能点</th><th>教练评语</th></tr></thead><tbody>
<tr><td>2026-11-01 18:00</td><td>篮球基础提高班</td><td>李振宇</td><td class="mono">2.0</td><td>体前变向、急停跳投</td><td>变向重心还偏高，下周加练低重心运球。</td></tr>
<tr><td>2026-10-30 18:30</td><td>篮球基础提高班</td><td>李振宇</td><td class="mono">2.0</td><td>半场三对三</td><td>传球选择合理，防守脚步需加强。</td></tr>
<tr><td>2026-10-26 18:30</td><td>篮球基础提高班</td><td>李振宇</td><td class="mono">2.0</td><td>定点投篮</td><td>10 投 6 中，稳定性比上月好。</td></tr>
<tr><td>2026-10-23 18:30</td><td>篮球基础提高班</td><td>李振宇</td><td class="mono">2.0</td><td>防守滑步</td><td>横向移动积极，注意重心不要起伏。</td></tr>
<tr><td>2026-10-19 18:30</td><td>篮球体能专项班</td><td>王浩然</td><td class="mono">1.5</td><td>折返跑、核心力量</td><td>折返跑 18.9s，核心组数全部完成。</td></tr>
</tbody></table><div class="pager"><span>共 46 条 · 每页 10 条</span><div class="pgs"><span class="pg">‹</span><span class="pg on">1</span><span class="pg">2</span><span class="pg">3</span><span class="pg">›</span></div></div></div>
"""
add("parent-logs", "课时记录", M.portal("parent-logs", "课时记录", PARENT_LOGS))


PARENT_EXAMS = """
<div class="page-head"><div><h2>考级报名</h2><p class="sub">林一诺 · 篮球三级 · 累计 86 课时</p></div></div>
<div class="steps"><div class="on">1 选择场次</div><div>2 核对报考条件</div><div>3 缴费</div><div>4 参加考级</div></div>
<div class="card" style="border-left:4px solid #2f8f6b"><div class="card-h"><b>篮球四级 · 2026-11-15 09:00</b><span class="tag ok">可报名</span></div>
<div class="kpi"><div><div class="sub">地点</div><div class="b">城东馆 · 1 号场</div></div><div><div class="sub">最低课时</div><div class="b mono">72 课时</div></div><div><div class="sub">我的课时</div><div class="b mono" style="color:#2f8f6b">86 课时（达标）</div></div><div><div class="sub">考级费用</div><div class="b mono" style="color:#ef7c34">¥280</div></div></div>
<div style="display:flex;justify-content:flex-end;gap:8px;margin-top:12px"><button class="btn">了解大纲</button><button class="btn accent">立即报名</button></div></div>
<div style="height:14px"></div>
<div class="card" style="border-left:4px solid #c08a1e"><div class="card-h"><b>篮球五级 · 2026-12-20 09:00</b><span class="tag warn">课时不足</span></div>
<div class="kpi"><div><div class="sub">地点</div><div class="b">城东馆 · 1 号场</div></div><div><div class="sub">最低课时</div><div class="b mono">96 课时</div></div><div><div class="sub">我的课时</div><div class="b mono" style="color:#c08a1e">86 课时（差 10）</div></div><div><div class="sub">考级费用</div><div class="b mono">¥320</div></div></div>
<div class="hint">再完成 5 次课（10 课时）即可报名该场次。</div></div>
<div class="sec-title"><h3>我的报名</h3></div>
<div class="tbl-wrap"><table><thead><tr><th>报名号</th><th>场次</th><th>费用</th><th>缴费</th><th>考试结果</th><th>操作</th></tr></thead><tbody>
<tr><td class="mono">KB202611150007</td><td>篮球四级 · 2026-11-15</td><td class="mono">¥280</td><td><span class="tag warn">待缴费</span></td><td><span class="tag info">待考试</span></td><td><a class="link" href="#">去缴费</a></td></tr>
<tr><td class="mono">KB202610180012</td><td>篮球三级 · 2026-10-18</td><td class="mono">¥240</td><td><span class="tag ok">已缴费</span></td><td><span class="tag ok">通过 · 87.5</span></td><td><a class="link" href="parent-results.html">查看证书</a></td></tr>
<tr><td class="mono">KB202607120005</td><td>篮球二级 · 2026-07-12</td><td class="mono">¥200</td><td><span class="tag ok">已缴费</span></td><td><span class="tag ok">通过 · 82.0</span></td><td><a class="link" href="parent-results.html">查看证书</a></td></tr>
</tbody></table><div class="pager"><span>共 3 条 · 每页 10 条</span><div class="pgs"><span class="pg on">1</span></div></div></div>
<div class="hint" style="margin-top:12px"><b>重考规则</b>：未通过的学员需间隔 30 天方可报名同一级别，系统会在报名时自动校验。</div>
"""
add("parent-exams", "考级报名", M.portal("parent-exams", "考级报名", PARENT_EXAMS))


PARENT_RESULTS = """
<div class="page-head"><div><h2>成绩与证书</h2><p class="sub">林一诺 · 篮球 · 已获 3 张证书</p></div><button class="btn">证书验真</button></div>
<div class="card" style="background:linear-gradient(120deg,#15564a,#0d3a32);color:#fff;border:none">
  <div style="display:flex;justify-content:space-between;align-items:center">
    <div><div style="font-size:12px;opacity:.75">最近一次考级</div><div style="font-size:27px;font-weight:700;margin-top:4px">篮球三级 · 87.5 分</div>
    <div style="font-size:13px;opacity:.85;margin-top:6px">2026-10-18 城东馆 · 主考 李振宇 · 证书编号 JS-2026-0182</div></div>
    <div style="text-align:center"><div style="font-size:40px;line-height:1">🏅</div><div style="font-size:12px;opacity:.8;margin-top:6px">已发证</div></div>
  </div>
</div>
<div class="sec-title"><h3>全部成绩</h3><span class="sub">含未通过记录</span></div>
<div class="tbl-wrap"><table><thead><tr><th>场次</th><th>级别</th><th>得分</th><th>判定</th><th>证书编号</th><th>操作</th></tr></thead><tbody>
<tr><td>2026-10-18 · 城东馆</td><td><span class="tag level">篮球三级</span></td><td class="mono">87.5</td><td><span class="tag ok">通过</span></td><td class="mono">JS-2026-0182</td><td><a class="link" href="#">下载证书</a></td></tr>
<tr><td>2026-07-12 · 城东馆</td><td><span class="tag level">篮球二级</span></td><td class="mono">82.0</td><td><span class="tag ok">通过</span></td><td class="mono">JS-2026-0096</td><td><a class="link" href="#">下载证书</a></td></tr>
<tr><td>2026-06-14 · 城东馆</td><td><span class="tag level">篮球一级</span></td><td class="mono">90.0</td><td><span class="tag ok">通过</span></td><td class="mono">JS-2026-0031</td><td><a class="link" href="#">下载证书</a></td></tr>
<tr><td>2026-03-15 · 城东馆</td><td><span class="tag level">篮球一级</span></td><td class="mono">54.0</td><td><span class="tag bad">未通过</span></td><td>—</td><td><span class="sub">30 天后已可重考</span></td></tr>
</tbody></table><div class="pager"><span>共 4 条 · 每页 10 条</span><div class="pgs"><span class="pg on">1</span></div></div></div>
<div class="sec-title"><h3>证书墙</h3><span class="sub">点击可在新窗口查看电子证书</span></div>
<div class="course-grid">
  <div class="card" style="border-left:4px solid #c39434"><div class="card-h"><b>篮球三级</b><span class="tag ok">已发证</span></div><div class="kv"><div class="k">证书编号</div><div class="mono">JS-2026-0182</div><div class="k">发证日期</div><div>2026-10-20</div><div class="k">验真</div><div><a class="link" href="#">在线验真</a></div></div></div>
  <div class="card" style="border-left:4px solid #c39434"><div class="card-h"><b>篮球二级</b><span class="tag ok">已发证</span></div><div class="kv"><div class="k">证书编号</div><div class="mono">JS-2026-0096</div><div class="k">发证日期</div><div>2026-07-14</div><div class="k">验真</div><div><a class="link" href="#">在线验真</a></div></div></div>
  <div class="card" style="border-left:4px solid #c39434"><div class="card-h"><b>篮球一级</b><span class="tag ok">已发证</span></div><div class="kv"><div class="k">证书编号</div><div class="mono">JS-2026-0031</div><div class="k">发证日期</div><div>2026-06-16</div><div class="k">验真</div><div><a class="link" href="#">在线验真</a></div></div></div>
</div>
"""
add("parent-results", "成绩证书", M.portal("parent-results", "成绩证书", PARENT_RESULTS))


PARENT_NOTICES = """
<div class="page-head"><div><h2>公告</h2><p class="sub">面向家长的通知与考级安排</p></div></div>
<div class="card">
  <div class="notice-item"><div class="d"><b>26</b>10月</div><div><div class="b">11 月 8 日跆拳道考级场次调整通知</div><div class="sub">锦江馆品势区，签到时间提前至 13:30，请提前 20 分钟到场。</div></div></div>
  <div class="notice-item"><div class="d"><b>08</b>10月</div><div><div class="b">2026 秋季考级安排与报名须知</div><div class="sub">考级报名需满足课时要求；报名后 48 小时内完成缴费，逾期名额释放。</div></div></div>
  <div class="notice-item"><div class="d"><b>28</b>09月</div><div><div class="b">国庆假期场馆开放时间</div><div class="sub">10 月 1-3 日闭馆，4 日起恢复正常课表，课时顺延不扣减。</div></div></div>
  <div class="notice-item"><div class="d"><b>12</b>09月</div><div><div class="b">秋季学期评语查看方式说明</div><div class="sub">教练每次课后填写评语，家长可在「课时记录」中查看历史评语。</div></div></div>
</div>
"""
add("parent-notices", "公告", M.portal("parent-notices", "公告", PARENT_NOTICES))


PROFILE = M.shell("org", "org-dashboard", "个人中心", M.head("个人中心", "机构 / 个人中心 · 资料、头像与密码", "") + M.two_col(
    M.card("头像", "上传后右上角同步显示", '<div style="text-align:center;padding:10px 0"><div style="width:96px;height:96px;border-radius:50%;background:#e6f0ed;color:#15564a;display:grid;place-items:center;font-size:32px;font-weight:600;margin:0 auto 12px">周</div><button class="btn sm">上传头像</button><div class="sub" style="margin-top:8px">JPG / PNG，≤2MB</div></div>'),
    M.card("基本资料", "账号 org01 不可修改", '<div class="kv"><div class="k">真实姓名</div><div><input class="inp" value="周芸" /></div>'
           '<div class="k">手机号</div><div><input class="inp" value="13800000000" /></div>'
           '<div class="k">角色</div><div>机构管理员</div>'
           '<div class="k">原密码</div><div><input class="inp" type="password" value="******" /></div>'
           '<div class="k">新密码</div><div><input class="inp" type="password" placeholder="至少 6 位" /></div></div>'
           '<div style="margin-top:14px;display:flex;justify-content:flex-end;gap:8px"><button class="btn">取消</button><button class="btn primary">保存</button></div>')
))
PAGES["profile"] = ("个人中心", PROFILE)


INDEX = """<!DOCTYPE html><html lang="zh-CN"><head><meta charset="utf-8"><title>跃芽体育 · 设计稿索引</title>
<style>%s
body{padding:32px}
.grid{display:grid;grid-template-columns:repeat(3,1fr);gap:14px}
a.item{display:block;background:#fff;border:1px solid var(--border);border-radius:10px;padding:14px 16px}
a.item b{display:block;font-size:14px}
a.item span{font-size:12px;color:var(--muted)}
h1{font-size:26px;margin:0 0 6px}
.grp{font-size:12px;color:var(--muted);margin:22px 0 10px;letter-spacing:.5px}
</style></head><body><h1>跃芽体育 · 设计稿索引</h1><p class="sub">NEW-058 · 28 个页面 · 与前端实现 1:1 对应</p>
<div class="grp">公共</div><div class="grid"><a class="item" href="pages/login.html"><b>登录</b><span>login</span></a><a class="item" href="pages/profile.html"><b>个人中心</b><span>profile</span></a></div>
<div class="grp">机构后台</div><div class="grid">%s</div>
<div class="grp">教练工作台</div><div class="grid">%s</div>
<div class="grp">家长门户</div><div class="grid">%s</div>
</body></html>"""

ORG_LABELS = [("org-dashboard", "运营总览"), ("org-courses", "课程管理"), ("org-levels", "级别标准"),
              ("org-students", "学员档案"), ("org-enrolls", "课程报名"), ("org-logs-course", "上课记录"),
              ("org-exams", "考级安排"), ("org-applies", "考级报名"), ("org-results", "成绩录入"),
              ("org-certs", "证书管理"), ("org-coaches", "教练管理"), ("org-notices", "公告管理"),
              ("org-users", "用户管理"), ("org-roles", "角色权限"), ("org-menus", "菜单管理"), ("org-logs", "操作日志")]
COACH_LABELS = [("coach-dashboard", "工作台"), ("coach-students", "我的学员"), ("coach-checkin", "上课打卡"), ("coach-scoring", "考级评定")]
PARENT_LABELS = [("parent-home", "首页"), ("parent-courses", "选课报名"), ("parent-growth", "成长档案"),
                 ("parent-logs", "课时记录"), ("parent-exams", "考级报名"), ("parent-results", "成绩证书"), ("parent-notices", "公告")]


def items(lst):
    return "".join(f'<a class="item" href="pages/{k}.html"><b>{v}</b><span>{k}</span></a>' for k, v in lst)


for name, (title, body) in PAGES.items():
    (OUT / f"{name}.html").write_text(M.page(title, body), encoding="utf-8")

(Path(__file__).parent / "index.html").write_text(
    INDEX % (M.CSS, items(ORG_LABELS), items(COACH_LABELS), items(PARENT_LABELS)), encoding="utf-8")
print(f"generated {len(PAGES)} pages")
