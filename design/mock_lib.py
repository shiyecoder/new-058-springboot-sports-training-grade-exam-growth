"""设计稿公共样式与组件片段（供 gen_mocks.py 使用）。

所有颜色/圆角/字号与 design-system.md 保持一致；这里是「设计稿的真身」，
前端实现（Element Plus + 自定义 CSS）要按这些规则还原。
"""
import math

CSS = """
*{box-sizing:border-box}
:root{
  --primary:#15564a;--primary-dark:#0d3a32;--primary-soft:#e6f0ed;
  --accent:#ef7c34;--accent-soft:#fdeee4;--gold:#c39434;
  --success:#2f8f6b;--warn:#c08a1e;--danger:#b6452f;
  --steel:#4d635c;--muted:#77857f;--bg:#f7f6f1;--surface:#fff;
  --border:#e3e1d8;--text:#1b2a26;--radius:10px;
  --shadow:0 6px 20px rgba(21,42,38,.07);
  --side-org:#123f38;--side-org2:#0d3a32;--side-coach:#7a4a1e;--side-coach2:#5d3714;
  --f:'PingFang SC','Microsoft YaHei','Helvetica Neue',Arial,sans-serif;
  --mono:ui-monospace,Consolas,'Courier New',monospace;
}
html,body{margin:0;padding:0}
body{font-family:var(--f);background:var(--bg);color:var(--text);font-size:14px;line-height:1.6;-webkit-font-smoothing:antialiased}
a{color:inherit;text-decoration:none}
h2{font-size:22px;font-weight:600;margin:0 0 4px}
h3{font-size:17px;font-weight:600;margin:0}
.sub{font-size:13px;color:var(--muted);margin:0}
.muted{color:var(--muted)}
.mono{font-family:var(--mono);font-variant-numeric:tabular-nums}
.i{width:16px;height:16px;vertical-align:-3px}

/* ---------- 后台骨架 ---------- */
.layout{display:flex;min-height:100vh}
.side{width:212px;flex:0 0 212px;background:linear-gradient(180deg,var(--side-org),var(--side-org2));color:#fff;display:flex;flex-direction:column;position:sticky;top:0;height:100vh}
.side.coach{background:linear-gradient(180deg,var(--side-coach),var(--side-coach2))}
.logo{display:flex;align-items:center;gap:10px;height:58px;padding:0 14px;border-bottom:1px solid rgba(255,255,255,.1)}
.logo i{width:36px;height:36px;border-radius:9px;background:var(--accent);display:grid;place-items:center;font-style:normal;font-weight:700;font-size:17px}
.logo b{font-size:13px;font-weight:600;display:block;line-height:1.25}
.logo span{font-size:9px;letter-spacing:1.1px;color:rgba(255,255,255,.5);display:block}
.menu{flex:1;overflow:auto;padding:6px 0 14px}
.menu .grp{font-size:11px;color:rgba(255,255,255,.42);padding:11px 16px 5px}
.menu a{display:flex;align-items:center;gap:10px;height:37px;padding:0 16px;font-size:13px;color:rgba(255,255,255,.78);border-left:3px solid transparent}
.menu a:hover{background:rgba(255,255,255,.07)}
.menu a.on{background:rgba(255,255,255,.14);color:#fff;border-left-color:var(--accent)}
.side-foot{padding:12px 16px;font-size:11px;color:rgba(255,255,255,.55);border-top:1px solid rgba(255,255,255,.1);display:flex;align-items:center;gap:6px}
.dot{width:6px;height:6px;border-radius:50%;background:var(--accent)}
.main{flex:1;min-width:0;display:flex;flex-direction:column}
.top{height:58px;flex:0 0 58px;background:var(--surface);border-bottom:1px solid var(--border);display:flex;align-items:center;justify-content:space-between;padding:0 22px}
.top .t{font-size:15px;font-weight:600}
.top .t small{display:block;font-size:12px;color:var(--muted);font-weight:400}
.top .r{display:flex;align-items:center;gap:14px;font-size:12px;color:var(--steel)}
.pill{border:1px solid var(--border);border-radius:999px;padding:3px 11px;background:#fbfaf6}
.avatar{width:28px;height:28px;border-radius:50%;background:var(--primary-soft);display:grid;place-items:center;color:var(--primary);font-size:12px;font-weight:600}
.who b{display:block;font-size:13px;color:var(--text);line-height:1.2}
.who span{font-size:11px;color:var(--muted)}
.content{padding:18px 22px 22px;flex:1}
.page-head{display:flex;align-items:flex-start;justify-content:space-between;gap:16px;margin-bottom:12px}
.acts{display:flex;gap:8px;flex-shrink:0}

/* ---------- 按钮 ---------- */
.btn{height:34px;padding:0 16px;border-radius:8px;border:1px solid var(--border);background:#fff;color:var(--text);font-size:13px;font-family:var(--f);cursor:pointer;display:inline-flex;align-items:center;gap:6px}
.btn.primary{background:var(--primary);border-color:var(--primary);color:#fff}
.btn.accent{background:var(--accent);border-color:var(--accent);color:#fff}
.btn.danger{background:var(--danger);border-color:var(--danger);color:#fff}
.btn.sm{height:26px;padding:0 10px;font-size:12px;border-radius:6px}
.link{color:var(--accent);font-size:12px}

/* ---------- 卡片 ---------- */
.card{background:var(--surface);border:1px solid var(--border);border-radius:var(--radius);padding:16px 18px}
.card+.card{margin-top:14px}
.card-h{display:flex;align-items:center;justify-content:space-between;margin-bottom:12px}
.card-h b{font-size:14px;font-weight:600}
.card-h span{font-size:12px;color:var(--muted)}
.toolbar{display:flex;gap:10px;flex-wrap:wrap;align-items:center;margin-bottom:12px}
.inp{height:34px;border:1px solid var(--border);border-radius:8px;padding:0 12px;font-size:13px;font-family:var(--f);color:var(--text);background:#fff;min-width:200px}
.inp.w240{width:240px}.inp.w200{width:200px}.inp.w168{width:168px}
.stat-row{display:grid;gap:14px}
.stat{position:relative;background:var(--surface);border:1px solid var(--border);border-radius:var(--radius);padding:13px 15px;overflow:hidden}
.stat::after{content:'';position:absolute;right:-14px;top:-14px;width:54px;height:54px;border-radius:50%;background:var(--primary-soft)}
.stat.acc::after{background:var(--accent-soft)}
.stat.gold::after{background:#f8efdb}
.stat.green::after{background:#e7f3ec}
.stat .lb{font-size:12px;color:var(--muted);position:relative}
.stat .vl{font-size:25px;font-weight:700;line-height:1.25;margin-top:2px;position:relative;font-variant-numeric:tabular-nums}
.stat .vl i{font-size:12px;font-weight:500;color:var(--muted);font-style:normal;margin-left:3px}
.stat .ht{font-size:12px;color:var(--muted);position:relative}
.chart-row{display:grid;gap:14px;margin-top:14px}

/* ---------- 表格 ---------- */
.tbl-wrap{background:var(--surface);border:1px solid var(--border);border-radius:var(--radius);overflow:hidden}
table{width:100%;border-collapse:collapse;font-size:13px}
thead th{background:#fafaf8;height:40px;text-align:left;font-size:12px;font-weight:500;color:var(--muted);padding:0 14px;white-space:nowrap}
tbody td{height:46px;padding:0 14px;border-top:1px solid var(--border);vertical-align:middle}
tbody tr:hover{background:rgba(21,86,74,.04)}
td .b{font-size:13px}
td .s{font-size:12px;color:var(--muted)}
.empty{height:120px;text-align:center;color:var(--muted);font-size:13px}
.pager{display:flex;align-items:center;justify-content:space-between;padding:10px 14px;border-top:1px solid var(--border);font-size:12px;color:var(--muted);background:var(--surface)}
.pager .pgs{display:flex;gap:6px;align-items:center}
.pg{min-width:26px;height:26px;border:1px solid var(--border);border-radius:6px;display:grid;place-items:center;background:#fff;font-size:12px;color:var(--steel)}
.pg.on{background:var(--primary);border-color:var(--primary);color:#fff}

/* ---------- 标签 ---------- */
.tag{display:inline-block;height:22px;line-height:22px;padding:0 9px;border-radius:999px;font-size:12px}
.tag.ok{background:#e8f3ee;color:var(--success)}
.tag.warn{background:#fbf1de;color:var(--warn)}
.tag.bad{background:#f8eae7;color:var(--danger)}
.tag.info{background:#eef0f2;color:var(--steel)}
.tag.brand{background:var(--accent-soft);color:var(--accent)}
.tag.level{background:var(--primary-soft);color:var(--primary)}

/* ---------- 其它 ---------- */
.hint{display:flex;gap:8px;align-items:flex-start;background:var(--primary-soft);border-radius:8px;padding:10px 12px;font-size:12px;color:var(--steel);margin-top:12px}
.hint b{color:var(--primary)}
.steps{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin-bottom:14px}
.steps div{height:36px;border-radius:8px;background:#f2f1ec;color:var(--muted);display:grid;place-items:center;font-size:13px}
.steps div.on{background:var(--primary);color:#fff}
.split{display:grid;grid-template-columns:1.05fr 1.95fr;gap:14px}
.kv{display:grid;grid-template-columns:86px 1fr;gap:8px 12px;font-size:13px}
.kv .k{color:var(--muted)}
.level-bar{display:flex;gap:6px;align-items:center}
.level-bar b{width:22px;height:22px;border-radius:6px;display:grid;place-items:center;font-size:11px;background:#f1f0ea;color:var(--muted);font-weight:600}
.level-bar b.on{background:var(--primary);color:#fff}
.level-bar b.pass{background:var(--gold);color:#fff}

/* ---------- 门户 ---------- */
.portal{background:var(--bg);min-height:100vh}
.pnav{height:60px;background:var(--primary);color:#fff;display:flex;align-items:center;padding:0 24px;gap:26px;position:sticky;top:0;z-index:9}
.pnav .brand{display:flex;align-items:center;gap:10px;font-size:14px;font-weight:600}
.pnav .brand i{width:30px;height:30px;border-radius:8px;background:var(--accent);display:grid;place-items:center;font-style:normal;font-weight:700}
.pnav .lnk{font-size:13px;color:rgba(255,255,255,.75);padding-bottom:2px;border-bottom:2px solid transparent}
.pnav .lnk.on{color:#fff;border-bottom-color:var(--accent)}
.pnav .right{margin-left:auto;display:flex;align-items:center;gap:10px;font-size:13px}
.pwrap{max-width:1120px;margin:0 auto;padding:20px 24px 40px}
.hero{position:relative;border-radius:14px;overflow:hidden;background:linear-gradient(120deg,#15564a 15%,#0d3a32 75%);color:#fff;padding:24px 28px;min-height:196px;display:flex;flex-direction:column;justify-content:flex-end}
.hero::before{content:'';position:absolute;inset:0;background:
  radial-gradient(560px 210px at 80% 26%,rgba(239,124,52,.38),transparent 70%),
  repeating-linear-gradient(90deg,rgba(255,255,255,.045) 0 1px,transparent 1px 46px)}
.hero .badge{position:relative;display:inline-block;background:var(--accent);border-radius:999px;padding:3px 12px;font-size:12px;width:max-content}
.hero h1{position:relative;font-size:31px;line-height:1.3;margin:12px 0 6px;font-weight:700}
.hero p{position:relative;font-size:13px;color:rgba(255,255,255,.82);margin:0;max-width:560px}
.hero .nums{position:relative;display:flex;gap:34px;margin-top:16px}
.hero .nums b{font-size:23px;font-weight:700;display:block;line-height:1.2;font-variant-numeric:tabular-nums}
.hero .nums span{font-size:12px;color:rgba(255,255,255,.7)}
.course-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:14px}
.course-card{background:var(--surface);border:1px solid var(--border);border-radius:12px;overflow:hidden;display:flex;flex-direction:column}
.course-cover{height:124px;position:relative;background:linear-gradient(135deg,#2b6a5c,#15564a);display:grid;place-items:center;color:rgba(255,255,255,.55);font-size:12px}
.course-cover .tagline{position:absolute;left:10px;top:10px}
.course-card .bd{padding:12px 14px 0}
.course-card h4{margin:0 0 4px;font-size:16px;font-weight:600}
.course-card .meta{font-size:12px;color:var(--muted)}
.course-card .ft{display:flex;align-items:center;justify-content:space-between;padding:10px 14px;margin-top:auto;border-top:1px solid var(--border);font-size:12px;color:var(--muted)}
.price{font-family:var(--mono);font-size:16px;font-weight:700;color:var(--accent)}
.sec-title{display:flex;align-items:center;justify-content:space-between;margin:22px 0 12px}
.notice-item{display:flex;gap:12px;padding:12px 0;border-bottom:1px solid var(--border);font-size:13px}
.notice-item:last-child{border-bottom:none}
.notice-item .d{width:52px;flex:0 0 52px;text-align:center;color:var(--muted);font-size:12px}
.notice-item .d b{display:block;font-size:16px;color:var(--text);font-weight:600}
.pfoot{text-align:center;font-size:12px;color:var(--muted);padding:22px 0 6px}
.kpi{display:grid;grid-template-columns:repeat(4,1fr);gap:14px}

/* ---------- 登录 ---------- */
.login{display:grid;grid-template-columns:55% 45%;min-height:100vh}
.login .left{position:relative;background:linear-gradient(140deg,#15564a,#08251f 65%);color:#fff;display:flex;flex-direction:column;justify-content:flex-end;padding:44px 46px;overflow:hidden}
.login .left::before{content:'';position:absolute;inset:0;background:
  radial-gradient(680px 300px at 32% 18%,rgba(239,124,52,.34),transparent 66%),
  repeating-linear-gradient(118deg,rgba(255,255,255,.04) 0 2px,transparent 2px 62px)}
.login .left .q{position:relative}
.login .left .badge{display:inline-block;background:var(--accent);border-radius:999px;padding:3px 12px;font-size:12px}
.login .left h1{position:relative;font-size:37px;line-height:1.32;margin:14px 0 10px;font-weight:700}
.login .left p{position:relative;font-size:13px;color:rgba(255,255,255,.8);max-width:440px;margin:0}
.login .left .nums{position:relative;display:flex;gap:38px;margin-top:22px}
.login .left .nums b{font-size:22px;display:block;line-height:1.2}
.login .left .nums span{font-size:12px;color:rgba(255,255,255,.68)}
.login .right{display:flex;align-items:center;justify-content:center;background:#fff;padding:40px}
.login .box{width:100%;max-width:382px}
.login .box h2{font-size:24px;margin-bottom:6px}
.tabs{display:flex;gap:22px;border-bottom:1px solid var(--border);margin:18px 0 20px}
.tabs a{font-size:14px;color:var(--muted);padding-bottom:10px;border-bottom:2px solid transparent}
.tabs a.on{color:var(--primary);border-bottom-color:var(--accent);font-weight:600}
.field{margin-bottom:14px}
.field label{display:block;font-size:13px;color:var(--steel);margin-bottom:6px}
.field .inp{width:100%;min-width:0;height:40px}
.demos{display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin-top:16px}
.demos a{border:1px solid var(--border);border-radius:8px;padding:8px 10px;font-size:11px;color:var(--muted);line-height:1.5}
.demos a b{display:block;font-size:12px;color:var(--text)}
.lede{font-size:12px;color:var(--muted);text-align:center;margin-top:18px}
"""


