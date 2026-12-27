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

  chart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (p) => {
        const d = p.data
        return `${d[2]}<br/>评分: ${d[3]} 分<br/>价格: ¥${d[4]}<br/>销量: ${(d[5] || 0).toLocaleString()}`
      }
    },
    grid: { left: '8%', right: '8%', top: '10%', bottom: '10%' },
    xAxis: {
      type: 'value',
      name: '价格 (¥)',
      nameTextStyle: { color: '#94a3b8' },
      axisLabel: { color: '#94a3b8' },
      splitLine: { lineStyle: { color: '#1e293b' } },
      axisLine: { lineStyle: { color: '#334155' } }
    },
    yAxis: {
      type: 'value',
      name: '评分',
      nameTextStyle: { color: '#94a3b8' },
      axisLabel: { color: '#94a3b8' },
      splitLine: { lineStyle: { color: '#1e293b' } },
      axisLine: { lineStyle: { color: '#334155' } }
    },
    series: [{
      type: 'scatter',
      data: props.data.map(d => [
        d.price, d.score, d.name, d.score, d.price, d.sales, d.starLevel
      ]),
      symbolSize: (val) => Math.max(6, Math.sqrt(val[5] || 1) / 10),
      itemStyle: {
        color: new echarts.graphic.RadialGradient(0.4, 0.3, 1, [
          { offset: 0, color: '#60a5fa' },
          { offset: 1, color: '#1d4ed8' }
        ])
      },
      emphasis: {
        itemStyle: { borderColor: '#fff', borderWidth: 2 }
      }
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
