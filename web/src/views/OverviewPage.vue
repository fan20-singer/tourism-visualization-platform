<template>
  <div class="page-container">
    <!-- KPI 指标卡片 -->
    <div class="kpi-row">
      <div class="kpi-card">
        <div class="kpi-icon blue">🏔</div>
        <div class="kpi-info">
          <div class="kpi-label">景点总数</div>
          <div class="kpi-value">{{ stats.totalCount?.toLocaleString() || 0 }}</div>
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon green">🗺</div>
        <div class="kpi-info">
          <div class="kpi-label">覆盖省份</div>
          <div class="kpi-value">{{ stats.totalProvinces || 0 }}</div>
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon orange">💰</div>
        <div class="kpi-info">
          <div class="kpi-label">平均价格</div>
          <div class="kpi-value">¥{{ formatNum(stats.avgPrice) }}</div>
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon purple">📊</div>
        <div class="kpi-info">
          <div class="kpi-label">总销量 / 评论</div>
          <div class="kpi-value">{{ formatLarge(stats.totalSales) }}</div>
        </div>
      </div>
    </div>

    <!-- 第一行：地图 + 价格区间 -->
    <div class="chart-grid chart-grid-3fr2fr" style="margin-bottom: 16px;">
      <div class="chart-card">
        <div class="chart-card-header">
          <span class="chart-card-title">全国景点分布热力图</span>
          <span class="expand-btn" @click="openModal('map', '全国景点分布热力图')" title="放大">⛶</span>
        </div>
        <ChinaMap :data="mapData" />
      </div>
      <div style="display: flex; flex-direction: column; gap: 16px;">
        <div class="chart-card" style="flex: 1;">
          <div class="chart-card-header">
            <span class="chart-card-title">价格区间分布</span>
            <span class="expand-btn" @click="openModal('price', '价格区间分布')" title="放大">⛶</span>
          </div>
          <PieChart :data="priceDistribution" />
        </div>
        <div class="chart-card" style="flex: 1;">
          <div class="chart-card-header">
            <span class="chart-card-title">星级分布</span>
            <span class="expand-btn" @click="openModal('star', '星级分布')" title="放大">⛶</span>
          </div>
          <PieChart :data="starDistribution" />
        </div>
      </div>
    </div>

    <!-- 第二行：省份排行 + 均价 + TOP10销量 -->
    <div class="chart-grid chart-grid-3col" style="margin-bottom: 16px;">
      <div class="chart-card">
        <div class="chart-card-header">
          <span class="chart-card-title">各省景点数量 TOP10</span>
          <span class="expand-btn" @click="openModal('province', '各省景点数量 TOP10')" title="放大">⛶</span>
        </div>
        <ProvinceBar :data="provinceData.slice(0, 10)" />
      </div>
      <div class="chart-card">
        <div class="chart-card-header">
          <span class="chart-card-title">各省平均票价</span>
          <span class="expand-btn" @click="openModal('priceAvg', '各省平均票价')" title="放大">⛶</span>
        </div>
        <ColumnChart :data="provinceAvgPrice.slice(0, 10)" />
      </div>
      <div class="chart-card">
        <div class="chart-card-header">
          <span class="chart-card-title">热门景点销量 TOP10</span>
          <span class="expand-btn" @click="openModal('sales', '热门景点销量 TOP10')" title="放大">⛶</span>
        </div>
        <TopSalesBar :data="topSales" />
      </div>
    </div>

    <!-- 全屏图表弹窗 -->
    <ChartModal v-if="modalVisible" :title="modalTitle" @close="modalVisible = false">
      <ChinaMap v-if="modalChart === 'map'" :data="mapData" />
      <PieChart v-else-if="modalChart === 'price'" :data="priceDistribution" />
      <PieChart v-else-if="modalChart === 'star'" :data="starDistribution" />
      <ProvinceBar v-else-if="modalChart === 'province'" :data="provinceData.slice(0, 10)" />
      <ColumnChart v-else-if="modalChart === 'priceAvg'" :data="provinceAvgPrice.slice(0, 10)" />
      <TopSalesBar v-else-if="modalChart === 'sales'" :data="topSales" />
    </ChartModal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import ChinaMap from '../components/ChinaMap.vue'
import ProvinceBar from '../components/ProvinceBar.vue'
import PieChart from '../components/PieChart.vue'
import ColumnChart from '../components/ColumnChart.vue'
import TopSalesBar from '../components/TopSalesBar.vue'
import ChartModal from '../components/ChartModal.vue'
import {
  getOverviewStats, getProvinceCount, getProvinceAvgPrice,
  getPriceDistribution, getStarDistribution, getTopSales, getMapData
} from '../api'

const stats = ref({})
const provinceData = ref([])
const provinceAvgPrice = ref([])
const priceDistribution = ref([])
const starDistribution = ref([])
const topSales = ref([])
const mapData = ref([])

// 弹窗状态
const modalVisible = ref(false)
const modalTitle = ref('')
const modalChart = ref('')

function openModal(chart, title) {
  modalChart.value = chart
  modalTitle.value = title
  modalVisible.value = true
}

function formatNum(val) {
  return val ? Number(val).toFixed(0) : '0'
}

function formatLarge(val) {
  if (!val) return '0'
  const n = Number(val)
  if (n >= 10000) return (n / 10000).toFixed(1) + '万'
  return n.toLocaleString()
}

onMounted(async () => {
  try {
    const [s, pc, pap, pd, sd, ts, md] = await Promise.all([
      getOverviewStats(),
      getProvinceCount(),
      getProvinceAvgPrice(),
      getPriceDistribution(),
      getStarDistribution(),
      getTopSales(10),
      getMapData()
    ])
    stats.value = s.data
    provinceData.value = pc.data
    provinceAvgPrice.value = pap.data
    priceDistribution.value = pd.data
    starDistribution.value = sd.data
    topSales.value = ts.data
    mapData.value = md.data
  } catch (e) {
    console.error('数据加载失败:', e)
  }
})
</script>
