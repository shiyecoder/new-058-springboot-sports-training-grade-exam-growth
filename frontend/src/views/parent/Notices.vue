<template>
  <div v-loading="loading">
    <div class="sec-title" style="margin-top: 4px">
      <h3>公告</h3>
      <span class="small muted">共 {{ notices.length }} 条</span>
    </div>

    <div class="card">
      <div v-for="n in notices" :key="n.id" class="notice-item">
        <div class="d">
          <b>{{ day(n.publishAt) }}</b>
          {{ month(n.publishAt) }}
        </div>
        <div style="flex: 1; min-width: 0">
          <div style="display: flex; align-items: center; gap: 10px">
            <span style="font-weight: 600">{{ n.title }}</span>
            <span class="tag info">{{ targetLabel(n.targetRole) }}</span>
          </div>
          <div class="small muted" style="margin-top: 4px; line-height: 1.7; white-space: pre-wrap">{{ n.content }}</div>
          <div class="small muted" style="margin-top: 6px">发布 {{ fmtTime(n.publishAt) }}</div>
        </div>
      </div>
      <el-empty v-if="!loading && !notices.length" description="暂无公告" :image-size="80" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../../api'
import { fmtDate, fmtTime } from '../../utils/format'

const loading = ref(false)
const notices = ref([])

const day = (v) => fmtDate(v).slice(8)
const month = (v) => fmtDate(v).slice(0, 7)
const targetLabel = (r) => (r === 'PARENT' ? '家长' : r === 'COACH' ? '教练' : '全体')

onMounted(async () => {
  loading.value = true
  try {
    notices.value = await api.parent.notices()
  } finally {
    loading.value = false
  }
})
</script>
