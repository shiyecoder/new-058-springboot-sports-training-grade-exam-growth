<template>
  <div>
    <div class="page-head">
      <div><h2>菜单管理</h2><p class="sub">机构 / 菜单管理 · 维护菜单树与路由地址</p></div>
      <div class="page-actions"><el-button type="primary" @click="openForm()">新增菜单</el-button></div>
    </div>
    <div class="card">
      <el-table :data="tree" row-key="id" default-expand-all :tree-props="{ children: 'children' }" v-loading="loading">
        <el-table-column prop="name" label="菜单名称" min-width="180" />
        <el-table-column label="路由地址" min-width="180"><template #default="{ row }"><span class="mono small">{{ row.path || '—' }}</span></template></el-table-column>
        <el-table-column prop="icon" label="图标" width="120" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="可见" width="90">
          <template #default="{ row }"><span class="tag" :class="row.visible ? 'ok' : 'info'">{{ row.visible ? '显示' : '隐藏' }}</span></template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="hint"><b>注意</b>：「菜单管理」本身不会出现在角色分配列表里（模板要求 12），但保留在此页面可维护。</div>

    <el-dialog v-model="visible" :title="form.id ? '编辑菜单' : '新增菜单'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="上级菜单">
          <el-select v-model="form.parentId" style="width: 100%">
            <el-option label="（一级菜单）" :value="0" />
            <el-option v-for="m in flatParents" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="路由地址"><el-input v-model="form.path" placeholder="/org/xxx（一级分组可留空）" /></el-form-item>
        <el-form-item label="图标标识"><el-input v-model="form.icon" placeholder="odometer / book / medal" /></el-form-item>
        <el-row :gutter="18">
          <el-col :span="12"><el-form-item label="排序"><el-input-number v-model="form.sort" :min="1" :max="99" controls-position="right" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="可见">
            <el-select v-model="form.visible" style="width: 100%"><el-option label="显示" :value="1" /><el-option label="隐藏" :value="0" /></el-select>
          </el-form-item></el-col>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'

const tree = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({})

const flatParents = computed(() => tree.value.filter((n) => n.path === null || n.path === undefined))

async function load() {
  loading.value = true
  try {
    tree.value = await api.org.menus(true)
  } finally {
    loading.value = false
  }
}

function openForm(row) {
  Object.keys(form).forEach((k) => delete form[k])
  Object.assign(form, row ? { ...row } : { parentId: 0, visible: 1, sort: 99, type: 1 })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.org.saveMenu(form)
    ElMessage.success('已保存')
    visible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!(await confirmBox(`确定删除菜单「${row.name}」？`))) return
  await api.org.deleteMenu(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>
