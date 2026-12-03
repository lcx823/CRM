<template>
  <div v-loading="loading" class="page dashboard">
    <section class="hero reveal">
      <div class="hero-grid"></div>
      <div class="hero-head">
        <span class="eyebrow hero-eyebrow">{{ todayLabel() }}</span>
        <span class="hero-tag">{{ auth.roleName }} · {{ auth.user?.username }}</span>
      </div>
      <div class="hero-body">
        <div class="hero-copy">
          <h1 class="hero-title">
            <span class="greet">{{ greeting() }}，</span>
            <span class="hero-name">{{ auth.displayName }}</span><span class="accent">。</span>
          </h1>
          <p class="hero-desc">
            今日有 <strong>{{ overview.pendingServices || 0 }}</strong> 张工单待分配，
            <strong>{{ overview.monthFollows || 0 }}</strong> 条跟进记录已沉淀；在途商机金额
            <strong>{{ money(overview.pipelineAmount) }}</strong>。
          </p>
          <div class="hero-actions">
            <el-button type="primary" @click="$router.push('/services')">
              处理待办
              <el-icon><Right /></el-icon>
            </el-button>
            <el-button text class="ghost-btn" @click="$router.push('/reports')">打开统计报表</el-button>
          </div>
        </div>
        <div class="hero-side">
          <div class="hero-side-label">本期赢单金额 / WON REVENUE</div>
          <div class="hero-money"><span class="currency">¥</span>{{ money(overview.wonAmount) }}</div>
          <div class="hero-side-foot">
            <span>转化率 {{ overview.conversionRate ?? 0 }}%</span>
            <span class="dotline"></span>
            <span>{{ overview.wonCount || 0 }} 笔赢单</span>
          </div>
        </div>
      </div>
      <div class="hero-watermark">客</div>
      <div class="hero-seal">CR<br />M<br />26</div>
    </section>

    <section class="kpi-grid">
      <article v-for="(kpi, index) in kpis" :key="kpi.label" class="kpi paper-card" :class="`reveal reveal-${index + 1}`">
        <div class="kpi-head">
          <span class="kpi-index">0{{ index + 1 }}</span>
          <span class="kpi-label">{{ kpi.label }}</span>
        </div>
        <div class="kpi-value">
          <span class="num">{{ kpi.value }}</span>
          <span class="kpi-unit">{{ kpi.unit }}</span>
        </div>
        <div class="kpi-foot">{{ kpi.foot }}</div>
      </article>
    </section>

    <div class="dash-grid">
      <section class="paper-card card-pad funnel-card reveal reveal-2">
        <div class="card-head">
          <div>
            <h3 class="card-title">销售漏斗</h3>
            <p class="card-desc">按营销阶段统计商机数量与金额</p>
          </div>
          <span class="badge badge--cinnabar">在途 {{ money(funnel.totalAmount) }}</span>
        </div>
        <div class="funnel">
          <div v-for="(stage, index) in funnelStages" :key="stage.code" class="funnel-row">
            <div class="funnel-meta">
              <span class="funnel-index">{{ String(index + 1).padStart(2, '0') }}</span>
              <span class="funnel-name">{{ stage.name }}</span>
              <span class="funnel-count">{{ stage.count }}</span>
            </div>
            <div class="funnel-track">
              <div class="funnel-fill" :style="funnelFillStyle(stage)"></div>
            </div>
            <div class="funnel-amount">{{ money(stage.amount) }}</div>
          </div>
        </div>
        <div class="funnel-foot">
          <span class="mono">PIPELINE · {{ overview.totalOpportunities || 0 }} 个商机</span>
          <span class="faint">金额口径：含赢单，不含输单</span>
        </div>
      </section>

      <section class="paper-card card-pad industry-card reveal reveal-2">
        <div class="card-head">
          <div>
            <h3 class="card-title">客户构成</h3>
            <p class="card-desc">按所属行业分布</p>
          </div>
          <span class="mono industry-total">{{ overview.totalCustomers || 0 }} 家</span>
        </div>
        <ChartBox :option="industryOption" height="212px" />
        <div class="industry-legend">
          <div v-for="(item, index) in industry" :key="item.name" class="legend-row">
            <span class="legend-dot" :style="{ background: palette[index % palette.length] }"></span>
            <span class="legend-name">{{ item.name }}</span>
            <span class="legend-value">{{ item.value }}</span>
          </div>
        </div>
      </section>

      <section class="paper-card card-pad performance-card reveal reveal-3">
        <div class="card-head">
          <div>
            <h3 class="card-title">员工业绩</h3>
            <p class="card-desc">赢单金额排名 · 前五位</p>
          </div>
          <el-button link class="link-more" @click="$router.push('/reports')">查看明细</el-button>
        </div>
        <div class="perf-list">
          <div v-for="(person, index) in performance.slice(0, 5)" :key="person.id" class="perf-row">
            <span class="perf-rank">{{ String(index + 1).padStart(2, '0') }}</span>
            <AvatarName :name="person.name" size="sm" />
            <div class="perf-main">
              <div class="perf-name">
                {{ person.name }}
                <span class="perf-sub">{{ person.customers }} 客户 · {{ person.services }} 工单</span>
              </div>
              <div class="perf-track">
                <span
                  class="perf-fill"
                  :style="{ width: perfWidth(person), background: index === 0 ? 'var(--cinnabar)' : 'var(--ink)' }"
                ></span>
              </div>
            </div>
            <span class="perf-value">{{ money(person.wonAmount) }}</span>
          </div>
          <el-empty v-if="!performance.length" :image-size="60" description="暂无业绩数据" />
        </div>
      </section>

      <section class="paper-card card-pad pending-card reveal reveal-3">
        <div class="card-head">
          <div>
            <h3 class="card-title">待分配工单</h3>
            <p class="card-desc">需要尽快指定处理人的服务请求</p>
          </div>
          <span class="badge badge--gold">{{ overview.pendingServices || 0 }} 待办</span>
        </div>
        <div v-if="pendingServiceList.length" class="pending-list">
          <div v-for="item in pendingServiceList" :key="item.id" class="pending-row" @click="$router.push('/services')">
            <div class="pending-main">
              <span class="badge" :class="`badge--${PRIORITY[item.priority]?.tone || 'muted'}`">
                {{ PRIORITY[item.priority]?.label || '普通' }}
              </span>
              <span class="pending-title">{{ item.title }}</span>
            </div>
            <div class="pending-meta">
              <span>{{ item.customerName }}</span>
              <span class="mono">{{ timeAgo(item.createdAt) }}</span>
            </div>
          </div>
        </div>
        <div v-else class="empty-block">
          <span class="empty-mark serif">清</span>
          <p>所有工单均已分配，暂无积压。</p>
        </div>
      </section>

      <section class="paper-card card-pad trend-card reveal reveal-4">
        <div class="card-head">
          <div>
            <h3 class="card-title">客户与跟进趋势</h3>
            <p class="card-desc">近六个月新增客户与跟进记录</p>
          </div>
          <div class="trend-legend">
            <span><i class="legend-dot" style="background: #b33a24"></i>新增客户</span>
            <span><i class="legend-dot" style="background: #2c6357"></i>跟进记录</span>
          </div>
        </div>
        <ChartBox :option="trendOption" height="228px" />
      </section>

      <section class="paper-card card-pad follow-card reveal reveal-4">
        <div class="card-head">
          <div>
            <h3 class="card-title">最新跟进</h3>
            <p class="card-desc">团队最近沉淀的客户触点</p>
          </div>
          <el-button link class="link-more" @click="$router.push('/customers')">客户列表</el-button>
        </div>
        <div v-if="recentFollows.length" class="feed-list">
          <div v-for="item in recentFollows" :key="item.id" class="feed-row">
            <AvatarName :name="item.userName" size="sm" />
            <div class="feed-body">
              <div class="feed-top">
                <span class="feed-user">{{ item.userName }}</span>
                <span class="feed-customer">{{ item.customerName }}</span>
                <span class="feed-time">{{ timeAgo(item.time) }}</span>
              </div>
              <p class="feed-content">{{ item.content }}</p>
            </div>
          </div>
        </div>
        <div v-else class="empty-block">
          <span class="empty-mark serif">待</span>
          <p>暂无跟进记录。</p>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Right } from '@element-plus/icons-vue'
