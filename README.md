# 基于SpringBoot+Vue的青少年体育培训考级与成长档案系统

**项目编号** `NEW-058`  
**技术栈** Spring Boot / Vue / MySQL

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 NEW-058，基于SpringBoot+Vue的青少年体育培训考级与成长档案系统」。具体材料以回复为准。

## 项目简介

按项目建立考级标准与课程体系，学员上课打卡积累课时，达标后报名考级，成绩与证书归档，生成可视化成长档案。

青少年体育培训（篮球、游泳、跆拳道）有考级体系，但家长不知道孩子到了几级、下次考级什么时候。教练评语写在纸上，学期末就丢了。

#### 适用角色

- **家长**　查看课时与成长档案、报名考级、缴费。
- **教练**　上课点名、填写评语、考级评定。
- **机构**　课程与考级标准、排考、证书发放。

#### 核心功能

**教学与档案**

- **上课打卡**　教练点名，记课时与技能点。
- **成长档案**　课时曲线、技能雷达、证书墙。

- **报考校验**　课时与级别达标才可报名。

#### 业务流程与规则

**核心业务流程**

机构维护项目、级别标准与课程体系。学员报名课程，按周上课打卡积累课时。教练每阶段填写评语与技能达标情况。达到报考条件后家长报名考级。考级现场评分，通过后生成等级证书。成长档案汇总课时、技能、证书与照片。

**关键业务规则**

课时未达最低要求不可报名对应级别考级。考级不通过需间隔 30 天方可重考。

#### 系统设计

- **分层约定**　Controller 只做参数校验与协议转换，业务规则全部落在 Service，Mapper 只负责数据访问。跨表事务在 Service 层用 @Transactional 声明，禁止在 Controller 中开启事务。

#### 业务数据

- **级别标准**　相关记录包括项目、级别、级别名、达标要求、最低课时、考级费用。
- **学员**　相关记录包括姓名、出生日期、项目、当前级别、累计课时、教练。
- **上课记录**　相关记录包括学员、上课日期、课时、本次技能点、教练评语、教练。
- **考级安排**　相关记录包括项目、级别、考试日期、地点、名额。
- **考级成绩**　相关记录包括考级、学员、得分、是否通过、证书编号、证书文件。

#### 技术栈与数据关联

案例采用 Spring Boot、MyBatis-Plus、Vue 3、Element Plus 和 MySQL。前端按角色提供操作页面、详情和查询入口，后端集中处理数据校验和业务状态，数据库保存流程各阶段产生的记录。阅读项目时可以先用级别标准、学员、上课记录定位核心数据，再对照页面操作前后的记录变化。查看业务页面时，可以把当前状态、提交人和处理结果放在一起核对。同一条记录从办理页面进入汇总查询之后，可以继续按对应业务条件回查详情，便于解释统计结果来自哪些操作。

## 界面截图

[![项目界面 1](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/01.jpg)
[![项目界面 2](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-058/10.jpg)

### 功能要点

- 教学与档案

- 考级

- 机构管理

### 演示视频

原项目包含演示视频。联系时发送「领取项目 NEW-058」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
