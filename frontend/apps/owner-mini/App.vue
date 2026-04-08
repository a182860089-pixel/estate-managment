<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  createOwnerWorkOrder,
  fetchOwnerBills,
  fetchOwnerHome,
  fetchOwnerWorkOrders,
  login,
  payOwnerBill,
  type Bill,
  type OwnerHome,
  type WorkOrder,
} from '@smart-community/api-client'

type TabKey = 'home' | 'bills' | 'workorders'

const token = ref(localStorage.getItem('smart-community-owner-token') ?? '')
const loading = ref(false)
const payingBillId = ref<number | null>(null)
const creatingOrder = ref(false)
const activeTab = ref<TabKey>('home')

const form = reactive({
  username: 'owner01',
  password: 'owner123',
})

const home = ref<OwnerHome | null>(null)
const bills = ref<Bill[]>([])
const workOrders = ref<WorkOrder[]>([])

const workOrderForm = reactive({
  type: 'REPAIR',
  title: '',
  description: '',
  contactPhone: '13800000003',
  priority: 'MEDIUM',
})

const unreadSummary = computed(() => ({
  unpaidBills: bills.value.filter((item) => item.status !== 'PAID').length,
  pendingOrders: workOrders.value.filter((item) => item.status !== 'COMPLETED').length,
}))

const billCategoryMap: Record<string, string> = {
  PROPERTY_FEE: '物业费',
  PARKING_FEE: '停车费',
  WATER_FEE: '水费',
  ELECTRICITY_FEE: '电费',
}

const billStatusMap: Record<string, string> = {
  UNPAID: '未支付',
  OVERDUE: '已逾期',
  PAID: '已支付',
  REFUNDED: '已退款',
}

const workOrderStatusMap: Record<string, string> = {
  CREATED: '待受理',
  ACCEPTED: '已受理',
  PROCESSING: '处理中',
  COMPLETED: '已完成',
  CLOSED: '已归档',
}

async function loadOwnerData() {
  const [homeResult, billResult, orderResult] = await Promise.all([
    fetchOwnerHome(),
    fetchOwnerBills(),
    fetchOwnerWorkOrders(),
  ])
  home.value = homeResult.data.data
  bills.value = billResult.data.data
  workOrders.value = orderResult.data.data
}

async function handleLogin() {
  loading.value = true
  try {
    const { data } = await login(form)
    localStorage.setItem('smart-community-owner-token', data.data.accessToken)
    localStorage.setItem('smart-community-token', data.data.accessToken)
    token.value = data.data.accessToken
    await loadOwnerData()
  } catch {
    window.alert('登录失败，请确认后端已启动，演示账号：owner01 / owner123')
  } finally {
    loading.value = false
  }
}

async function handlePayBill(billId: number) {
  payingBillId.value = billId
  try {
    await payOwnerBill(billId, { channel: 'WECHAT' })
    await loadOwnerData()
    window.alert('沙箱支付已完成')
  } catch {
    window.alert('支付失败，请稍后重试')
  } finally {
    payingBillId.value = null
  }
}

async function handleCreateWorkOrder() {
  if (!workOrderForm.title || !workOrderForm.description || !workOrderForm.contactPhone) {
    window.alert('请先填写完整的工单信息')
    return
  }

  creatingOrder.value = true
  try {
    await createOwnerWorkOrder({
      type: workOrderForm.type,
      title: workOrderForm.title,
      description: workOrderForm.description,
      contactPhone: workOrderForm.contactPhone,
      priority: workOrderForm.priority,
    })
    workOrderForm.title = ''
    workOrderForm.description = ''
    await loadOwnerData()
    activeTab.value = 'workorders'
    window.alert('工单已提交')
  } catch {
    window.alert('工单提交失败')
  } finally {
    creatingOrder.value = false
  }
}

function logout() {
  localStorage.removeItem('smart-community-owner-token')
  localStorage.removeItem('smart-community-token')
  token.value = ''
  home.value = null
  bills.value = []
  workOrders.value = []
}

onMounted(async () => {
  if (!token.value) return
  try {
    await loadOwnerData()
  } catch {
    logout()
  }
})
</script>

