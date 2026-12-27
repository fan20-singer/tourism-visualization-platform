<template>
  <div ref="chartRef" class="chart-body"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({ data: { type: Array, default: () => [] } })
const chartRef = ref(null)
let chart = null

function initChart() {
  if (!chartRef.value || !props.data.length) return
  if (chart) chart.dispose()
  chart = echarts.init(chartRef.value)

  const sorted = [...props.data].sort((a, b) => a.sales - b.sales)
  const names = sorted.map(d => d.name.length > 8 ? d.name.slice(0, 8) + '...' : d.name)
  const values = sorted.map(d => d.sales)

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        const orig = sorted[params[0].dataIndex]
        return `${orig.name}<br/>城市: ${orig.city}<br/>销量: ${orig.sales.toLocaleString()}`
      }
    },
    grid: { left: '3%', right: '12%', top: '5%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'value',
      axisLabel: { color: '#94a3b8', formatter: v => v >= 1000 ? (v / 1000) + 'k' : v },
      splitLine: { lineStyle: { color: '#1e293b' } },
      axisLine: { lineStyle: { color: '#334155' } }
    },
    yAxis: {
      type: 'category',
      data: names,
      axisLabel: { color: '#94a3b8', fontSize: 10 },
      axisLine: { lineStyle: { color: '#334155' } }
    },
    series: [{
      type: 'bar',
      data: values.map((v, i) => ({
        value: v,
        itemStyle: {
          borderRadius: [0, 4, 4, 0],
          color: i >= sorted.length - 3
            ? new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#f59e0b' }, { offset: 1, color: '#ef4444' }
              ])
            : new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#1d4ed8' }, { offset: 1, color: '#60a5fa' }
              ])
        }
      })),
      label: { show: true, position: 'right', color: '#94a3b8', fontSize: 10 }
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
