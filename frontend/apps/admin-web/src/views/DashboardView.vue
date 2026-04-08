<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchAdminOverview, type DashboardOverview } from '@smart-community/api-client'

const defaultStats: DashboardOverview = {
  collectionRate: 0,
  paidAmount: 0,
  overdueAmount: 0,
  overdueBillCount: 0,
  pendingWorkOrderCount: 0,
  pendingAcceptanceWorkOrderCount: 0,
  satisfactionScore: 0,
  workOrderCompletionRate: 0,
  averageHandleHours: 0,
  billCategoryStats: [],
  workOrderTypeStats: [],
  noticeReadStats: [],
  staffPerformance: [],
  collectionTrend: [],
  satisfactionTrend: [],
}

const stats = ref<DashboardOverview>(defaultStats)

const billCategoryMap: Record<string, string> = {
  PROPERTY_FEE: '物业费',
  PARKING_FEE: '停车费',
  WATER_FEE: '水费',
  ELECTRICITY_FEE: '电费',
}

const workOrderTypeMap: Record<string, string> = {
  REPAIR: '报修',
  COMPLAINT: '投诉',
  SUGGESTION: '建议',
}

const roleMap: Record<string, string> = {
  OWNER: '业主阅读',
  STAFF: '员工阅读',
  ADMIN: '管理员阅读',
}

const maxBillValue = computed(() => Math.max(...stats.value.billCategoryStats.map((item) => Number(item.value || 0)), 1))
const maxWorkOrderValue = computed(() => Math.max(...stats.value.workOrderTypeStats.map((item) => Number(item.value || 0)), 1))
const maxTrendValue = computed(() => Math.max(...stats.value.collectionTrend.map((item) => Number(item.value || 0)), 1))
const maxNoticeValue = computed(() => Math.max(...stats.value.noticeReadStats.map((item) => Number(item.value || 0)), 1))
const totalReceivable = computed(() => Number(stats.value.paidAmount || 0) + Number(stats.value.overdueAmount || 0))
const unpaidRate = computed(() => Math.max(0, 100 - Number(stats.value.collectionRate || 0)))
const paidShare = computed(() => Math.min(100, Math.max(0, Number(stats.value.collectionRate || 0))))
const processingWorkOrderCount = computed(() =>
  Math.max(0, Number(stats.value.pendingWorkOrderCount || 0) - Number(stats.value.pendingAcceptanceWorkOrderCount || 0))
)
const acceptanceShare = computed(() => {
  const active = Number(stats.value.pendingWorkOrderCount || 0)
  if (active <= 0) {
    return 0
  }
  return Number(((Number(stats.value.pendingAcceptanceWorkOrderCount || 0) / active) * 100).toFixed(1))
})
const processingShare = computed(() => Math.max(0, 100 - acceptanceShare.value))
const collectionRingStyle = computed(() => {
  const degree = Math.min(360, Math.max(0, Number(stats.value.collectionRate || 0) * 3.6))
  return {
    background: `conic-gradient(#f59e0b 0deg ${degree}deg, rgba(255, 255, 255, 0.28) ${degree}deg 360deg)`,
  }
})
const collectionBarStyle = computed(() => {
  const paid = Number(stats.value.collectionRate || 0)
  const overdue = Math.max(0, 100 - paid)
  return {
    background: `linear-gradient(90deg, #f59e0b 0% ${paid}%, rgba(255, 255, 255, 0.28) ${paid}% ${Math.min(
      100,
      paid + overdue
    )}%)`,
  }
})
const financeShareRingStyle = computed(() => {
  const paidDegree = Math.min(360, Math.max(0, paidShare.value * 3.6))
  return {
    background: `conic-gradient(#22c55e 0deg ${paidDegree}deg, #f97316 ${paidDegree}deg 360deg)`,
  }
})
const workOrderShareRingStyle = computed(() => {
  const processingDegree = Math.min(360, Math.max(0, processingShare.value * 3.6))
  return {
    background: `conic-gradient(#3b82f6 0deg ${processingDegree}deg, #8b5cf6 ${processingDegree}deg 360deg)`,
  }
})

function formatPercent(value: number) {
  return `${Number(value || 0).toFixed(1).replace(/\.0$/, '')}%`
}

