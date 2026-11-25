<template>
  <div>
    <div class="page-head">
      <div><h2>证书管理</h2><p class="sub">机构 / 证书管理 · 证书编号唯一，可对外在线验真</p></div>
      <div class="page-actions"><el-button type="primary" @click="verifyVisible = true">在线验真</el-button></div>
    </div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.certs" :filters="filters">
      <template #certNo="{ row }"><span class="mono">{{ row.certNo }}</span></template>
      <template #student="{ row }"><div class="cell-main">{{ row.studentName }}</div><div class="cell-sub">{{ row.levelText }}</div></template>
      <template #score="{ row }"><span class="mono">{{ row.score }}</span></template>
      <template #ops="{ row }">
        <a v-if="row.certUrl" :href="row.certUrl" target="_blank" class="el-button el-button--primary is-link">下载</a>
        <span v-else class="small muted">文件未生成</span>
      </template>
    </TablePage>
    <div class="hint"><b>验真入口</b>：GET /api/cert/verify/{证书编号}，返回学员姓名、项目级别、得分、发证日期与机构名称。</div>

    <el-dialog v-model="verifyVisible" title="证书在线验真" width="460px">
      <el-form label-width="80px">
        <el-form-item label="证书编号">
          <el-input v-model="certNo" placeholder="如 JS-2026-0182" @keyup.enter="doVerify" />
        </el-form-item>
      </el-form>
      <div v-if="certInfo" class="kv" style="margin-top: 6px">
        <div class="k">学员</div><div>{{ certInfo.studentName }}</div>
        <div class="k">级别</div><div>{{ certInfo.levelName }}</div>
        <div class="k">得分</div><div class="mono">{{ certInfo.score }}</div>
        <div class="k">考核日期</div><div>{{ certInfo.examDate }}</div>
        <div class="k">发证日期</div><div>{{ certInfo.issueDate }}</div>
        <div class="k">机构</div><div>{{ certInfo.orgName }}</div>
      </div>
      <template #footer>
        <el-button @click="verifyVisible = false">关闭</el-button>
        <el-button type="primary" @click="doVerify">查询</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { SPORTS } from '../../utils/format'

const table = ref(null)
const verifyVisible = ref(false)
const certNo = ref('')
const certInfo = ref(null)
const columns = [
  { label: '证书编号', slot: 'certNo', minWidth: 150 },
  { label: '学员 / 级别', slot: 'student', minWidth: 150 },
  { label: '得分', slot: 'score', minWidth: 80 },
  { label: '考核日期', prop: 'examDate', minWidth: 110 },
  { label: '发证时间', prop: 'scoreTime', minWidth: 160 }
]
const filters = [
  { key: 'keyword', label: '证书编号 / 学员姓名', type: 'input' },
  { key: 'sport', label: '全部项目', type: 'select', options: SPORTS }
]

async function doVerify() {
  if (!certNo.value) return
  certInfo.value = await api.cert.verify(certNo.value.trim())
}
</script>
