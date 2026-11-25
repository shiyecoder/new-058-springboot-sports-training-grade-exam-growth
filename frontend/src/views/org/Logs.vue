<template>
  <div>
    <div class="page-head"><div><h2>操作日志</h2><p class="sub">机构 / 操作日志 · AOP 统一记录后台写操作</p></div></div>
    <TablePage :columns="columns" :fetch="api.org.logs" :filters="filters">
      <template #op="{ row }"><div class="cell-main">{{ row.action }}</div><div class="cell-sub mono">{{ row.requestUri }}</div></template>
      <template #cost="{ row }"><span class="mono">{{ row.costMs }}ms</span></template>
    </TablePage>
  </div>
</template>

<script setup>
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'

const columns = [
  { label: '时间', prop: 'createTime', minWidth: 160 },
  { label: '操作人', prop: 'operatorName', minWidth: 90 },
  { label: '模块', prop: 'module', minWidth: 100 },
  { label: '操作', slot: 'op', minWidth: 260 },
  { label: '方法', prop: 'requestMethod', minWidth: 80 },
  { label: 'IP', prop: 'ip', minWidth: 120 },
  { label: '耗时', slot: 'cost', minWidth: 80 }
]
const filters = [
  { key: 'module', label: '全部模块', type: 'select', options: ['课程管理', '学员档案', '考级安排', '考级报名', '成绩录入', '证书管理', '公告管理', '用户管理', '角色权限', '上课打卡', '课程报名'] },
  { key: 'keyword', label: '操作 / 请求地址', type: 'input' }
]
</script>