function formatAmount(value: number) {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

function ratio(value: number, max: number) {
  if (max <= 0) return 0
  return Math.max(8, Number(((value / max) * 100).toFixed(1)))
}

onMounted(async () => {
  try {
    const { data } = await fetchAdminOverview()
    stats.value = {
      ...defaultStats,
      ...data.data,
      billCategoryStats: (data.data.billCategoryStats || []).map((item) => ({
        label: billCategoryMap[item.label] ?? item.label,
        value: Number(item.value || 0),
      })),
      workOrderTypeStats: (data.data.workOrderTypeStats || []).map((item) => ({
        label: workOrderTypeMap[item.label] ?? item.label,
        value: Number(item.value || 0),
      })),
      noticeReadStats: (data.data.noticeReadStats || []).map((item) => ({
        label: roleMap[item.label] ?? item.label,
        value: Number(item.value || 0),
      })),
    }
  } catch {
    ElMessage.error('运营看板加载失败，请刷新后重试')
  }
})
</script>

<template>
  <section class="grid-cards dashboard-top-grid">
    <article class="stat-card warm rate-card">
      <div class="rate-card-head">
        <span>收缴率</span>
        <span class="rate-chip">应收总额 {{ formatAmount(totalReceivable) }}</span>
      </div>

      <div class="rate-card-body">
        <div class="rate-copy">
          <strong>{{ formatPercent(stats.collectionRate) }}</strong>
          <p>按已收金额和应收总额自动统计，直观看清当前收缴进度与欠费压力。</p>
        </div>

        <div class="rate-ring" :style="collectionRingStyle">
          <div class="rate-ring-inner">
            <span>完成</span>
            <strong>{{ formatPercent(stats.collectionRate) }}</strong>
          </div>
        </div>
      </div>

      <div class="rate-progress">
        <div class="rate-progress-fill" :style="collectionBarStyle"></div>
      </div>

      <div class="rate-breakdown">
        <div class="rate-breakdown-item">
          <span class="rate-dot paid-dot"></span>
          <div>
            <strong>{{ formatAmount(stats.paidAmount) }}</strong>
            <span>已收金额</span>
          </div>
        </div>
        <div class="rate-breakdown-item">
          <span class="rate-dot overdue-dot"></span>
          <div>
            <strong>{{ formatAmount(stats.overdueAmount) }}</strong>
            <span>欠费金额</span>
          </div>
        </div>
        <div class="rate-breakdown-item">
          <span class="rate-dot neutral-dot"></span>
          <div>
            <strong>{{ formatPercent(unpaidRate) }}</strong>
            <span>未收占比</span>
          </div>
        </div>
      </div>
    </article>
    <article class="stat-card analysis-card finance-card">
      <div class="analysis-card-head">
        <span>回款与欠费分析</span>
        <span class="analysis-chip">应收拆分对比</span>
      </div>

      <div class="finance-grid">
        <section class="finance-side">
          <div class="finance-side-head">
            <span>已收金额</span>
            <span class="analysis-chip success-chip">回款占比 {{ formatPercent(paidShare) }}</span>
          </div>

          <div class="analysis-value finance-value">{{ formatAmount(stats.paidAmount) }}</div>
        </section>

        <div class="finance-share">
          <div class="finance-share-ring" :style="financeShareRingStyle">
            <div class="finance-share-ring-inner">
              <span>回款 / 欠费</span>
              <strong>{{ formatPercent(paidShare) }}</strong>
            </div>
          </div>

          <div class="finance-legend">
            <div class="finance-legend-item">
              <span class="rate-dot paid-dot"></span>
              <strong>{{ formatPercent(paidShare) }}</strong>
              <span>已收</span>
            </div>
            <div class="finance-legend-item">
              <span class="rate-dot overdue-dot"></span>
              <strong>{{ formatPercent(unpaidRate) }}</strong>
              <span>欠费</span>
            </div>
          </div>
        </div>

        <section class="finance-side">
          <div class="finance-side-head">
            <span>欠费金额</span>
            <span class="analysis-chip overdue-chip">欠费占比 {{ formatPercent(unpaidRate) }}</span>
          </div>

          <div class="analysis-value finance-value">{{ formatAmount(stats.overdueAmount) }}</div>
        </section>
      </div>

      <div class="analysis-metrics finance-metrics">
        <div class="analysis-metric">
          <strong>{{ formatAmount(totalReceivable) }}</strong>
          <span>应收总额</span>
        </div>
        <div class="analysis-metric">
          <strong>{{ stats.overdueBillCount }}</strong>
          <span>欠费账单</span>
        </div>
        <div class="analysis-metric">
          <strong>{{ formatPercent(paidShare) }}</strong>
          <span>回款占比</span>
        </div>
        <div class="analysis-metric">
          <strong>{{ formatPercent(unpaidRate) }}</strong>
          <span>欠费占比</span>
        </div>
      </div>
    </article>
    <article class="stat-card analysis-card workorder-card">
      <div class="analysis-card-head">
        <span>工单流转分析</span>
        <span class="analysis-chip">待办总量 {{ stats.pendingWorkOrderCount }} 单</span>
      </div>

      <div class="finance-grid">
        <section class="finance-side">
          <div class="finance-side-head">
            <span>待办工单</span>
            <span class="analysis-chip cool-chip">处理中 {{ formatPercent(processingShare) }}</span>
          </div>

          <div class="analysis-value finance-value">{{ processingWorkOrderCount }}</div>
        </section>

        <div class="finance-share">
          <div class="finance-share-ring" :style="workOrderShareRingStyle">
            <div class="finance-share-ring-inner">
              <span>处理中 / 待受理</span>
              <strong>{{ formatPercent(processingShare) }}</strong>
            </div>
          </div>

          <div class="finance-legend">
            <div class="finance-legend-item">
              <span class="rate-dot cool-dot"></span>
              <strong>{{ formatPercent(processingShare) }}</strong>
              <span>处理中</span>
            </div>
            <div class="finance-legend-item">
              <span class="rate-dot pending-dot"></span>
              <strong>{{ formatPercent(acceptanceShare) }}</strong>
              <span>待受理</span>
            </div>
          </div>
        </div>

        <section class="finance-side">
          <div class="finance-side-head">
            <span>待受理工单</span>
            <span class="analysis-chip pending-chip">待响应 {{ formatPercent(acceptanceShare) }}</span>
          </div>

          <div class="analysis-value finance-value">{{ stats.pendingAcceptanceWorkOrderCount }}</div>
        </section>
      </div>

      <div class="analysis-metrics finance-metrics">
        <div class="analysis-metric">
          <strong>{{ processingWorkOrderCount }}</strong>
          <span>处理中</span>
        </div>
        <div class="analysis-metric">
          <strong>{{ stats.pendingAcceptanceWorkOrderCount }}</strong>
          <span>待受理</span>
        </div>
        <div class="analysis-metric">
          <strong>{{ formatPercent(stats.workOrderCompletionRate) }}</strong>
          <span>完成率</span>
        </div>
        <div class="analysis-metric">
          <strong>{{ stats.averageHandleHours.toFixed(1) }}h</strong>
          <span>平均处理时长</span>
        </div>
      </div>
    </article>
  </section>

  <section class="grid-two">
    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>收费项目分布</h3>
          <p class="panel-tip">按账单类型查看收费结构。</p>
        </div>
      </div>
      <div class="metric-list">
        <div v-for="item in stats.billCategoryStats" :key="item.label" class="metric-row">
          <div class="metric-head">
            <strong>{{ item.label }}</strong>
            <span>{{ item.value }}</span>
          </div>
          <div class="metric-track">
            <div class="metric-fill warm-fill" :style="{ width: `${ratio(item.value, maxBillValue)}%` }" />
          </div>
        </div>
      </div>
    </article>

    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>工单类型分布</h3>
          <p class="panel-tip">按报修、投诉、建议分类查看工单压力。</p>
        </div>
      </div>
      <div class="metric-list">
        <div v-for="item in stats.workOrderTypeStats" :key="item.label" class="metric-row">
          <div class="metric-head">
            <strong>{{ item.label }}</strong>
            <span>{{ item.value }}</span>
          </div>
          <div class="metric-track">
            <div class="metric-fill cool-fill" :style="{ width: `${ratio(item.value, maxWorkOrderValue)}%` }" />
          </div>
        </div>
      </div>
    </article>
  </section>

  <section class="grid-two">
    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>收缴趋势</h3>
          <p class="panel-tip">最近六个月已收金额走势。</p>
        </div>
        <div class="header-chip">平均处理时长 {{ stats.averageHandleHours.toFixed(1) }} 小时</div>
      </div>

      <div class="trend-chart">
        <div v-for="item in stats.collectionTrend" :key="item.label" class="trend-item">
          <div class="trend-bar-shell">
            <div class="trend-bar" :style="{ height: `${ratio(item.value, maxTrendValue)}%` }" />
          </div>
          <strong>{{ item.label }}</strong>
          <span>{{ formatAmount(item.value) }}</span>
        </div>
      </div>
    </article>

    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>服务质量</h3>
          <p class="panel-tip">查看工单完成率、满意度和公告阅读情况。</p>
        </div>
      </div>

      <div class="quality-grid">
        <div class="quality-card">
          <span>工单完成率</span>
          <strong>{{ formatPercent(stats.workOrderCompletionRate) }}</strong>
        </div>
        <div class="quality-card">
          <span>满意度均值</span>
          <strong>{{ stats.satisfactionScore.toFixed(1) }}/5</strong>
        </div>
      </div>

      <div class="metric-list compact">
        <div v-for="item in stats.noticeReadStats" :key="item.label" class="metric-row">
          <div class="metric-head">
            <strong>{{ item.label }}</strong>
            <span>{{ item.value }}</span>
          </div>
          <div class="metric-track">
            <div class="metric-fill notice-fill" :style="{ width: `${ratio(item.value, maxNoticeValue)}%` }" />
          </div>
        </div>
      </div>
    </article>
  </section>

  <article class="panel">
    <div class="panel-head">
      <div>
        <h3>员工绩效</h3>
        <p class="panel-tip">结合工单总量和已完成数量评估人员处理效果。</p>
      </div>
    </div>

    <div class="performance-grid">
      <div v-for="item in stats.staffPerformance" :key="item.assigneeName" class="performance-card">
        <div class="metric-head">
          <strong>{{ item.assigneeName }}</strong>
          <span>{{ item.completedOrders }}/{{ item.totalOrders }}</span>
        </div>
        <div class="metric-track">
          <div
            class="metric-fill cool-fill"
            :style="{ width: `${ratio(item.completedOrders, Math.max(item.totalOrders, 1))}%` }"
          />
        </div>
      </div>
      <div v-if="!stats.staffPerformance.length" class="empty-state">暂无员工绩效数据</div>
    </div>
  </article>
</template>

<style scoped>
.panel-tip {
  margin: 4px 0 0;
  color: #5f6f82;
}

.dashboard-top-grid {
  grid-template-columns: minmax(280px, 1.2fr) minmax(360px, 1.5fr) minmax(360px, 1.5fr);
  align-items: start;
}

.rate-card {
  display: grid;
  gap: 18px;
}

.rate-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.rate-chip {
  padding: 8px 12px;
  border-radius: 999px;
  font-size: 12px;
  color: #8d5f2c;
  background: rgba(255, 255, 255, 0.72);
}

.rate-card-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 128px;
  gap: 18px;
  align-items: center;
}

