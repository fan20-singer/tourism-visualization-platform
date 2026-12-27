<template>
  <div ref="chartRef" class="chart-body"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({ data: { type: Array, default: () => [] } })
const chartRef = ref(null)
let chart = null
let geoJson = null

async function initChart() {
  if (!chartRef.value || !props.data.length) return

  if (!geoJson) {
    try {
      const resp = await fetch('https://geo.datav.aliyun.com/areas_v3/bound/100000_full.json')
      geoJson = await resp.json()
      echarts.registerMap('china', geoJson)
    } catch (e) {
      console.warn('地图加载失败，使用简化模式')
    }
  }

  if (chart) chart.dispose()
  chart = echarts.init(chartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: (p) => {
        if (p.componentSubType === 'scatter' || p.componentType === 'series') {
          return `${p.name}<br/>销量: ${p.value[2]?.toLocaleString() || 0}`
        }
        return p.name
      }
    },
    geo: {
      map: 'china',
      roam: true,
      zoom: 1.2,
      center: [104, 36],
      itemStyle: {
        areaColor: '#0f172a',
        borderColor: '#1e3a5f',
        borderWidth: 1
      },
      emphasis: {
        itemStyle: { areaColor: '#1e293b' },
        label: { color: '#fff' }
      }
    },
    visualMap: {
      min: 0,
      max: Math.max(...props.data.map(d => d.sales || 0), 1000),
      calculable: true,
      inRange: { color: ['#60a5fa', '#3b82f6', '#1d4ed8', '#7c3aed'] },
      textStyle: { color: '#94a3b8' },
      left: 20,
      bottom: 20
    },
    series: [{
      type: 'scatter',
      coordinateSystem: 'geo',
      data: props.data.map(d => ({
        name: d.name,
        value: [d.longitude, d.latitude, d.sales || 0]
      })),
      symbolSize: (val) => Math.max(4, Math.sqrt(val[2] || 1) / 8),
      itemStyle: {
        color: '#3b82f6',
        shadowBlur: 10,
        shadowColor: 'rgba(59,130,246,0.5)'
      },
      emphasis: {
        itemStyle: { borderColor: '#fff', borderWidth: 2 }
      }
    }]
  }

  chart.setOption(option)
}

onMounted(() => initChart())
watch(() => props.data, () => initChart(), { deep: true })

const resize = () => chart?.resize()
window.addEventListener('resize', resize)
onUnmounted(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
})
</script>
