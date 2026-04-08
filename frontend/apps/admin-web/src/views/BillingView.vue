<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createAdminChargeItem,
  deleteAdminChargeItem,
  fetchAdminBills,
  fetchAdminChargeItems,
  fetchAdminPaymentRecords,
  generateAdminBills,
  refundAdminBill,
  type Bill,
  type BillCategory,
  type ChargeItem,
  type ChargeItemPayload,
  type PaymentRecord,
  type PropertyStatus,
  updateAdminChargeItem,
} from '@smart-community/api-client'

const activeTab = ref('items')
const loading = ref(false)
const bills = ref<Bill[]>([])
const chargeItems = ref<ChargeItem[]>([])
const paymentRecords = ref<PaymentRecord[]>([])
const refundingId = ref<number | null>(null)
const chargeDialogVisible = ref(false)
const chargeSubmitting = ref(false)
const generationSubmitting = ref(false)
const editingChargeItemId = ref<number | null>(null)

const chargeForm = reactive<ChargeItemPayload>({
  itemName: '',
  category: 'PROPERTY_FEE',
  defaultAmount: 0,
  active: true,
  targetPropertyStatus: undefined,
  description: '',
})

const generateForm = reactive({
  chargeItemId: undefined as number | undefined,
  dueDate: '',
  amount: undefined as number | undefined,
  propertyCodesText: '',
})

const billCategoryMap: Record<BillCategory, string> = {
  PROPERTY_FEE: '物业费',
  PARKING_FEE: '停车费',
  WATER_FEE: '水费',
  ELECTRICITY_FEE: '电费',
}

const propertyStatusMap: Record<PropertyStatus, string> = {
  OCCUPIED: '已入住',
  RENTED: '出租中',
  VACANT: '空置',
}

const billStatusMap: Record<string, string> = {
  UNPAID: '待缴费',
  OVERDUE: '已逾期',
  PAID: '已支付',
  REFUNDED: '已退款',
}

const collectionAmount = computed(() => bills.value
  .filter((item) => item.status === 'PAID')
  .reduce((total, item) => total + Number(item.amount || 0), 0))
const overdueAmount = computed(() => bills.value
  .filter((item) => item.status === 'UNPAID' || item.status === 'OVERDUE')
  .reduce((total, item) => total + Number(item.amount || 0), 0))

function formatMoney(value?: number) {
  return Number(value || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

function tagType(status: string) {
  if (status === 'PAID') return 'success'
  if (status === 'OVERDUE') return 'danger'
  if (status === 'REFUNDED') return 'info'
  return 'warning'
}

function resetChargeForm() {
  editingChargeItemId.value = null
  chargeForm.itemName = ''
  chargeForm.category = 'PROPERTY_FEE'
  chargeForm.defaultAmount = 0
  chargeForm.active = true
  chargeForm.targetPropertyStatus = undefined
  chargeForm.description = ''
}

async function loadData() {
  loading.value = true
  try {
    const [{ data: chargeData }, { data: billData }, { data: paymentData }] = await Promise.all([
      fetchAdminChargeItems(),
      fetchAdminBills(),
      fetchAdminPaymentRecords(),
    ])
    chargeItems.value = chargeData.data
    bills.value = billData.data
    paymentRecords.value = paymentData.data
  } catch {
    ElMessage.error('收费模块数据加载失败，请刷新后重试')
  } finally {
    loading.value = false
  }
}

function openCreateChargeItem() {
  resetChargeForm()
  chargeDialogVisible.value = true
}

function openEditChargeItem(row: ChargeItem) {
  editingChargeItemId.value = row.id
  chargeForm.itemName = row.itemName
  chargeForm.category = row.category
  chargeForm.defaultAmount = Number(row.defaultAmount || 0)
  chargeForm.active = row.active
  chargeForm.targetPropertyStatus = row.targetPropertyStatus
  chargeForm.description = row.description || ''
  chargeDialogVisible.value = true
}

async function submitChargeItem() {
  chargeSubmitting.value = true
  try {
    if (editingChargeItemId.value) {
      await updateAdminChargeItem(editingChargeItemId.value, chargeForm)
      ElMessage.success('收费项目更新成功')
    } else {
      await createAdminChargeItem(chargeForm)
      ElMessage.success('收费项目创建成功')
    }
    chargeDialogVisible.value = false
    resetChargeForm()
    await loadData()
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '收费项目保存失败')
  } finally {
    chargeSubmitting.value = false
  }
}

async function removeChargeItem(row: ChargeItem) {
  try {
    await ElMessageBox.confirm(`确认删除收费项目 ${row.itemName} 吗？`, '删除提示', { type: 'warning' })
    await deleteAdminChargeItem(row.id)
    ElMessage.success('收费项目删除成功')
    await loadData()
  } catch (error) {
    if (error === 'cancel') return
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '收费项目删除失败')
  }
}