.rate-copy p {
  margin: 12px 0 0;
}

.rate-ring {
  width: 128px;
  height: 128px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  justify-self: end;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.18);
}

.rate-ring-inner {
  width: 88px;
  height: 88px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  text-align: center;
  background: rgba(255, 255, 255, 0.94);
  color: #132238;
}

.rate-ring-inner span {
  font-size: 12px;
  color: #7b8796;
}

.rate-ring-inner strong {
  margin: 0;
  font-size: 22px;
}

.rate-progress {
  height: 10px;
  border-radius: 999px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.36);
}

.rate-progress-fill {
  width: 100%;
  height: 100%;
  border-radius: inherit;
}

.rate-breakdown {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.rate-breakdown-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.58);
}

.rate-breakdown-item strong,
.rate-breakdown-item span {
  display: block;
}

.rate-breakdown-item strong {
  margin-bottom: 4px;
  font-size: 18px;
}

.rate-breakdown-item div span {
  color: #6d7a89;
  font-size: 12px;
}

.rate-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}

.paid-dot {
  background: #f59e0b;
}

.overdue-dot {
  background: #fbbf24;
}

.neutral-dot {
  background: #cbd5e1;
}

.analysis-card {
  display: grid;
  gap: 16px;
}

.finance-card {
  gap: 18px;
}

