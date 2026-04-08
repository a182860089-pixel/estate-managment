<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  fetchStaffBillingInfo,
  fetchStaffOwnerInfo,
  fetchStaffProperties,
  type BillCategory,
  type BillStatus,
  type PaymentChannel,
  type PaymentStatus,
  type PropertyStatus,
  type PropertyUnit,
  type ResidentType,
  type StaffBillingInfo,
  type StaffOwnerInfo,
} from '@smart-community/api-client'

type DetailPanel = 'owner' | 'billing'

type ResidentBillingContext = {
  propertyCode?: string
  activePanel?: DetailPanel
  syncKey?: number
}

const props = defineProps<{
  context?: ResidentBillingContext
}>()

const propertyLoading = ref(false)
const detailLoading = ref(false)
const propertySearch = ref('')
const activePanel = ref<DetailPanel>('owner')
const selectedPropertyCode = ref('')
const properties = ref<PropertyUnit[]>([])
const ownerInfo = ref<StaffOwnerInfo | null>(null)
const billingInfo = ref<StaffBillingInfo | null>(null)

const residentTypeMap: Record<ResidentType, string> = {
  OWNER: '户主',
  FAMILY: '家庭成员',
  TENANT: '租户',
}

const propertyStatusMap: Record<PropertyStatus, string> = {
  OCCUPIED: '自住',
  RENTED: '出租',
  VACANT: '空置',
}

const billCategoryMap: Record<BillCategory, string> = {
  PROPERTY_FEE: '物业费',
  PARKING_FEE: '停车费',
  WATER_FEE: '水费',
  ELECTRICITY_FEE: '电费',
}

const billStatusMap: Record<BillStatus, string> = {
  UNPAID: '待缴费',
  OVERDUE: '已逾期',
  PAID: '已缴费',
  REFUNDED: '已退款',
}

const paymentChannelMap: Record<PaymentChannel, string> = {
  WECHAT: '微信',
  ALIPAY: '支付宝',
}

const paymentStatusMap: Record<PaymentStatus, string> = {
  CREATED: '待支付',
  SUCCESS: '成功',
  REFUNDED: '已退款',
  FAILED: '失败',
}

const filteredProperties = computed(() => {
  const keyword = propertySearch.value.trim().toLowerCase()
  if (!keyword) {
    return properties.value
  }

  return properties.value.filter((item) =>
    item.propertyCode.toLowerCase().includes(keyword)
      || item.ownerName.toLowerCase().includes(keyword)
      || `${item.buildingName}${item.unitNo}${item.roomNo}`.toLowerCase().includes(keyword),
  )
})

const selectedProperty = computed(() =>
  properties.value.find((item) => item.propertyCode === selectedPropertyCode.value) ?? null,
)

const billingSummaryCards = computed(() => {
  if (!billingInfo.value) {
    return []
  }

  return [
    { label: '累计账单', value: billingInfo.value.totalBillCount, note: formatCurrency(billingInfo.value.totalBillAmount) },
    { label: '待缴账单', value: billingInfo.value.unpaidBillCount, note: formatCurrency(billingInfo.value.unpaidAmount) },
    { label: '已缴账单', value: billingInfo.value.paidBillCount, note: formatCurrency(billingInfo.value.paidAmount) },
    { label: '退款账单', value: billingInfo.value.refundedBillCount, note: formatCurrency(billingInfo.value.refundedAmount) },
  ]
})

function formatCurrency(value?: number) {
  return `￥${Number(value ?? 0).toFixed(2)}`
}

function formatDate(value?: string) {
  if (!value) return '未更新'
  return value.replace('T', ' ').slice(0, 16)
}

async function loadProperties() {
  propertyLoading.value = true
  try {
    const { data } = await fetchStaffProperties()
    properties.value = data.data

    if (!properties.value.length) {
      selectedPropertyCode.value = ''
      ownerInfo.value = null
      billingInfo.value = null
      return
    }

    const targetCode = props.context?.propertyCode
    const hasTarget = targetCode && properties.value.some((item) => item.propertyCode === targetCode)
    await selectProperty(hasTarget ? targetCode! : properties.value[0].propertyCode)
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '房屋列表加载失败')
  } finally {
    propertyLoading.value = false
  }
}

async function loadPropertyDetails(propertyCode: string) {
  detailLoading.value = true
  try {
    const [ownerResponse, billingResponse] = await Promise.all([
      fetchStaffOwnerInfo(propertyCode),
      fetchStaffBillingInfo(propertyCode),
    ])
    ownerInfo.value = ownerResponse.data.data
    billingInfo.value = billingResponse.data.data
  } catch (error) {
    ownerInfo.value = null
    billingInfo.value = null
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '住户与缴费信息加载失败')
  } finally {
    detailLoading.value = false
  }
}

async function selectProperty(propertyCode: string) {
  if (!propertyCode) {
    return
  }
  selectedPropertyCode.value = propertyCode
  await loadPropertyDetails(propertyCode)
}

