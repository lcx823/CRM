<template>
  <div v-loading="loading" class="page">
    <PageHead title="统计报表" subtitle="从漏斗、构成、业绩与趋势四个维度，读懂客户经营的当下。">
      <template #eyebrow>ANALYTICS · 经营分析</template>
      <template #actions>
        <span class="mono refresh-time">更新于 {{ updatedAt }}</span>
        <el-button @click="load">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </template>
    </PageHead>

    <section class="report-band reveal">
      <div class="band-grid"></div>
      <div class="band-copy">
        <span class="eyebrow band-eyebrow">BUSINESS OVERVIEW · 经营总览</span>
        <h2 class="band-title">本年度客户经营数据</h2>
        <p class="band-desc">
          赢单金额与在途商机同步呈现，帮助管理者判断当前销售健康度与资源投入方向。
        </p>
      </div>
      <div class="band-metrics">
        <div class="band-metric">
          <span class="band-label">赢单金额</span>
          <span class="band-value">¥ {{ money(overview.wonAmount) }}</span>
        </div>
        <div class="band-metric">
          <span class="band-label">在途商机</span>
          <span class="band-value">¥ {{ money(overview.pipelineAmount) }}</span>
        </div>
        <div class="band-metric">
          <span class="band-label">赢单转化率</span>
          <span class="band-value">{{ overview.conversionRate ?? 0 }}<small>%</small></span>
        </div>
        <div class="band-metric">
          <span class="band-label">客户总量</span>
          <span class="band-value">{{ overview.totalCustomers ?? 0 }}<small>家</small></span>
        </div>
      </div>
    </section>

    <div class="report-grid">
      <section class="paper-card card-pad funnel-panel reveal reveal-1">
        <div class="card-head">
          <div>
            <h3 class="card-title">销售漏斗</h3>
            <p class="card-desc">各阶段商机数量与金额分布</p>
          </div>
          <span class="badge badge--cinnabar">累计 {{ money(funnel.totalAmount) }}</span>
        </div>
        <ChartBox :option="funnelOption" height="330px" />
        <div class="stage-table">
          <div v-for="(stage, index) in funnelStages" :key="stage.code" class="stage-row">
            <span class="stage-index mono">{{ String(index + 1).padStart(2, '0') }}</span>
            <span class="stage-dot" :style="{ background: stage.color }"></span>
            <span class="stage-name">{{ stage.name }}</span>
            <span class="stage-count">{{ stage.count }} 个</span>
            <span class="stage-amount">{{ money(stage.amount) }}</span>
          </div>
        </div>
      </section>

      <section class="paper-card card-pad industry-panel reveal reveal-1">
        <div class="card-head">
          <div>
            <h3 class="card-title">客户构成</h3>
            <p class="card-desc">按行业划分的客户结构</p>
          </div>
        </div>
        <ChartBox :option="industryOption" height="280px" />
        <div class="industry-list">
          <div v-for="(item, index) in industry" :key="item.name" class="industry-row">
            <span class="legend-dot" :style="{ background: palette[index % palette.length] }"></span>
            <span class="industry-name">{{ item.name }}</span>
            <span class="industry-bar">
              <i :style="{ width: industryPercent(item), background: palette[index % palette.length] }"></i>
            </span>
            <span class="industry-value mono">{{ item.value }} 家</span>
          </div>
        </div>
      </section>

      <section class="paper-card card-pad performance-panel reveal reveal-2">
        <div class="card-head">
          <div>
            <h3 class="card-title">员工业绩</h3>
            <p class="card-desc">按赢单金额排名，对比客户与工单承载</p>
          </div>
          <div class="trend-legend">
            <span><i class="legend-dot" style="background: #b33a24"></i>赢单金额</span>
            <span><i class="legend-dot" style="background: #c9ae83"></i>在途商机</span>
          </div>
        </div>
        <ChartBox :option="performanceOption" height="300px" />
      </section>

      <section class="paper-card card-pad service-panel reveal reveal-2">
        <div class="card-head">
          <div>
            <h3 class="card-title">服务工单结构</h3>
            <p class="card-desc">工单状态分布与闭环情况</p>
          </div>
        </div>
        <ChartBox :option="serviceOption" height="252px" />
        <div class="service-summary">
          <div class="service-item">
            <span class="service-label">工单总量</span>
            <span class="service-value">{{ serviceTotal }}</span>
          </div>
          <div class="service-item">
            <span class="service-label">闭环率</span>
            <span class="service-value">{{ archiveRate }}<small>%</small></span>
          </div>
        </div>
      </section>

      <section class="paper-card card-pad trend-panel reveal reveal-3">
        <div class="card-head">
          <div>
            <h3 class="card-title">六个月趋势</h3>
            <p class="card-desc">新增客户与跟进记录的时间走势</p>
          </div>
          <div class="trend-legend">
            <span><i class="legend-dot" style="background: #b33a24"></i>新增客户</span>
            <span><i class="legend-dot" style="background: #2c6357"></i>跟进记录</span>
          </div>
        </div>
        <ChartBox :option="trendOption" height="300px" />
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import PageHead from '@/components/PageHead.vue'
import ChartBox from '@/components/ChartBox.vue'
import { reportDashboard } from '@/api/report'
import { money } from '@/utils/format'
import { stageColor } from '@/utils/constants'
import { axisLine, gridBase, palette, splitLine, tooltipItem, tooltipStyle, areaGradient } from '@/utils/charts'

