<template>
  <div class="page-container">
    <!-- 散点图和表格行 -->
    <div class="chart-grid chart-grid-2col" style="margin-bottom: 16px;">
      <div class="chart-card">
        <div class="chart-card-header">
          <span class="chart-card-title">价格 vs 评分散点图</span>
        </div>
        <ScorePriceScatter :data="scorePriceData" />
      </div>
      <div class="chart-card">
        <div class="chart-card-header">
          <span class="chart-card-title">免费 vs 收费景点占比</span>
        </div>
        <PieChart :data="freeStats" />
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="chart-card" style="margin-bottom: 16px;">
      <div class="chart-card-header">
        <span class="chart-card-title">景点数据明细</span>
      </div>
      <div class="search-bar">
        <input 
          class="search-input" 
          v-model="keyword" 
          placeholder="搜索景点名称、城市或省份..." 
          @keyup.enter="search"
        />
        <button class="search-btn" @click="search">搜索</button>
      </div>
      <div style="overflow-x: auto;">
        <table class="data-table">
          <thead>
            <tr>
              <th style="min-width: 120px;">名称</th>
              <th>城市</th>
              <th>省份</th>
              <th>星级</th>
              <th>评分</th>
              <th>价格</th>
              <th>销量</th>
              <th>免费</th>
              <th style="min-width: 200px;">简介</th>
              <th style="min-width: 200px;">地址</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in tableData" :key="item.id">
              <td style="color: #e2e8f0; max-width: 180px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;" :title="item.name">{{ item.name }}</td>
              <td>{{ item.city }}</td>
              <td>{{ item.province }}</td>
              <td>
                <span v-if="item.starLevel === '5A'" style="color: #f59e0b;">5A</span>
                <span v-else-if="item.starLevel === '4A'" style="color: #8b5cf6;">4A</span>
                <span v-else-if="item.starLevel === '3A'" style="color: #10b981;">3A</span>
                <span v-else style="color: #64748b;">未评级</span>
              </td>
              <td>{{ item.score?.toFixed(1) || '-' }}</td>
              <td>¥{{ item.price || 0 }}</td>
              <td>{{ (item.sales || 0).toLocaleString() }}</td>
              <td>
                <span v-if="item.isFree" style="color: #10b981;">免费</span>
                <span v-else style="color: #94a3b8;">收费</span>
              </td>
              <td style="max-width: 220px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: #94a3b8; font-size: 12px;" :title="item.intro">{{ item.intro || '-' }}</td>
              <td style="max-width: 220px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; color: #94a3b8; font-size: 12px;" :title="item.address">{{ item.address || '-' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <!-- 分页 -->
      <div class="pagination">
        <button class="page-btn" :disabled="currentPage <= 1" @click="goPage(currentPage - 1)">上一页</button>
        <button 
          v-for="p in displayPages" :key="p"
          class="page-btn" :class="{ active: p === currentPage }"
          @click="goPage(p)"
        >{{ p }}</button>
        <button class="page-btn" :disabled="currentPage >= totalPages" @click="goPage(currentPage + 1)">下一页</button>
        <span style="color: #94a3b8; font-size: 13px; align-self: center; margin-left: 12px;">
          共 {{ totalElements }} 条
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import ScorePriceScatter from '../components/ScorePriceScatter.vue'
import PieChart from '../components/PieChart.vue'
import { getScorePrice, getFreeStats, getList } from '../api'

const scorePriceData = ref([])
const freeStats = ref([])
const tableData = ref([])
const keyword = ref('')
const currentPage = ref(1)
const totalPages = ref(1)
const totalElements = ref(0)
const pageSize = 15

const displayPages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

async function loadTable() {
  try {
    const res = await getList(keyword.value || null, currentPage.value, pageSize)
    tableData.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) {
    console.error('表格数据加载失败:', e)
  }
}

function search() {
  currentPage.value = 1
  loadTable()
}

function goPage(p) {
  if (p < 1 || p > totalPages.value) return
  currentPage.value = p
  loadTable()
}

onMounted(async () => {
  try {
    const [sp, fs] = await Promise.all([
      getScorePrice(200),
      getFreeStats()
    ])
    scorePriceData.value = sp.data
    freeStats.value = fs.data
  } catch (e) {
    console.error('数据加载失败:', e)
  }
  loadTable()
})
</script>