def icon(name, cls="i"):
    return f'<svg class="{cls}" aria-hidden="true"><use href="#i-{name}"/></svg>'


def shell(role, active, title, body, date="2026-11-02"):
    """机构 / 教练后台骨架。role: org|coach"""
    menus = {
        "org": [
            ("教学运营", [
                ("org-dashboard", "odometer", "运营总览"),
                ("org-courses", "book", "课程管理"),
                ("org-levels", "medal", "级别标准"),
            ]),
            ("学员与课时", [
                ("org-students", "user", "学员档案"),
                ("org-enrolls", "calendar", "课程报名"),
                ("org-logs-course", "check-circle", "上课记录"),
            ]),
            ("考级与证书", [
                ("org-exams", "calendar", "考级安排"),
                ("org-applies", "wallet", "考级报名"),
                ("org-results", "target", "成绩录入"),
                ("org-certs", "medal", "证书管理"),
            ]),
            ("机构设置", [
                ("org-coaches", "user-filled", "教练管理"),
                ("org-notices", "bell", "公告管理"),
                ("org-users", "lock", "用户管理"),
                ("org-roles", "lock", "角色权限"),
                ("org-menus", "menu", "菜单管理"),
                ("org-logs", "document", "操作日志"),
            ]),
        ],
        "coach": [
            ("教练工作台", [
                ("coach-dashboard", "odometer", "工作台"),
                ("coach-students", "user", "我的学员"),
                ("coach-checkin", "check-circle", "上课打卡"),
                ("coach-scoring", "target", "考级评定"),
            ]),
        ],
    }[role]
    side_cls = "side coach" if role == "coach" else "side"
    role_name = "教练" if role == "coach" else "机构"
    brand = "跃芽体育" if role == "org" else "跃芽教练"
    sub = "YUEYA SPORTS" if role == "org" else "COACH WORKBENCH"
    nav = []
    for grp, items in menus:
        nav.append(f'<div class="grp">{grp}</div>')
        for f, ic, label in items:
            on = ' class="on"' if f == active else ""
            nav.append(f'<a href="{f}.html"{on}>{icon(ic)}{label}</a>')
    foot = "2026 秋季学期 · 城东馆" if role == "org" else "李振宇 · 篮球 · 城东馆"
    who_name = "周芸" if role == "org" else "李振宇"
    return f"""<div class="layout"><aside class="{side_cls}"><div class="logo"><i>跃</i><div><b>{brand}</b><span>{sub}</span></div></div>
<nav class="menu">{''.join(nav)}</nav><div class="side-foot"><span class="dot"></span>{foot}</div></aside><div class="main">
<div class="top"><div class="t">{title}<small>{role_name} / {title}</small></div>
<div class="r"><span class="pill">{date}</span>
<div class="avatar">{who_name[0]}</div><div class="who"><b>{who_name}</b><span>{role_name}</span></div>
{icon('arrow-down')}</div></div>
<div class="content">{body}</div></div></div>"""