const loading = ref(false)
const updatedAt = ref('-')
const data = ref({
  overview: {},
  funnel: { stages: [], totalAmount: 0 },
  industry: [],
  performance: [],
  trend: { months: [], customers: [], follows: [] }
})

const overview = computed(() => data.value.overview || {})
const funnel = computed(() => data.value.funnel || { stages: [], totalAmount: 0 })
const industry = computed(() => data.value.industry || [])
const performance = computed(() => data.value.performance || [])
const funnelStages = computed(() =>
  (funnel.value.stages || [])
    .filter((s) => s.code !== 'LOST')
    .map((s) => ({ ...s, color: stageColor(s.code) }))
)

const serviceTotal = computed(
  () => (overview.value.pendingServices || 0) + (overview.value.processingServices || 0) + (overview.value.archivedServices || 0)
)
const archiveRate = computed(() =>
  serviceTotal.value ? Math.round(((overview.value.archivedServices || 0) / serviceTotal.value) * 100) : 0
)

const industryTotal = computed(() => industry.value.reduce((sum, item) => sum + Number(item.value || 0), 0))
const industryPercent = (item) => `${Math.max(4, (Number(item.value || 0) / Math.max(1, industryTotal.value)) * 100)}%`

const funnelOption = computed(() => ({
  color: funnelStages.value.map((s) => s.color),
  tooltip: {
    ...tooltipItem,
    formatter: (params) => `${params.name}<br/>商机 ${params.value} 个 · ${money(params.data.amount)}`
  },
  series: [
    {
      type: 'funnel',
      left: '8%',
      right: '8%',
      top: 12,
      bottom: 8,
      minSize: '28%',
      maxSize: '100%',
      sort: 'none',
      gap: 3,
      label: {
        show: true,
        position: 'inside',
        color: '#fbf8f1',
        fontSize: 11,
        fontFamily: '"PingFang SC", "Microsoft YaHei", sans-serif',
        formatter: (p) => `${p.name}  ${p.value}`
      },
      itemStyle: { borderColor: '#fbf8f1', borderWidth: 2 },
      emphasis: { label: { fontSize: 12, fontWeight: 600 } },
      data: funnelStages.value.map((item) => ({
        name: item.name,
        value: item.count,
        amount: item.amount,
        itemStyle: { color: item.color }
      }))
    }
  ]
}))

const industryOption = computed(() => ({
  tooltip: { ...tooltipItem, formatter: '{b} · {c} 家 ({d}%)' },
  series: [
    {
      type: 'pie',
      radius: ['56%', '78%'],
      center: ['50%', '50%'],
      padAngle: 1.5,
      itemStyle: { borderColor: '#fbf8f1', borderWidth: 2 },
      label: { show: false },
      data: industry.value.map((item, index) => ({
        ...item,
        itemStyle: { color: palette[index % palette.length] }
      }))
    }
  ]
}))