<template>
  <div v-if="!token" class="owner-login">
    <div class="login-card">
      <p class="eyebrow">Owner Portal</p>
      <h1>智慧社区业主端</h1>
      <p class="subtitle">查看账单、提交报修、跟踪工单和接收社区公告。</p>
      <label class="field">
        <span>用户名</span>
        <input v-model="form.username" />
      </label>
      <label class="field">
        <span>密码</span>
        <input v-model="form.password" type="password" />
      </label>
      <button class="primary-button" :disabled="loading" @click="handleLogin">
        {{ loading ? '登录中...' : '登录业主端' }}
      </button>
      <p class="hint">演示账号：owner01 / owner123</p>
    </div>
  </div>

  <div v-else class="owner-shell">
    <aside class="owner-sidebar">
      <div>
        <p class="eyebrow">Smart Community</p>
        <h2>业主服务</h2>
      </div>
      <button class="nav-button" :class="{ active: activeTab === 'home' }" @click="activeTab = 'home'">首页</button>
      <button class="nav-button" :class="{ active: activeTab === 'bills' }" @click="activeTab = 'bills'">我的账单</button>
      <button class="nav-button" :class="{ active: activeTab === 'workorders' }" @click="activeTab = 'workorders'">报事报修</button>
      <button class="nav-button ghost" @click="logout">退出登录</button>
    </aside>

    <main class="owner-main">
      <section v-if="activeTab === 'home'" class="section-stack">
        <article class="panel hero-panel">
          <p class="muted">{{ home?.property.buildingName }} {{ home?.property.unitNo }} {{ home?.property.roomNo }}</p>
          <h1>{{ home?.property.ownerName }}，欢迎回来</h1>
          <p class="muted">待缴账单 {{ unreadSummary.unpaidBills }} 笔，待处理工单 {{ unreadSummary.pendingOrders }} 笔</p>
        </article>

        <section class="summary-grid">
          <article class="panel">
            <span class="muted">在线缴费</span>
            <strong>{{ unreadSummary.unpaidBills }}</strong>
          </article>
          <article class="panel">
            <span class="muted">家庭住户</span>
            <strong>{{ home?.residents.length ?? 0 }}</strong>
          </article>
          <article class="panel">
            <span class="muted">服务工单</span>
            <strong>{{ workOrders.length }}</strong>
          </article>
        </section>

        <article class="panel">
          <h3>社区公告</h3>
          <div class="notice-list">
            <div v-for="notice in home?.latestNotices" :key="notice.id" class="notice-item">
              <strong>{{ notice.title }}</strong>
              <span>{{ notice.content }}</span>
            </div>
          </div>
        </article>
      </section>

      <section v-else-if="activeTab === 'bills'" class="section-stack">
        <article class="panel">
          <h3>我的账单</h3>
          <div class="card-list">
            <div v-for="bill in bills" :key="bill.id" class="card-row">
              <div>
                <strong>{{ billCategoryMap[bill.category] ?? bill.category }} {{ bill.billNo }}</strong>
                <p>{{ Number(bill.amount).toFixed(2) }} 元 · {{ billStatusMap[bill.status] ?? bill.status }}</p>
              </div>
              <button
                class="secondary-button"
                :disabled="bill.status === 'PAID' || payingBillId === bill.id"
                @click="handlePayBill(bill.id)"
              >
                {{ payingBillId === bill.id ? '支付中...' : '立即支付' }}
              </button>
            </div>
          </div>
        </article>
      </section>

      <section v-else class="section-stack">
        <article class="panel">
          <h3>提交工单</h3>
          <div class="form-grid">
            <label class="field">
              <span>工单类型</span>
              <select v-model="workOrderForm.type">
                <option value="REPAIR">报修</option>
                <option value="COMPLAINT">投诉</option>
                <option value="SUGGESTION">建议</option>
              </select>
            </label>
            <label class="field">
              <span>优先级</span>
              <select v-model="workOrderForm.priority">
                <option value="HIGH">高</option>
                <option value="MEDIUM">中</option>
                <option value="LOW">低</option>
              </select>
            </label>
            <label class="field full-width">
              <span>工单标题</span>
              <input v-model="workOrderForm.title" />
            </label>
            <label class="field full-width">
              <span>问题描述</span>
              <textarea v-model="workOrderForm.description" rows="4" />
            </label>
            <label class="field full-width">
              <span>联系电话</span>
              <input v-model="workOrderForm.contactPhone" />
            </label>
          </div>
          <button class="primary-button" :disabled="creatingOrder" @click="handleCreateWorkOrder">
            {{ creatingOrder ? '提交中...' : '提交工单' }}
          </button>
        </article>

        <article class="panel">
          <h3>工单进度</h3>
          <div class="card-list">
            <div v-for="order in workOrders" :key="order.id" class="card-row align-top">
              <div>
                <strong>{{ order.title }}</strong>
                <p>{{ workOrderStatusMap[order.status] ?? order.status }} · {{ order.assigneeName || '待分派' }}</p>
                <p class="muted">{{ order.description }}</p>
              </div>
              <span class="status-pill">{{ workOrderStatusMap[order.status] ?? order.status }}</span>
            </div>
          </div>
        </article>
      </section>
    </main>
  </div>
