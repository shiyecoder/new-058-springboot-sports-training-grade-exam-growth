<template>
  <div>
    <div class="page-head">
      <div><h2>级别标准</h2><p class="sub">机构 / 级别标准 · 课时达标是考级报名的前置条件</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">新增级别</el-button></div>
    </div>
    <TablePage ref="table" :columns="columns" :fetch="api.org.levels" :filters="filters">
      <template #level="{ row }"><span class="tag level">{{ row.sport }}{{ LEVEL_CN[row.levelNo] }}</span></template>
      <template #minHours="{ row }"><span class="mono">{{ row.minHours }}</span></template>
      <template #fee="{ row }"><span class="mono">{{ money(row.fee) }}</span></template>
      <template #ops="{ row }">
        <el-button link type="primary" @click="openForm(row)">编辑</el-button>
        <el-button link type="danger" @click="remove(row)">删除</el-button>
      </template>
    </TablePage>
    <div class="hint"><b>报考校验规则</b>：学员累计课时 ≥ 该级别最低课时，且距上次未通过满 30 天，家长端才显示「可报名」。</div>

    <el-dialog v-model="visible" :title="form.id ? '编辑级别' : '新增级别'" width="580px">
      <el-form :model="form" label-width="88px">
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="项目">
            <el-select v-model="form.sport" style="width: 100%"><el-option v-for="s in SPORTS" :key="s" :label="s" :value="s" /></el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="级别">
            <el-select v-model="form.levelNo" style="width: 100%">
              <el-option v-for="n in 5" :key="n" :label="LEVEL_CN[n]" :value="n" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-form-item label="级别名"><el-input v-model="form.name" placeholder="如：基础班 / 黄带" /></el-form-item>
        <el-form-item label="达标要求"><el-input v-model="form.requirements" type="textarea" :rows="3" maxlength="200" show-word-limit /></el-form-item>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="最低课时"><el-input-number v-model="form.minHours" :min="0" :step="4" controls-position="right" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="考级费用"><el-input-number v-model="form.fee" :min="0" :step="20" controls-position="right" style="width: 100%" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import TablePage from '../../components/TablePage.vue'
import { confirmBox } from '../../utils/confirm'
import { LEVEL_CN, SPORTS, money } from '../../utils/format'

const table = ref(null)
const visible = ref(false)
const saving = ref(false)
const form = reactive({})
const columns = [
  { label: '级别', slot: 'level', minWidth: 110 },
  { label: '级别名', prop: 'name', minWidth: 90 },
  { label: '达标要求', prop: 'requirements', minWidth: 300 },
  { label: '最低课时', slot: 'minHours', minWidth: 90 },
  { label: '考级费用', slot: 'fee', minWidth: 100 }
]
const filters = [{ key: 'sport', label: '全部项目', type: 'select', options: SPORTS }]

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row } : { sport: '篮球', levelNo: 1, minHours: 24, fee: 200 })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.org.saveLevel(form)
    ElMessage.success('已保存')
    visible.value = false
    table.value.reload()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!(await confirmBox(`确定删除「${row.sport}${LEVEL_CN[row.levelNo]}」？`))) return
  await api.org.deleteLevel(row.id)
  ElMessage.success('已删除')
  table.value.reload()
}
</script>