import ChartBox from '@/components/ChartBox.vue'
import AvatarName from '@/components/AvatarName.vue'
import { reportDashboard } from '@/api/report'
import { useAuthStore } from '@/stores/auth'
import { PRIORITY, stageColor } from '@/utils/constants'
import { greeting, money, timeAgo, todayLabel } from '@/utils/format'
import { axisLine, gridBase, palette, splitLine, tooltipItem, tooltipStyle, areaGradient } from '@/utils/charts'

const auth = useAuthStore()
const loading = ref(false)
const data = ref({
  overview: {},
  funnel: { stages: [], totalAmount: 0 },
  industry: [],
  performance: [],
  trend: { months: [], customers: [], follows: [] },
  recentFollows: [],
  pendingServiceList: []
})

const overview = computed(() => data.value.overview || {})
const funnel = computed(() => data.value.funnel || { stages: [], totalAmount: 0 })
const industry = computed(() => data.value.industry || [])
const performance = computed(() => data.value.performance || [])
const recentFollows = computed(() => data.value.recentFollows || [])
const pendingServiceList = computed(() => data.value.pendingServiceList || [])

const funnelStages = computed(() =>
  (funnel.value.stages || [])
    .filter((s) => s.code !== 'LOST')
    .map((s) => ({ ...s, color: stageColor(s.code) }))
)
const maxFunnelCount = computed(() => Math.max(1, ...funnelStages.value.map((s) => s.count)))
const maxWon = computed(() => Math.max(1, ...performance.value.map((p) => Number(p.wonAmount || 0))))