def portal(active, title, body, name="林晓"):
    navs = [("parent-home", "首页"), ("parent-courses", "选课报名"), ("parent-growth", "成长档案"),
            ("parent-exams", "考级报名"), ("parent-results", "成绩证书"), ("parent-notices", "公告")]
    links = "".join(
        f'<a class="lnk{" on" if f == active else ""}" href="{f}.html">{t}</a>' for f, t in navs)
    return f"""<div class="portal"><div class="pnav"><div class="brand"><i>跃</i>跃芽体育</div>{links}
<div class="right">{name}家长 <div class="avatar" style="background:rgba(255,255,255,.16);color:#fff">林</div></div></div>
<div class="pwrap">{body}<div class="pfoot">跃芽体育 · 青少年体育培训考级与成长档案系统 · 成都跃芽体育文化发展有限公司</div></div></div>"""


def page(title, body, extra_css=""):
    return f"""<!DOCTYPE html>
<html lang="zh-CN"><head><meta charset="utf-8"><title>{title} · 跃芽体育</title>
<link rel="icon" href="../icons.svg"><style>{CSS}{extra_css}</style></head>
<body>{ICON_SPRITE}{body}</body></html>"""


def head(title, sub, acts=""):
    return f'<div class="page-head"><div><h2>{title}</h2><p class="sub">{sub}</p></div><div class="acts">{acts}</div></div>'