.analysis-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.finance-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 164px minmax(0, 1fr);
  gap: 16px;
  align-items: center;
}

.finance-side {
  min-width: 0;
  padding: 16px;
  border-radius: 20px;
  background: linear-gradient(135deg, #fbfdff, #f4f8fc);
}

.finance-side-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.finance-value {
  margin-top: 16px;
}

.finance-share {
  display: grid;
  justify-items: center;
  gap: 14px;
}

.finance-share-ring {
  width: 148px;
  height: 148px;
  border-radius: 50%;
  display: grid;
  place-items: center;
}

.finance-share-ring-inner {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  text-align: center;
  background: rgba(255, 255, 255, 0.96);
}

.finance-share-ring-inner span {
  font-size: 12px;
  color: #7b8796;
}

.finance-share-ring-inner strong {
  margin: 0;
  font-size: 24px;
}

.finance-legend {
  display: grid;
  gap: 8px;
  width: 100%;
}

.finance-legend-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #6d7a89;
  font-size: 12px;
}

.finance-legend-item strong {
  font-size: 14px;
  color: #132238;
}

.analysis-chip {
  padding: 8px 12px;
  border-radius: 999px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.82);
  white-space: nowrap;
}

.success-chip {
  color: #157347;
}

.overdue-chip {
  color: #c2410c;
}

