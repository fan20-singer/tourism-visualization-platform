<template>
  <div ref="chartRef" class="chart-body"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  data: { type: Array, default: () => [] },
  title: { type: String, default: '' }
})
const chartRef = ref(null)
let chart = null

function initChart() {
  if (!chartRef.value || !props.data.length) return
  if (chart) chart.dispose()
  chart = echarts.init(chartRef.value)

  const names = props.data.map(d => d.name)
  const values = props.data.map(d => d.value)

  chart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', top: '10%', bottom: '8%', containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: { color: '#94a3b8', fontSize: 10, rotate: 30 },
      axisLine: { lineStyle: { color: '#334155' } }
    },
    yAxis: {
      type: 'value',
      name: '均价 (¥)',
      nameTextStyle: { color: '#94a3b8' },
      axisLabel: { color: '#94a3b8' },
      splitLine: { lineStyle: { color: '#1e293b' } },
      axisLine: { lineStyle: { color: '#334155' } }
    },
    series: [{
      type: 'bar',
      data: values.map(v => ({
        value: v,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#8b5cf6' },
            { offset: 1, color: '#3b82f6' }
          ])
        }
      })),
      barWidth: '60%',
      itemStyle: { borderRadius: [6, 6, 0, 0] }
    }]
  })
}

onMounted(() => initChart())
watch(() => props.data, initChart, { deep: true })
const resize = () => chart?.resize()
window.addEventListener('resize', resize)
onUnmounted(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
})
</script>