const performanceOption = computed(() => {
  const top = [...performance.value].slice(0, 8).reverse()
  return {
    tooltip: {
      ...tooltipStyle,
      axisPointer: { type: 'shadow', shadowStyle: { color: 'rgba(24,21,16,.04)' } },
      formatter: (params) => {
        const p = params[0]
        const person = top[p.dataIndex]
        return `${p.name}<br/>赢单 ${money(person.wonAmount)}<br/>在途 ${money(person.pipelineAmount)} · 客户 ${person.customers} 家`
      }
    },
    grid: { ...gridBase, left: 58, right: 52, top: 8, bottom: 6 },
    xAxis: { type: 'value', show: false },
    yAxis: {
      type: 'category',
      data: top.map((p) => p.name),
      ...axisLine,
      axisLabel: { color: '#3b342a', fontSize: 11, fontFamily: '"PingFang SC", sans-serif' }
    },
    series: [
      {
        name: '赢单金额',
        type: 'bar',
        barWidth: 7,
        data: top.map((p) => Number(p.wonAmount || 0)),
        itemStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 1,
            y2: 0,
            colorStops: [
              { offset: 0, color: '#b33a24' },
              { offset: 1, color: '#d9724f' }
            ]
          }
        },
        label: {
          show: true,
          position: 'right',
          formatter: (p) => (p.value > 0 ? money(p.value) : ''),
          color: '#8a6a38',
          fontSize: 9,
          fontFamily: '"IBM Plex Mono", monospace'
        }
      },
      {
        name: '在途商机',
        type: 'bar',
        barWidth: 7,
        data: top.map((p) => Number(p.pipelineAmount || 0)),
        itemStyle: { color: '#c9ae83' }
      }
    ]
  }
})

const serviceOption = computed(() => ({
  tooltip: { ...tooltipItem, formatter: '{b} · {c} 张 ({d}%)' },
  title: {
    text: String(serviceTotal.value),
    subtext: '工单总量',
    left: 'center',
    top: '40%',
    textStyle: {
      color: '#181510',
      fontSize: 26,
      fontWeight: 500,
      fontFamily: '"Cormorant Garamond", "Songti SC", serif'
    },
    subtextStyle: {
      color: '#a89b86',
      fontSize: 9,
      fontFamily: '"IBM Plex Mono", monospace',
      letterSpacing: 2
    }
  },
  series: [
    {
      type: 'pie',
      radius: ['62%', '80%'],
      center: ['50%', '50%'],
      label: { show: false },
      labelLine: { show: false },
      itemStyle: { borderColor: '#fbf8f1', borderWidth: 2 },
      data: [
        { name: '待分配', value: overview.value.pendingServices || 0, itemStyle: { color: '#b33a24' } },
        { name: '处理中', value: overview.value.processingServices || 0, itemStyle: { color: '#a98652' } },
        { name: '已归档', value: overview.value.archivedServices || 0, itemStyle: { color: '#2c6357' } }
      ]
    }
  ]
}))

const trendOption = computed(() => ({
  tooltip: tooltipStyle,
  grid: { ...gridBase, left: 10, right: 22, top: 22, bottom: 4 },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: data.value.trend.months.map((m) => m.label || m),
    ...axisLine
  },
  yAxis: { type: 'value', ...axisLine, ...splitLine },
  series: [
    {
      name: '新增客户',
      type: 'line',
      smooth: 0.35,
      symbol: 'circle',
      symbolSize: 5,
      data: data.value.trend.customers,
      lineStyle: { width: 1.6, color: '#b33a24' },
      itemStyle: { color: '#b33a24' },
      areaStyle: { color: areaGradient('#b33a24') }
    },
    {
      name: '跟进记录',
      type: 'line',
      smooth: 0.35,
      symbol: 'circle',
      symbolSize: 5,
      data: data.value.trend.follows,
      lineStyle: { width: 1.6, color: '#2c6357' },
      itemStyle: { color: '#2c6357' },
      areaStyle: { color: areaGradient('#2c6357') }
    }
  ]
}))

