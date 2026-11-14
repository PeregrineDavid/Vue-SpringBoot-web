<template>
  <section class="admin-page">
    <header class="page-head">
      <h1>访问统计</h1>
      <div class="head-actions">
        <span class="muted">按 Asia/Shanghai 自然日聚合</span>
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
    </header>

    <el-alert v-if="errorMessage" :title="errorMessage" type="error" show-icon :closable="false" class="state-block">
      <el-button size="small" @click="load">重试</el-button>
    </el-alert>

    <template v-else>
      <div class="stat-grid">
        <div class="stat-card">
          <span class="stat-label">近 7 天 PV</span>
          <strong class="stat-value">{{ overview?.totalPv ?? '—' }}</strong>
        </div>
        <div class="stat-card">
          <span class="stat-label">近 7 天 UV</span>
          <strong class="stat-value">{{ overview?.totalUv ?? '—' }}</strong>
        </div>
        <div class="stat-card">
          <span class="stat-label">有访问的页面</span>
          <strong class="stat-value">{{ overview?.topPages.length ?? 0 }}</strong>
        </div>
      </div>

      <div ref="chartRef" class="chart-box" role="img" aria-label="近 7 天 PV 与 UV 趋势图"></div>

      <el-table :data="overview?.topPages ?? []" border empty-text="暂无数据" class="state-block">
        <el-table-column prop="pagePath" label="页面" min-width="240" show-overflow-tooltip />
        <el-table-column prop="pv" label="PV" width="120" />
        <el-table-column prop="uv" label="UV" width="120" />
      </el-table>

      <p class="muted">
        数据来自每日 00:10 的聚合表；当天的数据需等聚合任务跑过才会出现（可用后端 /aggregate 接口手动补算）。
      </p>
    </template>
  </section>
</template>

<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { ElAlert, ElButton, ElTable, ElTableColumn } from 'element-plus'
import * as echarts from 'echarts/core'
import { BarChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getAnalyticsOverview } from '@/api/admin'
import type { AnalyticsOverview } from '@/types/api'

echarts.use([BarChart, GridComponent, TooltipComponent, LegendComponent, CanvasRenderer])

const overview = ref<AnalyticsOverview | null>(null)
const loading = ref(false)
const errorMessage = ref('')
const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

function renderChart(): void {
  if (!chartRef.value || !overview.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  const days = overview.value.days
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['PV', 'UV'], top: 0 },
    grid: { left: 44, right: 40, top: 44, bottom: 32 },
    xAxis: { type: 'category', boundaryGap: false, data: days.map((d) => d.date.slice(5)) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      { name: 'PV', type: 'bar', barMaxWidth: 28, data: days.map((d) => d.pv) },
      { name: 'UV', type: 'bar', barMaxWidth: 28, data: days.map((d) => d.uv) }
    ]
  })
}

async function load(): Promise<void> {
  loading.value = true
  errorMessage.value = ''
  try {
    overview.value = await getAnalyticsOverview(7)
    await nextTick()
    renderChart()
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '加载失败'
  } finally {
    loading.value = false
  }
}

function onResize(): void {
  chart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
  chart = null
})
</script>