async function submitBillGeneration() {
  if (!generateForm.chargeItemId || !generateForm.dueDate) {
    ElMessage.warning('请先选择收费项目并填写应缴日期')
    return
  }

  generationSubmitting.value = true
  try {
    const propertyCodes = generateForm.propertyCodesText
      .split(',')
      .map((item) => item.trim())
      .filter(Boolean)

    const { data } = await generateAdminBills({
      chargeItemId: generateForm.chargeItemId,
      dueDate: generateForm.dueDate,
      amount: generateForm.amount,
      propertyCodes: propertyCodes.length ? propertyCodes : undefined,
    })

    ElMessage.success(`账单生成完成，本次新增 ${data.data.generatedCount} 笔`)
    generateForm.amount = undefined
    generateForm.propertyCodesText = ''
    activeTab.value = 'bills'
    await loadData()
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '账单生成失败')
  } finally {
    generationSubmitting.value = false
  }
}

async function handleRefund(billId: number) {
  refundingId.value = billId
  try {
    await refundAdminBill(billId)
    ElMessage.success('退款处理完成')
    await loadData()
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '退款失败')
  } finally {
    refundingId.value = null
  }
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <section class="grid-cards">
    <article class="stat-card warm">
      <span>收费项目</span>
      <strong>{{ chargeItems.length }}</strong>
    </article>
    <article class="stat-card">
      <span>账单总数</span>
      <strong>{{ bills.length }}</strong>
    </article>
    <article class="stat-card cool">
      <span>已收金额</span>
      <strong>{{ formatMoney(collectionAmount) }}</strong>
    </article>
    <article class="stat-card">
      <span>欠费金额</span>
      <strong>{{ formatMoney(overdueAmount) }}</strong>
    </article>
  </section>

  <article class="panel">
    <div class="panel-head">
      <div>
        <h3>收费配置与账单处理</h3>
        <p class="panel-tip">支持收费项目配置、批量生成账单、支付记录追踪和退款处理。</p>
      </div>
      <el-button plain @click="loadData">刷新</el-button>
    </div>

    <el-tabs v-model="activeTab" class="billing-tabs">
      <el-tab-pane label="收费项目" name="items">
        <div class="toolbar">
          <el-button type="primary" @click="openCreateChargeItem">新增收费项目</el-button>
        </div>
        <el-table v-loading="loading" :data="chargeItems">
          <el-table-column prop="itemCode" label="项目编码" width="150" />
          <el-table-column prop="itemName" label="项目名称" min-width="150" />
          <el-table-column label="收费类型" width="120">
            <template #default="{ row }">
              {{ billCategoryMap[row.category] ?? row.category }}
            </template>
          </el-table-column>
          <el-table-column label="默认金额" width="120">
            <template #default="{ row }">
              {{ formatMoney(row.defaultAmount) }}
            </template>
          </el-table-column>
          <el-table-column label="适用房屋" width="120">
            <template #default="{ row }">
              {{ row.targetPropertyStatus ? propertyStatusMap[row.targetPropertyStatus] : '全部房屋' }}
            </template>
          </el-table-column>
          <el-table-column label="启用状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.active ? 'success' : 'info'">{{ row.active ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="说明" min-width="180" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditChargeItem(row)">编辑</el-button>
              <el-button link type="danger" @click="removeChargeItem(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="账单生成" name="generate">
        <div class="generate-grid">
          <el-form label-position="top" class="generate-form">
            <el-form-item label="收费项目">
              <el-select v-model="generateForm.chargeItemId" style="width: 100%">
                <el-option
                  v-for="item in chargeItems"
                  :key="item.id"
                  :label="`${item.itemName} / ${billCategoryMap[item.category] ?? item.category}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="应缴日期">
              <el-input v-model="generateForm.dueDate" type="date" />
            </el-form-item>
            <el-form-item label="生成金额（可选）">
              <el-input-number v-model="generateForm.amount" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="指定房屋编码（可选，多个用英文逗号分隔）">
              <el-input
                v-model="generateForm.propertyCodesText"
                type="textarea"
                :rows="4"
                placeholder="例如：A-1-101,A-1-102"
              />
            </el-form-item>
            <el-button type="primary" :loading="generationSubmitting" @click="submitBillGeneration">生成账单</el-button>
          </el-form>

          <div class="generate-tips">
            <div class="tip-card">
              <strong>生成说明</strong>
              <p>未填写房屋编码时，会按收费项目的适用房屋范围批量生成账单。</p>
            </div>
            <div class="tip-card">
              <strong>去重规则</strong>
              <p>同一房屋、同一收费类型、同一应缴日期不会重复生成账单。</p>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="账单列表" name="bills">
        <el-table v-loading="loading" :data="bills">
          <el-table-column prop="billNo" label="账单号" min-width="150" />
          <el-table-column prop="propertyCode" label="房屋编码" width="120" />
          <el-table-column prop="payerName" label="缴费人" width="120" />
          <el-table-column label="费用类型" width="120">
            <template #default="{ row }">
              {{ billCategoryMap[row.category] ?? row.category }}
            </template>
          </el-table-column>
          <el-table-column label="金额" width="110">
            <template #default="{ row }">
              {{ formatMoney(row.amount) }}
            </template>
          </el-table-column>
          <el-table-column prop="dueDate" label="应缴日期" width="120" />
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="tagType(row.status)">{{ billStatusMap[row.status] ?? row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                :disabled="row.status !== 'PAID'"
                :loading="refundingId === row.id"
                @click="handleRefund(row.id)"
              >
                发起退款
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="支付记录" name="payments">
        <el-table v-loading="loading" :data="paymentRecords">
          <el-table-column prop="paymentNo" label="支付单号" min-width="150" />
          <el-table-column prop="billNo" label="账单号" min-width="150" />
          <el-table-column prop="propertyCode" label="房屋编码" width="120" />
          <el-table-column prop="payerName" label="缴费人" width="120" />
          <el-table-column label="支付渠道" width="100">
            <template #default="{ row }">
              {{ row.channel === 'WECHAT' ? '微信' : '支付宝' }}
            </template>
          </el-table-column>
          <el-table-column label="金额" width="100">
            <template #default="{ row }">
              {{ formatMoney(row.amount) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : row.status === 'REFUNDED' ? 'info' : row.status === 'CREATED' ? 'warning' : 'danger'">
                {{ row.status === 'SUCCESS' ? '成功' : row.status === 'REFUNDED' ? '已退款' : row.status === 'CREATED' ? '待支付' : row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="thirdTradeNo" label="第三方流水号" min-width="180" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </article>

  <el-dialog v-model="chargeDialogVisible" :title="editingChargeItemId ? '编辑收费项目' : '新增收费项目'" width="560px">
    <el-form label-position="top">
      <el-form-item label="项目名称">
        <el-input v-model="chargeForm.itemName" />
      </el-form-item>
      <div class="form-grid">
        <el-form-item label="收费类型">
          <el-select v-model="chargeForm.category" style="width: 100%">
            <el-option label="物业费" value="PROPERTY_FEE" />
            <el-option label="停车费" value="PARKING_FEE" />
            <el-option label="水费" value="WATER_FEE" />
            <el-option label="电费" value="ELECTRICITY_FEE" />
          </el-select>
        </el-form-item>
        <el-form-item label="默认金额">
          <el-input-number v-model="chargeForm.defaultAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="适用房屋状态">
          <el-select v-model="chargeForm.targetPropertyStatus" clearable style="width: 100%">
            <el-option label="已入住" value="OCCUPIED" />
            <el-option label="出租中" value="RENTED" />
            <el-option label="空置" value="VACANT" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="chargeForm.active" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </div>
      <el-form-item label="项目说明">
        <el-input v-model="chargeForm.description" type="textarea" :rows="4" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="chargeDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="chargeSubmitting" @click="submitChargeItem">保存</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.panel-tip {
  margin: 4px 0 0;
  color: #5f6f82;
}

.billing-tabs {
  margin-top: 14px;
}

.toolbar {
  margin-bottom: 16px;
}

.generate-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(260px, 0.7fr);
  gap: 18px;
}

.generate-form,
.generate-tips {
  padding: 18px;
  border-radius: 18px;
  background: #f7f9fc;
}

.generate-tips {
  display: grid;
  gap: 14px;
}

.tip-card {
  padding: 18px;
  border-radius: 16px;
  background: white;
}

.tip-card strong,
.tip-card p {
  display: block;
  margin: 0;
}

.tip-card p {
  margin-top: 10px;
  color: #5f6f82;
  line-height: 1.7;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

@media (max-width: 1100px) {
  .generate-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