.cool-chip {
  color: #1d4ed8;
}

.pending-chip {
  color: #7c3aed;
}

.cool-dot {
  background: #3b82f6;
}

.pending-dot {
  background: #8b5cf6;
}

.analysis-card-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 108px;
  gap: 16px;
  align-items: center;
}

.analysis-value {
  font-size: clamp(34px, 2.6vw, 46px);
  font-weight: 700;
  line-height: 0.96;
  letter-spacing: -0.03em;
  color: #132238;
  white-space: nowrap;
}

.analysis-copy {
  margin: 14px 0 0;
  color: #5f6f82;
  line-height: 1.7;
}

.success-fill {
  background: linear-gradient(90deg, #16a34a, #4ade80);
}

.overdue-fill {
  background: linear-gradient(90deg, #f97316, #fb923c);
}

.analysis-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.finance-metrics {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.analysis-metric {
  padding: 12px 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.62);
}

.analysis-metric strong,
.analysis-metric span {
  display: block;
}

.analysis-metric strong {
  margin: 0 0 4px;
  font-size: 18px;
}

.analysis-metric span {
  font-size: 12px;
  color: #6d7a89;
}

.metric-list {
  display: grid;
  gap: 16px;
  margin-top: 20px;
}

.metric-row {
  padding: 16px;
  border-radius: 18px;
  background: linear-gradient(135deg, #fafcff, #f3f7fb);
}

.metric-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.metric-track {
  height: 12px;
  margin-top: 12px;
  border-radius: 999px;
  overflow: hidden;
  background: #e7edf5;
}

.metric-fill {
  height: 100%;
  border-radius: inherit;
}

.warm-fill {
  background: linear-gradient(90deg, #f59e0b, #fcd34d);
}

.cool-fill {
  background: linear-gradient(90deg, #2563eb, #38bdf8);
}

.notice-fill {
  background: linear-gradient(90deg, #14b8a6, #5eead4);
}

.trend-chart {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 14px;
  align-items: end;
  margin-top: 20px;
}

.trend-item {
  display: grid;
  gap: 10px;
  justify-items: center;
  text-align: center;
}

.trend-bar-shell {
  width: 100%;
  height: 180px;
  display: flex;
  align-items: end;
  justify-content: center;
  border-radius: 18px;
  background: linear-gradient(180deg, #f7fafc, #edf3f9);
  padding: 12px;
}

.trend-bar {
  width: 100%;
  border-radius: 16px 16px 10px 10px;
  background: linear-gradient(180deg, #2563eb, #60a5fa);
}

.quality-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 20px;
}

.quality-card {
  padding: 18px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.08), rgba(255, 255, 255, 0.96));
}

.quality-card span {
  color: #6a7b90;
}

.quality-card strong {
  display: block;
  margin-top: 10px;
  font-size: 28px;
}

.compact {
  margin-top: 18px;
}

.performance-grid {
  display: grid;
  gap: 14px;
  margin-top: 20px;
}

.performance-card {
  padding: 16px;
  border-radius: 18px;
  background: linear-gradient(135deg, #fbfdff, #f0f6ff);
}

.empty-state {
  padding: 28px;
  border-radius: 18px;
  background: #f5f7fa;
  color: #6a7b90;
  text-align: center;
}

@media (max-width: 1100px) {
  .dashboard-top-grid,
  .finance-grid,
  .trend-chart,
  .quality-grid {
    grid-template-columns: 1fr;
  }

  .rate-card-body,
  .analysis-card-body,
  .analysis-metrics,
  .rate-breakdown {
    grid-template-columns: 1fr;
  }

  .rate-ring {
    justify-self: start;
  }
}

@media (max-width: 1500px) {
  .dashboard-top-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .rate-card {
    grid-column: 1 / -1;
  }
}
</style>