def stats(items, cols=6):
    cells = []
    for i, it in enumerate(items):
        cls = it[3] if len(it) > 3 else ""
        cells.append(f'<div class="stat {cls}"><div class="lb">{it[0]}</div>'
                     f'<div class="vl">{it[1]}<i>{it[2]}</i></div></div>')
    return f'<div class="stat-row" style="grid-template-columns:repeat({cols},1fr)">{"".join(cells)}</div>'


def table(cols, rows, total=48, pageinfo="1 / 5", empty=False):
    th = "".join(f"<th>{c}</th>" for c in cols)
    if empty:
        body = f'<tr><td colspan="{len(cols)}" class="empty">暂无数据</td></tr>'
    else:
        body = "".join("<tr>" + "".join(f"<td>{c}</td>" for c in r) + "</tr>" for r in rows)
    return f"""<div class="tbl-wrap"><table><thead><tr>{th}</tr></thead><tbody>{body}</tbody></table>
<div class="pager"><span>共 {total} 条 · 每页 10 条</span><div class="pgs"><span class="pg">‹</span><span class="pg on">1</span><span class="pg">2</span><span class="pg">3</span><span class="pg">›</span></div></div></div>"""


def two_col(left, right):
    return f'<div class="split">{left}{right}</div>'


def card(title, note, inner, style=""):
    return f'<div class="card" style="{style}"><div class="card-h"><b>{title}</b><span>{note}</span></div>{inner}</div>'


