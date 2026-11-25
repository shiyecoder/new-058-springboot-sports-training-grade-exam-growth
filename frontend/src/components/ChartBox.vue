<template>
  <div ref="el" class="chart-box" :style="{ height: height }"></div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

/**
 * 图表容器：统一主题色序与字体，跟随容器尺寸自适应。
 * 看板里所有图都用它，保证多图并排时配色与字号一致（design-system 第 5 节图表色序）。
 */
const props = defineProps({
  option: { type: Object, required: true },
  height: { type: String, default: '200px' }
})

const el = ref(null)
let chart = null
let ro = null
let raf = 0

const PALETTE = ['#15564a', '#ef7c34', '#2f8f6b', '#c39434', '#6b8079', '#b6452f']

function render() {
  if (!chart) return
  chart.setOption(
    {
      color: PALETTE,
      textStyle: { fontFamily: 'PingFang SC, Microsoft YaHei, sans-serif', color: '#4d635c' },
      tooltip: { confine: true, textStyle: { fontSize: 12 } },
      grid: { left: 6, right: 10, top: 24, bottom: 2, containLabel: true },
      ...props.option
    },
    true
  )
}

onMounted(() => {
  chart = echarts.init(el.value)
  render()
  // rAF 延后一帧 resize，避免 ResizeObserver loop 警告
  ro = new ResizeObserver(() => {
    if (raf) return
    raf = requestAnimationFrame(() => {
      raf = 0
      chart && chart.resize()
    })
  })
  ro.observe(el.value)
})

watch(() => props.option, render, { deep: true })

onBeforeUnmount(() => {
  raf && cancelAnimationFrame(raf)
  raf = 0
  ro && ro.disconnect()
  chart && chart.dispose()
  chart = null
})
</script>

<style scoped>
.chart-box {
  width: 100%;
  min-height: 110px;
}
</style>