const load = async () => {
  loading.value = true
  try {
    data.value = await reportDashboard()
    const now = new Date()
    updatedAt.value = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.refresh-time {
  font-size: 9px;
  letter-spacing: 0.1em;
  color: var(--ink-4);
}

.report-band {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  gap: 40px;
  padding: 28px 34px;
  color: var(--paper);
  background:
    radial-gradient(70% 120% at 95% 0%, rgba(179, 58, 36, 0.18), transparent 58%),
    linear-gradient(140deg, #1d1a15, #12100d);
  border: 1px solid #12100d;
  margin-bottom: 18px;
}

.band-grid {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background-image: linear-gradient(rgba(251, 248, 241, 0.035) 1px, transparent 1px);
  background-size: 100% 40px;
}

.band-copy {
  position: relative;
  z-index: 1;
  flex: 1;
  min-width: 220px;
}

.band-eyebrow {
  color: rgba(251, 248, 241, 0.4);
}

.band-title {
  margin: 12px 0 8px;
  font-family: var(--font-serif);
  font-size: 24px;
  font-weight: 600;
  letter-spacing: 0.08em;
}

.band-desc {
  margin: 0;
  max-width: 420px;
  font-size: 11px;
  line-height: 1.9;
  color: rgba(251, 248, 241, 0.4);
}

.band-metrics {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(4, auto);
  gap: 38px;
}

.band-metric {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.band-label {
  font-family: var(--font-mono);
  font-size: 8.5px;
  letter-spacing: 0.16em;
  color: rgba(251, 248, 241, 0.4);
}

.band-value {
  font-family: var(--font-display);
  font-size: 30px;
  line-height: 1;
  color: var(--paper);
}

.band-value small {
  font-size: 12px;
  color: rgba(251, 248, 241, 0.45);
  margin-left: 3px;
}

.report-grid {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 18px;
}

.funnel-panel,
.performance-panel {
  grid-column: span 7;
}

.industry-panel,
.service-panel {
  grid-column: span 5;
}

.trend-panel {
  grid-column: span 12;
}

.panel-code {
  font-size: 9px;
  letter-spacing: 0.14em;
  color: var(--ink-4);
}

.stage-table {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 24px;
  margin-top: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--line-soft);
}

.stage-row {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 5px 0;
  font-size: 10.5px;
}

.stage-index {
  font-size: 8.5px;
  color: var(--ink-4);
  width: 16px;
}

.stage-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  flex: none;
}

.stage-name {
  color: var(--ink-2);
  flex: 1;
}

.stage-count {
  font-family: var(--font-mono);
  font-size: 9px;
  color: var(--ink-4);
}

.stage-amount {
  font-family: var(--font-mono);
  font-size: 9px;
  color: var(--ink-3);
  width: 54px;
  text-align: right;
}

.industry-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--line-soft);
}

.industry-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11px;
}

.legend-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex: none;
}

.industry-name {
  width: 52px;
  color: var(--ink-2);
}

.industry-bar {
  flex: 1;
  height: 3px;
  background: rgba(24, 21, 16, 0.06);
}

.industry-bar i {
  display: block;
  height: 100%;
}

.industry-value {
  font-size: 9px;
  color: var(--ink-4);
  width: 38px;
  text-align: right;
}

.service-summary {
  display: flex;
  gap: 40px;
  padding-top: 14px;
  border-top: 1px solid var(--line-soft);
}

.service-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.service-label {
  font-family: var(--font-mono);
  font-size: 8.5px;
  letter-spacing: 0.14em;
  color: var(--ink-4);
}

.service-value {
  font-family: var(--font-display);
  font-size: 24px;
  color: var(--ink);
}

.service-value small {
  font-size: 11px;
  color: var(--ink-4);
  margin-left: 2px;
}

.trend-legend {
  display: flex;
  gap: 16px;
  font-size: 10px;
  color: var(--ink-3);
}

.trend-legend span {
  display: flex;
  align-items: center;
  gap: 6px;
}

@media (max-width: 1200px) {
  .report-band {
    flex-direction: column;
    align-items: flex-start;
    gap: 22px;
  }
  .band-metrics {
    width: 100%;
    grid-template-columns: repeat(2, 1fr);
    gap: 18px;
  }
  .funnel-panel,
  .performance-panel,
  .industry-panel,
  .service-panel {
    grid-column: span 12;
  }
  .stage-table {
    grid-template-columns: 1fr;
  }
}
</style>