# ---------------- SVG 图表（设计稿示意图） ----------------

def line_chart(labels, values, color="#15564a", w=360, h=180, unit=""):
    pad_l, pad_b, pad_t = 32, 26, 14
    ih = h - pad_b - pad_t
    n = len(values)
    mx = max(values) * 1.15 or 1
    step = (w - pad_l - 12) / max(n - 1, 1)
    pts = [(pad_l + i * step, pad_t + ih - v / mx * ih) for i, v in enumerate(values)]
    poly = " ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
    area = f"{pad_l},{pad_t + ih} " + poly + f" {pts[-1][0]:.1f},{pad_t + ih}"
    grid = "".join(f'<line x1="{pad_l}" y1="{pad_t + ih * k / 3:.1f}" x2="{w - 12}" y2="{pad_t + ih * k / 3:.1f}" stroke="#eef0f2"/>' for k in range(4))
    dots = "".join(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="2.6" fill="#fff" stroke="{color}" stroke-width="1.8"/>' for x, y in pts)
    xlab = "".join(f'<text x="{x:.1f}" y="{h - 6}" text-anchor="middle" font-size="10" fill="#77857f">{l}</text>' for (x, _), l in zip(pts, labels))
    ylab = "".join(f'<text x="{pad_l - 6}" y="{pad_t + ih * k / 3 + 4:.1f}" text-anchor="end" font-size="9" fill="#77857f">{int(mx * (3 - k) / 3)}</text>' for k in range(4))
    return (f'<svg viewBox="0 0 {w} {h}" width="100%" height="{h}">{grid}{ylab}'
            f'<polygon points="{area}" fill="{color}" opacity=".10"/>'
            f'<polyline points="{poly}" fill="none" stroke="{color}" stroke-width="2" stroke-linejoin="round"/>{dots}{xlab}</svg>')


def bar_chart(labels, values, color="#15564a", w=360, h=180):
    pad_l, pad_b, pad_t = 32, 26, 14
    ih = h - pad_b - pad_t
    mx = max(values) * 1.2 or 1
    n = len(values)
    bw = min(22, (w - pad_l - 20) / n * 0.55)
    step = (w - pad_l - 16) / n
    rects, labs = [], []
    for i, v in enumerate(values):
        x = pad_l + step * i + step / 2 - bw / 2
        bh = v / mx * ih
        rects.append(f'<rect x="{x:.1f}" y="{pad_t + ih - bh:.1f}" width="{bw:.1f}" height="{bh:.1f}" rx="4" fill="{color}"/>'
                     f'<text x="{x + bw / 2:.1f}" y="{pad_t + ih - bh - 5:.1f}" text-anchor="middle" font-size="10" fill="#4d635c">{v}</text>')
        labs.append(f'<text x="{x + bw / 2:.1f}" y="{h - 6}" text-anchor="middle" font-size="10" fill="#77857f">{labels[i]}</text>')
    grid = "".join(f'<line x1="{pad_l}" y1="{pad_t + ih * k / 3:.1f}" x2="{w - 12}" y2="{pad_t + ih * k / 3:.1f}" stroke="#eef0f2"/>' for k in range(4))
    return f'<svg viewBox="0 0 {w} {h}" width="100%" height="{h}">{grid}{"".join(rects)}{"".join(labs)}</svg>'


def donut(items, center="", w=360, h=180):
    """items: [(label, value)]，最多 4 项；颜色按设计系统色序。"""
    colors = ["#15564a", "#ef7c34", "#2f8f6b", "#c39434"]
    total = sum(v for _, v in items) or 1
    cx, cy, r, ir = 116, 92, 62, 38
    a0 = -math.pi / 2
    paths = []
    for i, (_, v) in enumerate(items):
        a1 = a0 + 2 * math.pi * v / total
        large = 1 if (a1 - a0) > math.pi else 0
        x0, y0 = cx + r * math.cos(a0), cy + r * math.sin(a0)
        x1, y1 = cx + r * math.cos(a1), cy + r * math.sin(a1)
        xi0, yi0 = cx + ir * math.cos(a1), cy + ir * math.sin(a1)
        xi1, yi1 = cx + ir * math.cos(a0), cy + ir * math.sin(a0)
        paths.append(f'<path d="M{x0:.1f},{y0:.1f} A{r},{r} 0 {large} 1 {x1:.1f},{y1:.1f} '
                     f'L{xi0:.1f},{yi0:.1f} A{ir},{ir} 0 {large} 0 {xi1:.1f},{yi1:.1f} Z" fill="{colors[i % 4]}"/>')
        a0 = a1
    legend = "".join(
        f'<rect x="216" y="{34 + i * 26}" width="8" height="8" rx="2" fill="{colors[i % 4]}"/>'
        f'<text x="230" y="{42 + i * 26}" font-size="11" fill="#4d635c">{lab} {v}</text>'
        for i, (lab, v) in enumerate(items))
    mid = f'<text x="{cx}" y="{cy + 5}" text-anchor="middle" font-size="16" font-weight="700" fill="#1b2a26">{center or total}</text>'
    return f'<svg viewBox="0 0 {w} {h}" width="100%" height="{h}">{"".join(paths)}{mid}{legend}</svg>'


def radar(labels, values, w=360, h=210):
    cx, cy, r = 180, 104, 68
    n = len(labels)
    colors = "#15564a"

    def pt(i, ratio):
        a = -math.pi / 2 + 2 * math.pi * i / n
        return cx + r * ratio * math.cos(a), cy + r * ratio * math.sin(a)

    rings = []
    for k in (0.25, 0.5, 0.75, 1.0):
        pts = " ".join(f"{pt(i, k)[0]:.1f},{pt(i, k)[1]:.1f}" for i in range(n))
        rings.append(f'<polygon points="{pts}" fill="none" stroke="#e8e7df"/>')
    spokes = "".join(f'<line x1="{cx}" y1="{cy}" x2="{pt(i, 1)[0]:.1f}" y2="{pt(i, 1)[1]:.1f}" stroke="#e8e7df"/>' for i in range(n))
    poly = " ".join(f"{pt(i, min(1, values[i] / 100))[0]:.1f},{pt(i, min(1, values[i] / 100))[1]:.1f}" for i in range(n))
    labs = "".join(f'<text x="{pt(i, 1.22)[0]:.1f}" y="{pt(i, 1.22)[1] + 4:.1f}" text-anchor="middle" font-size="10" fill="#4d635c">{labels[i]}</text>' for i in range(n))
    return (f'<svg viewBox="0 0 {w} {h}" width="100%" height="{h}">{"".join(rings)}{spokes}'
            f'<polygon points="{poly}" fill="{colors}" fill-opacity=".18" stroke="{colors}" stroke-width="1.8"/>{labs}</svg>')


try:
    from pathlib import Path
    ICON_SPRITE = (Path(__file__).parent / "icons.svg").read_text(encoding="utf-8")
except Exception:
    ICON_SPRITE = ""
