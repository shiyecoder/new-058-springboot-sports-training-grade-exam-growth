<template>
  <div>
    <div class="page-head">
      <div><h2>角色权限</h2><p class="sub">机构 / 角色权限 · 为角色分配后台菜单</p></div>
      <div class="page-actions"><el-button type="primary" :loading="saving" @click="save">保存权限</el-button></div>
    </div>
    <div style="display: grid; grid-template-columns: 280px 1fr; gap: 14px">
      <div class="card">
        <div class="card-head"><b>角色列表</b><span>{{ roles.length }} 个</span></div>
        <div
          v-for="r in roles"
          :key="r.id"
          class="role-item"
          :class="{ on: current && current.id === r.id }"
          @click="select(r)"
        >
          <div>
            <div class="cell-main">{{ r.name }}</div>
            <div class="cell-sub mono">{{ r.code }} · {{ r.userCount }} 人</div>
          </div>
          <el-icon><ArrowRight /></el-icon>
        </div>
        <div class="hint" style="margin-top: 14px"><b>说明</b>：家长门户为固定导航，不在此处配置。</div>
      </div>
      <div class="card">
        <div class="card-head"><b>菜单权限</b><span>{{ current ? current.name : '请选择角色' }}</span></div>
        <el-tree
          ref="tree"
          :data="menuTree"
          node-key="id"
          show-checkbox
          default-expand-all
          :props="{ label: 'name', children: 'children' }"
          empty-text="暂无菜单"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'
import { api } from '../../api'

const roles = ref([])
const current = ref(null)
const menuTree = ref([])
const tree = ref(null)
const saving = ref(false)

async function select(role) {
  current.value = role
  const ids = await api.org.roleMenus(role.id)
  await nextTick()
  // 只勾叶子节点，父节点由 el-tree 半选态自动计算
  const leafIds = []
  const walk = (nodes) => nodes.forEach((n) => {
    if (n.children && n.children.length) walk(n.children)
    else if (ids.includes(n.id)) leafIds.push(n.id)
  })
  walk(menuTree.value)
  tree.value && tree.value.setCheckedKeys(leafIds)
}

async function save() {
  if (!current.value) return
  saving.value = true
  try {
    const ids = [...tree.value.getCheckedKeys(), ...tree.value.getHalfCheckedKeys()]
    await api.org.saveRoleMenus(current.value.id, { menuIds: ids })
    ElMessage.success('权限已保存，该角色下次登录生效')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  roles.value = await api.org.roles()
  menuTree.value = await api.org.menus(false)
  if (roles.value.length) await select(roles.value[0])
})
</script>

<style scoped>
.role-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 10px 12px; border-radius: 8px; border: 1px solid transparent; cursor: pointer;
}
.role-item:hover { background: #fafaf7; }
.role-item.on { background: #e6f0ed; border-color: #b9d3cc; }
</style>