const kpis = computed(() => [
  {
    label: '客户总数',
    value: overview.value.totalCustomers ?? 0,
    unit: '家',
    foot: `本月新增 ${overview.value.monthNewCustomers ?? 0} 家`
  },
  {
    label: '在途商机金额',
    value: money(overview.value.pipelineAmount),
    unit: '',
    foot: `共 ${overview.value.totalOpportunities ?? 0} 个营销机会`
  },
  {
    label: '赢单金额',
    value: money(overview.value.wonAmount),
    unit: '',
    foot: `${overview.value.wonCount ?? 0} 笔赢单 · 转化率 ${overview.value.conversionRate ?? 0}%`
  },
  {
    label: '待处理工单',
    value: overview.value.pendingServices ?? 0,
    unit: '张',
    foot: `处理中 ${overview.value.processingServices ?? 0} · 已归档 ${overview.value.archivedServices ?? 0}`
  }
])

const funnelFillStyle = (stage) => {
  const ratio = Math.max(0.14, stage.count / maxFunnelCount.value)
  return {
    width: `${ratio * 100}%`,
    background: `linear-gradient(90deg, ${stage.color}, ${stage.color}c4)`
  }
}

const perfWidth = (person) => `${Math.max(4, (Number(person.wonAmount || 0) / maxWon.value) * 100)}%`

const industryOption = computed(() => ({
  color: palette,
  tooltip: { ...tooltipItem, formatter: '{b} · {c} 家 ({d}%)' },
  series: [
    {
      type: 'pie',
      radius: ['58%', '80%'],
      center: ['50%', '48%'],
      padAngle: 1.5,
      itemStyle: { borderColor: '#fbf8f1', borderWidth: 2 },
      label: { show: false },
      emphasis: { scaleSize: 4 },
      data: industry.value.map((item, index) => ({
        ...item,
        itemStyle: { color: palette[index % palette.length] }
      }))
    }
  ]
}))