async function syncFromContext() {
  if (props.context?.activePanel) {
    activePanel.value = props.context.activePanel
  }

  const targetCode = props.context?.propertyCode
  if (!targetCode || !properties.value.length) {
    return
  }

  const matched = properties.value.find((item) => item.propertyCode === targetCode)
  if (!matched) {
    ElMessage.warning(`未找到房屋 ${targetCode}，已保留当前查询列表`)
    return
  }

  if (selectedPropertyCode.value !== targetCode) {
    await selectProperty(targetCode)
  }
}

watch(
  () => [props.context?.propertyCode, props.context?.activePanel, props.context?.syncKey],
  async () => {
    await syncFromContext()
  },
)

onMounted(async () => {
  await loadProperties()
  await syncFromContext()
})
</script>

<template>
  <section class="query-shell">
    <aside class="panel property-sidebar">
      <div class="panel-head">
        <div>
          <h3>住户缴费查询</h3>
          <p class="panel-tip">默认展示全部房屋，可按房屋编码或户主姓名筛选。</p>
        </div>
      </div>

      <el-input
        v-model="propertySearch"
        placeholder="搜索房屋编码 / 户主姓名"
        clearable
        class="search-box"
      />

      <div v-loading="propertyLoading" class="property-list">
        <template v-if="filteredProperties.length">
          <button
            v-for="item in filteredProperties"
            :key="item.id"
            class="property-item"
            :class="{ active: item.propertyCode === selectedPropertyCode }"
            type="button"
            @click="selectProperty(item.propertyCode)"
          >
            <strong>{{ item.propertyCode }}</strong>
            <span>{{ item.ownerName }}</span>
            <small>{{ item.buildingName }} / {{ item.unitNo }} / {{ item.roomNo }}</small>
            <em>{{ propertyStatusMap[item.status] ?? item.status }}</em>
          </button>
        </template>
        <el-empty v-else description="暂无房屋数据" />
      </div>
    </aside>

    <section class="panel detail-panel">
      <div class="panel-head detail-head">
        <div>
          <h3>{{ selectedProperty?.propertyCode || '未选择房屋' }}</h3>
          <p class="panel-tip">
            <template v-if="selectedProperty">
              {{ selectedProperty.ownerName }} / {{ selectedProperty.buildingName }} {{ selectedProperty.unitNo }} {{ selectedProperty.roomNo }}
            </template>
            <template v-else>
              请选择左侧房屋查看户主与缴费信息。
            </template>
          </p>
        </div>
        <el-segmented
          v-model="activePanel"
          :options="[
            { label: '户主信息', value: 'owner' },
            { label: '缴费信息', value: 'billing' },
          ]"
        />
      </div>

      <div v-if="!selectedProperty" class="empty-wrap">
        <el-empty description="暂无可查看房屋" />
      </div>

      <div v-else v-loading="detailLoading">
        <template v-if="activePanel === 'owner'">
          <template v-if="ownerInfo">
            <div class="info-grid">
              <div class="mini-card">
                <span>房屋编码</span>
                <strong>{{ ownerInfo.property.propertyCode }}</strong>
              </div>
              <div class="mini-card">
                <span>户主姓名</span>
                <strong>{{ ownerInfo.property.ownerName }}</strong>
              </div>
              <div class="mini-card">
                <span>联系电话</span>
                <strong>{{ ownerInfo.property.ownerPhone || '未登记' }}</strong>
              </div>
              <div class="mini-card">
                <span>房屋状态</span>
                <strong>{{ propertyStatusMap[ownerInfo.property.status] ?? ownerInfo.property.status }}</strong>
              </div>
            </div>

            <el-descriptions border :column="2" class="detail-descriptions">
              <el-descriptions-item label="楼栋">{{ ownerInfo.property.buildingName }}</el-descriptions-item>
              <el-descriptions-item label="单元">{{ ownerInfo.property.unitNo }}</el-descriptions-item>
              <el-descriptions-item label="房号">{{ ownerInfo.property.roomNo }}</el-descriptions-item>
              <el-descriptions-item label="建筑面积">{{ ownerInfo.property.area }} ㎡</el-descriptions-item>
            </el-descriptions>

            <div class="section-head">
              <h4>关联住户</h4>
              <span>共 {{ ownerInfo.residents.length }} 人</span>
            </div>
            <el-table :data="ownerInfo.residents" size="small" empty-text="暂无住户档案">
              <el-table-column prop="residentName" label="姓名" min-width="100" />
              <el-table-column label="身份" min-width="100">
                <template #default="{ row }">
                  {{ residentTypeMap[row.residentType] ?? row.residentType }}
                </template>
              </el-table-column>
              <el-table-column prop="phone" label="电话" min-width="120" />
              <el-table-column label="入住时间" min-width="120">
                <template #default="{ row }">
                  {{ row.moveInDate || '未登记' }}
                </template>
              </el-table-column>
              <el-table-column label="迁出时间" min-width="120">
                <template #default="{ row }">
                  {{ row.moveOutDate || '在住' }}
                </template>
              </el-table-column>
              <el-table-column label="紧急联系人" min-width="160">
                <template #default="{ row }">
                  {{ row.emergencyContact || '未登记' }}<span v-if="row.emergencyPhone"> / {{ row.emergencyPhone }}</span>
                </template>
              </el-table-column>
            </el-table>
          </template>
          <el-empty v-else description="暂无户主信息" />
        </template>

        <template v-else>
          <template v-if="billingInfo">
            <div class="summary-grid">
              <div v-for="item in billingSummaryCards" :key="item.label" class="mini-card">
                <span>{{ item.label }}</span>
                <strong>{{ item.value }}</strong>
                <small>{{ item.note }}</small>
              </div>
            </div>

            <div class="section-head">
              <h4>账单明细</h4>
              <span>{{ billingInfo.property.propertyCode }} / {{ billingInfo.property.ownerName }}</span>
            </div>
            <el-table :data="billingInfo.bills" size="small" empty-text="暂无账单" max-height="260">
              <el-table-column prop="billNo" label="账单号" min-width="160" />
              <el-table-column label="费用类型" min-width="110">
                <template #default="{ row }">
                  {{ billCategoryMap[row.category] ?? row.category }}
                </template>
              </el-table-column>
              <el-table-column label="金额" min-width="100">
                <template #default="{ row }">
                  {{ formatCurrency(row.amount) }}
                </template>
              </el-table-column>
              <el-table-column prop="dueDate" label="截止日期" min-width="110" />
              <el-table-column label="状态" min-width="90">
                <template #default="{ row }">
                  {{ billStatusMap[row.status] ?? row.status }}
                </template>
              </el-table-column>
              <el-table-column label="支付渠道" min-width="100">
                <template #default="{ row }">
                  {{ row.paymentChannel ? paymentChannelMap[row.paymentChannel] ?? row.paymentChannel : '未支付' }}
                </template>
              </el-table-column>
              <el-table-column label="支付时间" min-width="140">
                <template #default="{ row }">
                  {{ formatDate(row.paidAt) }}
                </template>
              </el-table-column>
            </el-table>

            <div class="section-head">
              <h4>缴费记录</h4>
              <span>共 {{ billingInfo.paymentRecords.length }} 条</span>
            </div>
            <el-table :data="billingInfo.paymentRecords" size="small" empty-text="暂无缴费记录" max-height="260">
              <el-table-column prop="paymentNo" label="支付单号" min-width="170" />
              <el-table-column prop="billNo" label="账单号" min-width="150" />
              <el-table-column label="费用类型" min-width="100">
                <template #default="{ row }">
                  {{ row.category ? billCategoryMap[row.category] ?? row.category : '未知' }}
                </template>
              </el-table-column>
              <el-table-column label="金额" min-width="100">
                <template #default="{ row }">
                  {{ formatCurrency(row.amount) }}
                </template>
              </el-table-column>
              <el-table-column label="渠道" min-width="90">
                <template #default="{ row }">
                  {{ paymentChannelMap[row.channel] ?? row.channel }}
                </template>
              </el-table-column>
              <el-table-column label="状态" min-width="90">
                <template #default="{ row }">
                  {{ paymentStatusMap[row.status] ?? row.status }}
                </template>
              </el-table-column>
              <el-table-column label="支付时间" min-width="140">
                <template #default="{ row }">
                  {{ formatDate(row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
          </template>
          <el-empty v-else description="暂无缴费信息" />
        </template>
      </div>
    </section>
  </section>
</template>

<style scoped>
.query-shell {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 18px;
}

.property-sidebar {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 680px;
}

.detail-panel {
  min-height: 680px;
}

.detail-head {
  margin-bottom: 18px;
}

.search-box {
  margin-bottom: 4px;
}

.property-list {
  display: grid;
  gap: 12px;
  align-content: start;
}

.property-item {
  display: grid;
  gap: 6px;
  width: 100%;
  padding: 16px;
  border: 1px solid rgba(26, 54, 33, 0.1);
  border-radius: 18px;
  background: #f4f7f1;
  color: #19321f;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s ease;
}

.property-item:hover,
.property-item.active {
  border-color: rgba(59, 130, 246, 0.25);
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.12), rgba(255, 255, 255, 0.92));
}

.property-item strong {
  font-size: 16px;
}

.property-item small,
.property-item em {
  color: #61746b;
  font-style: normal;
}

.panel-tip {
  margin: 4px 0 0;
  color: #61746b;
}

.empty-wrap {
  min-height: 360px;
  display: grid;
  place-items: center;
}

.info-grid,
.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.mini-card {
  display: grid;
  gap: 6px;
  padding: 16px;
  border-radius: 18px;
  background: #f4f7f1;
}

.mini-card strong {
  font-size: 24px;
  line-height: 1.1;
}

.mini-card small {
  color: #61746b;
}

.detail-descriptions {
  margin: 18px 0;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 18px 0 12px;
}

.section-head h4 {
  margin: 0;
}

@media (max-width: 1180px) {
  .query-shell {
    grid-template-columns: 1fr;
  }

  .property-sidebar,
  .detail-panel {
    min-height: auto;
  }
}

@media (max-width: 980px) {
  .info-grid,
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 680px) {
  .info-grid,
  .summary-grid {
    grid-template-columns: 1fr;
  }
}
</style>