</template>

<style>
:root {
  color: #173152;
  background:
    radial-gradient(circle at top, rgba(255, 205, 138, 0.28), transparent 28%),
    linear-gradient(180deg, #fff9f1 0%, #f4f7fb 100%);
  font-family: "Segoe UI", "PingFang SC", sans-serif;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
}

.owner-login,
.owner-shell {
  min-height: 100vh;
}

.owner-login {
  display: grid;
  place-items: center;
  padding: 24px;
}

.login-card,
.panel {
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(23, 49, 82, 0.08);
  border-radius: 28px;
  box-shadow: 0 24px 60px rgba(34, 58, 90, 0.1);
}

.login-card {
  width: min(420px, 100%);
  padding: 32px;
}

.subtitle,
.hint,
.muted,
.card-row p,
.notice-item span {
  color: #6b7c93;
}

.field {
  display: grid;
  gap: 8px;
  margin-bottom: 16px;
}

.field input,
.field select,
.field textarea {
  width: 100%;
  border: 1px solid rgba(23, 49, 82, 0.12);
  border-radius: 16px;
  padding: 12px 14px;
  font: inherit;
  background: #fff;
}

.eyebrow {
  margin: 0 0 8px;
  color: #9a5b1f;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  font-size: 12px;
}

.primary-button,
.secondary-button,
.nav-button {
  border: 0;
  border-radius: 16px;
  padding: 12px 16px;
  cursor: pointer;
  font: inherit;
}

.primary-button {
  color: white;
  background: linear-gradient(135deg, #ff9e46, #ef6c3d);
}

.secondary-button {
  color: #17405f;
  background: rgba(23, 107, 185, 0.1);
}

.owner-shell {
  display: grid;
  grid-template-columns: 230px 1fr;
}

.owner-sidebar {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 28px 20px;
  color: white;
  background: rgba(18, 38, 64, 0.96);
}

.owner-main {
  padding: 28px;
}

.section-stack {
  display: grid;
  gap: 18px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.summary-grid .panel strong {
  display: block;
  margin-top: 12px;
  font-size: 30px;
}

.hero-panel h1,
.panel h3 {
  margin: 0 0 12px;
}

.card-list,
.notice-list {
  display: grid;
  gap: 12px;
}

.card-row,
.notice-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border-radius: 20px;
  background: #f4f7fb;
}

.card-row.align-top {
  align-items: flex-start;
}

.status-pill {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 159, 74, 0.16);
  color: #a35d22;
  white-space: nowrap;
}

.nav-button {
  color: white;
  text-align: left;
  background: rgba(255, 255, 255, 0.08);
}

.nav-button.active {
  background: linear-gradient(135deg, #ffb74c, #f97316);
}

.nav-button.ghost {
  margin-top: auto;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.full-width {
  grid-column: 1 / -1;
}

@media (max-width: 980px) {
  .owner-shell,
  .summary-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .owner-sidebar {
    flex-direction: row;
    flex-wrap: wrap;
  }
}
</style>
