<template>
  <div class="app">
    <nav class="top-nav" v-if="showNav">
      <span class="nav-title">🏔 旅游景点大数据可视化平台</span>
      <div class="nav-tabs">
        <router-link to="/overview" class="nav-tab" active-class="active">
          全国概览
        </router-link>
        <router-link to="/analysis" class="nav-tab" active-class="active">
          数据分析
        </router-link>
        <router-link to="/admin" class="nav-tab" active-class="active">
          数据管理
        </router-link>
      </div>
    </nav>
    <router-view />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const showNav = computed(() => {
  return !['/login', '/register'].includes(route.path)
})
</script>