const trendOption = computed(() => ({
  tooltip: tooltipStyle,
  grid: { ...gridBase, top: 24, right: 18 },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: data.value.trend.months.map((m) => m.label || m),
    ...axisLine
  },
  yAxis: {
    type: 'value',
    ...axisLine,
    ...splitLine
  },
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
  } catch (error) {
    ElMessage.error(error.message)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.dashboard {
  padding-top: 26px;
}

/* ---------------- Hero ---------------- */

.hero {
  position: relative;
  overflow: hidden;
  padding: 34px 40px 64px;
  color: var(--paper);
  background:
    radial-gradient(80% 120% at 8% 0%, rgba(179, 58, 36, 0.22), transparent 55%),
    radial-gradient(60% 90% at 100% 100%, rgba(169, 134, 82, 0.12), transparent 60%),
    linear-gradient(140deg, #1d1a15 0%, #12100d 82%);
  border: 1px solid #12100d;
  box-shadow: 0 18px 40px rgba(24, 21, 16, 0.16);
}

.hero-grid {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background-image:
    linear-gradient(rgba(251, 248, 241, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(251, 248, 241, 0.022) 1px, transparent 1px);
  background-size: 100% 42px, 42px 100%;
}

.hero-head {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.hero-eyebrow {
  color: rgba(251, 248, 241, 0.45);
}

.hero-tag {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  color: rgba(251, 248, 241, 0.5);
  border: 1px solid rgba(251, 248, 241, 0.18);
  padding: 5px 11px;
}

.hero-body {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 48px;
  margin-top: 30px;
}

.hero-title {
  font-family: var(--font-serif);
  font-size: clamp(34px, 3.4vw, 46px);
  font-weight: 600;
  line-height: 1.2;
  letter-spacing: 0.06em;
  margin: 0;
}

.hero-name {
  color: var(--cinnabar-soft);
}

.hero-title .accent {
  color: var(--cinnabar-soft);
}

.hero-desc {
  margin: 18px 0 0;
  max-width: 600px;
  font-size: 13px;
  line-height: 1.95;
  letter-spacing: 0.04em;
  color: rgba(251, 248, 241, 0.52);
}

.hero-desc strong {
  color: var(--paper);
  font-weight: 500;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 26px;
}

.ghost-btn {
  color: rgba(251, 248, 241, 0.6) !important;
  font-size: 12px;
  letter-spacing: 0.08em;
}

.ghost-btn:hover {
  color: var(--paper) !important;
}

.hero-side {
  flex: none;
  min-width: 258px;
  padding-left: 36px;
  border-left: 1px solid rgba(251, 248, 241, 0.14);
}

.hero-side-label {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.18em;
  color: rgba(251, 248, 241, 0.58);
}

.hero-money {
  font-family: var(--font-display);
  font-size: 48px;
  font-weight: 500;
  line-height: 1.1;
  letter-spacing: 0.01em;
  margin-top: 10px;
  color: #fbf8f1;
}

.hero-money .currency {
  font-size: 20px;
  color: var(--cinnabar-soft);
  margin-right: 6px;
}

.hero-side-foot {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 12px;
  font-family: var(--font-mono);
  font-size: 9.5px;
  letter-spacing: 0.08em;
  color: rgba(251, 248, 241, 0.42);
}

.dotline {
  width: 18px;
  height: 1px;
  background: rgba(251, 248, 241, 0.22);
}

.hero-watermark {
  position: absolute;
  right: 118px;
  bottom: -56px;
  font-family: var(--font-serif);
  font-size: 210px;
  line-height: 1;
  color: rgba(251, 248, 241, 0.03);
  pointer-events: none;
  user-select: none;
}

.hero-seal {
  position: absolute;
  right: 34px;
  bottom: 30px;
  width: 40px;
  height: 56px;
  display: grid;
  place-items: center;
  text-align: center;
  border: 1px solid rgba(251, 248, 241, 0.22);
  font-family: var(--font-mono);
  font-size: 8px;
  line-height: 1.3;
  letter-spacing: 0.1em;
  color: rgba(251, 248, 241, 0.4);
}

/* ---------------- KPI ---------------- */

.kpi-grid {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin: -34px 0 0 28px;
}

.kpi {
  padding: 18px 20px 14px;
  background: var(--paper-light);
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.kpi:hover {
  transform: translateY(-3px);
  box-shadow: 8px 10px 0 rgba(24, 21, 16, 0.07);
}

.kpi-head {
  display: flex;
  align-items: center;
  gap: 9px;
}

.kpi-index {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.1em;
  color: var(--cinnabar);
}

.kpi-label {
  font-size: 11.5px;
  letter-spacing: 0.1em;
  color: var(--ink-3);
}

.kpi-value {
  margin-top: 14px;
  display: flex;
  align-items: baseline;
  gap: 6px;
  min-height: 38px;
}

.kpi-value .num {
  font-size: 38px;
  color: var(--ink);
}

.kpi-unit {
  font-size: 11px;
  color: var(--ink-4);
}

.kpi-foot {
  margin-top: 10px;
  padding-top: 9px;
  border-top: 1px solid var(--line-soft);
  font-family: var(--font-mono);
  font-size: 9.5px;
  letter-spacing: 0.04em;
  color: var(--ink-3);
}

/* ---------------- Grid ---------------- */

.dash-grid {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 18px;
  margin-top: 26px;
}

.funnel-card,
.performance-card,
.trend-card {
  grid-column: span 7;
}

.industry-card,
.pending-card,
.follow-card {
  grid-column: span 5;
}

/* ---------------- Funnel ---------------- */

.funnel {
  padding-top: 6px;
}

.funnel-row {
  display: grid;
  grid-template-columns: 148px 1fr 74px;
  align-items: center;
  gap: 14px;
  margin-bottom: 15px;
}

.funnel-meta {
  display: flex;
  align-items: center;
  gap: 8px;
}

.funnel-index {
  font-family: var(--font-mono);
  font-size: 9px;
  color: var(--ink-4);
}

.funnel-name {
  font-size: 12.5px;
  letter-spacing: 0.05em;
  color: var(--ink-2);
}

.funnel-count {
  margin-left: auto;
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--ink-3);
}

.funnel-track {
  height: 19px;
  background: rgba(24, 21, 16, 0.045);
  position: relative;
  overflow: hidden;
}

.funnel-fill {
  height: 100%;
  transition: width 0.9s cubic-bezier(0.2, 0.7, 0.2, 1);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.12);
}

.funnel-amount {
  font-family: var(--font-mono);
  font-size: 10.5px;
  color: var(--ink-2);
  text-align: right;
}

.funnel-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 18px;
  padding-top: 12px;
  border-top: 1px solid var(--line-soft);
  font-size: 9px;
  letter-spacing: 0.08em;
  color: var(--ink-4);
}

/* ---------------- Industry ---------------- */

.industry-total {
  font-size: 10px;
  letter-spacing: 0.1em;
  color: var(--ink-3);
}

.industry-legend {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 7px 18px;
  margin-top: 10px;
  padding-top: 12px;
  border-top: 1px solid var(--line-soft);
}

.legend-row {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 11px;
  color: var(--ink-2);
}

.legend-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex: none;
}

.legend-name {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.legend-value {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--ink-3);
}

/* ---------------- Performance ---------------- */

.link-more {
  font-size: 10.5px !important;
  letter-spacing: 0.08em;
  color: var(--ink-3) !important;
}

.link-more:hover {
  color: var(--cinnabar) !important;
}

.perf-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.perf-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.perf-rank {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--ink-4);
  width: 18px;
  flex: none;
}

.perf-main {
  flex: 1;
  min-width: 0;
}

.perf-name {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  font-size: 12px;
  color: var(--ink-2);
  margin-bottom: 5px;
}

.perf-sub {
  font-family: var(--font-mono);
  font-size: 8.5px;
  color: var(--ink-4);
  letter-spacing: 0.02em;
}

.perf-track {
  height: 3px;
  background: rgba(24, 21, 16, 0.06);
  overflow: hidden;
}

.perf-fill {
  display: block;
  height: 100%;
  transition: width 0.9s cubic-bezier(0.2, 0.7, 0.2, 1);
}

.perf-value {
  width: 62px;
  text-align: right;
  font-family: var(--font-mono);
  font-size: 10.5px;
  color: var(--ink-2);
  flex: none;
}

/* ---------------- Pending ---------------- */

.pending-list {
  display: flex;
  flex-direction: column;
}

.pending-row {
  padding: 11px 0;
  border-bottom: 1px solid var(--line-soft);
  cursor: pointer;
  transition: transform 0.18s ease;
}

.pending-row:last-child {
  border-bottom: none;
}

.pending-row:hover {
  transform: translateX(3px);
}

.pending-main {
  display: flex;
  align-items: center;
  gap: 9px;
}

.pending-title {
  font-size: 12.5px;
  color: var(--ink-2);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pending-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  padding-left: 1px;
  font-size: 10px;
  color: var(--ink-4);
  letter-spacing: 0.04em;
}

/* ---------------- Trend & feed ---------------- */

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

.feed-list {
  display: flex;
  flex-direction: column;
}

.feed-row {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed var(--line-soft);
}

.feed-row:last-child {
  border-bottom: none;
}

.feed-body {
  flex: 1;
  min-width: 0;
}

.feed-top {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11px;
}

.feed-user {
  color: var(--ink);
  letter-spacing: 0.04em;
}

.feed-customer {
  color: var(--ink-3);
  font-size: 10px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.feed-time {
  margin-left: auto;
  font-family: var(--font-mono);
  font-size: 8.5px;
  color: var(--ink-4);
  flex: none;
}

.feed-content {
  margin: 4px 0 0;
  font-size: 11px;
  line-height: 1.7;
  color: var(--ink-3);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.empty-block {
  padding: 34px 0 22px;
  text-align: center;
  color: var(--ink-4);
}

.empty-mark {
  display: inline-grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border: 1px solid var(--line);
  color: var(--ink-4);
  font-size: 20px;
  margin-bottom: 10px;
}

.empty-block p {
  margin: 0;
  font-size: 11px;
  letter-spacing: 0.06em;
}

@media (max-width: 1280px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
    margin-left: 0;
  }
  .kpi-value .num {
    font-size: 32px;
  }
}

@media (max-width: 1080px) {
  .hero-body {
    flex-direction: column;
    align-items: flex-start;
    gap: 28px;
  }
  .hero-side {
    border-left: none;
    border-top: 1px solid rgba(251, 248, 241, 0.14);
    padding-left: 0;
    padding-top: 20px;
    width: 100%;
  }
  .dash-grid > section {
    grid-column: span 12;
  }
}
</style>
