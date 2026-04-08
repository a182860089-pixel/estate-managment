<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  fetchStaffWorkOrderDetail,
  fetchStaffWorkOrders,
  type WorkOrder,
  type WorkOrderDetail,
  type WorkOrderStatus,
  updateStaffWorkOrderStatus,
} from '@smart-community/api-client'

const emit = defineEmits<{
  (event: 'open-resident-billing', payload: { propertyCode: string; activePanel: 'owner' | 'billing' }): void
}>()

const loading = ref(false)
const detailLoading = ref(false)
const submitting = ref(false)
const drawerVisible = ref(false)
const workOrders = ref<WorkOrder[]>([])
const detail = ref<WorkOrderDetail | null>(null)

const statusMap: Record<string, string> = {
  CREATED: '待受理',
  ACCEPTED: '已受理',
  ASSIGNED: '已派单',
  PROCESSING: '处理中',
  COMPLETED: '已完成',
  CLOSED: '已归档',
}

const priorityMap: Record<string, string> = {
  LOW: '低',
  MEDIUM: '中',
  HIGH: '高',
  URGENT: '紧急',
}

const typeMap: Record<string, string> = {
  REPAIR: '报修',
  COMPLAINT: '投诉',
  SUGGESTION: '建议',
}

const updateForm = reactive({
  status: 'PROCESSING' as WorkOrderStatus,
  assigneeName: '李管家',
  feedback: '',
  attachmentsText: '',
})

const pendingCount = computed(() => workOrders.value.filter((item) => item.status !== 'COMPLETED' && item.status !== 'CLOSED').length)
const urgentCount = computed(() => workOrders.value.filter((item) => item.priority === 'HIGH' || item.priority === 'URGENT').length)

function formatDate(value?: string) {
  if (!value) return '待更新'
  return value.replace('T', ' ').slice(0, 16)
}

function resetUpdateForm() {
  updateForm.status = 'PROCESSING'
  updateForm.assigneeName = '李管家'
  updateForm.feedback = ''
  updateForm.attachmentsText = ''
}

function attachmentLinesToArray() {
  return updateForm.attachmentsText
    .split('\n')
    .map((item) => item.trim())
    .filter(Boolean)
}

async function loadWorkOrders() {
  loading.value = true
  try {
    const { data } = await fetchStaffWorkOrders()
    workOrders.value = data.data
  } catch {
    ElMessage.error('工单列表加载失败，请刷新后重试')
  } finally {
    loading.value = false
  }
}

async function openDetail(row: WorkOrder) {
  drawerVisible.value = true
  detailLoading.value = true
  resetUpdateForm()
  try {
    const { data } = await fetchStaffWorkOrderDetail(row.id)
    detail.value = data.data
    updateForm.status = data.data.workOrder.status === 'CREATED' ? 'ACCEPTED' : data.data.workOrder.status
    updateForm.assigneeName = data.data.workOrder.assigneeName || '李管家'
  } catch {
    detail.value = null
    ElMessage.error('工单详情加载失败')
  } finally {
    detailLoading.value = false
  }
}

async function submitUpdate() {
  if (!detail.value) return

  submitting.value = true
  try {
    await updateStaffWorkOrderStatus(detail.value.workOrder.id, {
      status: updateForm.status,
      assigneeName: updateForm.assigneeName || undefined,
      feedback: updateForm.feedback || undefined,
      attachments: attachmentLinesToArray(),
    })
    ElMessage.success('工单状态更新成功')
    await loadWorkOrders()
    await openDetail(detail.value.workOrder)
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '工单状态更新失败')
  } finally {
    submitting.value = false
  }
}

function openResidentBilling(activePanel: 'owner' | 'billing') {
  if (!detail.value?.workOrder.propertyCode) {
    return
  }

  emit('open-resident-billing', {
    propertyCode: detail.value.workOrder.propertyCode,
    activePanel,
  })
}

onMounted(() => {
  loadWorkOrders()
})
</script>

<template>
  <section class="grid-two work-order-grid">
    <article class="panel highlight">
      <div class="summary-stack">
        <div class="summary-card">
          <span>待办工单</span>
          <strong>{{ pendingCount }}</strong>
        </div>
        <div class="summary-card">
          <span>重点工单</span>
          <strong>{{ urgentCount }}</strong>
        </div>
      </div>
    </article>

    <article class="panel">
      <h3>处理提醒</h3>
      <ul class="reminder-list">
        <li>新工单优先完成受理和派单，避免首响超时。</li>
        <li>处理完成后请补充处理反馈说明和现场附件。</li>
        <li>已完成工单将进入业主评价和归档流程。</li>
      </ul>
    </article>
  </section>

  <article class="panel">
    <div class="panel-head">
      <div>
        <h3>工单受理与处理</h3>
        <p class="panel-tip">支持查看详情、更新状态，并快速跳转查看户主与缴费信息。</p>
      </div>
      <el-button plain @click="loadWorkOrders">刷新</el-button>
    </div>

    <el-table v-loading="loading" :data="workOrders">
      <el-table-column prop="orderNo" label="工单号" min-width="150" />
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          {{ typeMap[row.type] ?? row.type }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          {{ statusMap[row.status] ?? row.status }}
        </template>
      </el-table-column>
      <el-table-column label="优先级" width="90">
        <template #default="{ row }">
          {{ priorityMap[row.priority] ?? row.priority }}
        </template>
      </el-table-column>
      <el-table-column prop="assigneeName" label="处理人" width="110" />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" plain @click="openDetail(row)">处理</el-button>
        </template>
      </el-table-column>
    </el-table>
  </article>

  <el-drawer v-model="drawerVisible" title="工单处理" size="48%">
    <div v-if="detailLoading" class="drawer-empty">加载中...</div>
    <div v-else-if="detail" class="drawer-layout">
      <div class="drawer-block">
        <div class="drawer-title-row">
          <div>
            <h4>{{ detail.workOrder.title }}</h4>
            <p class="drawer-desc">{{ detail.workOrder.description }}</p>
          </div>
          <div class="drawer-actions">
            <el-button plain @click="openResidentBilling('owner')">查看户主信息</el-button>
            <el-button plain type="success" @click="openResidentBilling('billing')">查看缴费信息</el-button>
          </div>
        </div>
        <div class="drawer-meta">
          <span>房屋：{{ detail.workOrder.propertyCode }}</span>
          <span>当前状态：{{ statusMap[detail.workOrder.status] ?? detail.workOrder.status }}</span>
          <span>报修人：{{ detail.workOrder.reporterName }}</span>
          <span>联系电话：{{ detail.workOrder.contactPhone || '未填写' }}</span>
        </div>
      </div>

      <div class="drawer-block">
        <h4>更新状态</h4>
        <el-form label-position="top">
          <div class="form-grid">
            <el-form-item label="目标状态">
              <el-select v-model="updateForm.status" style="width: 100%">
                <el-option label="已受理" value="ACCEPTED" />
                <el-option label="已派单" value="ASSIGNED" />
                <el-option label="处理中" value="PROCESSING" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已归档" value="CLOSED" />
              </el-select>
            </el-form-item>
            <el-form-item label="处理人">
              <el-input v-model="updateForm.assigneeName" />
            </el-form-item>
          </div>
          <el-form-item label="处理反馈">
            <el-input v-model="updateForm.feedback" type="textarea" :rows="4" />
          </el-form-item>
          <el-form-item label="附件地址（每行一个，可选）">
            <el-input v-model="updateForm.attachmentsText" type="textarea" :rows="3" />
          </el-form-item>
          <el-button type="primary" :loading="submitting" @click="submitUpdate">提交更新</el-button>
        </el-form>
      </div>

      <div class="drawer-block">
        <h4>附件</h4>
        <div v-if="detail.attachments.length" class="record-stack">
          <div v-for="item in detail.attachments" :key="`${item.fileUrl}-${item.fileName}`" class="record-card">
            <strong>{{ item.fileName }}</strong>
            <span>{{ item.uploaderName }} / {{ item.uploaderRole }}</span>
            <a :href="item.fileUrl" target="_blank" rel="noreferrer">查看附件</a>
          </div>
        </div>
        <div v-else class="drawer-empty">暂无附件</div>
      </div>

      <div class="drawer-block">
        <h4>流转日志</h4>
        <div v-if="detail.logs.length" class="record-stack">
          <div v-for="item in detail.logs" :key="item.id" class="record-card">
            <strong>{{ item.operatorName }} / {{ item.operatorRole }}</strong>
            <span>{{ formatDate(item.createdAt) }}</span>
            <span>{{ item.statusBefore || 'INIT' }} -> {{ item.statusAfter || 'INIT' }}</span>
            <p>{{ item.remark || '无备注' }}</p>
          </div>
        </div>
        <div v-else class="drawer-empty">暂无流转日志</div>
      </div>
    </div>
    <div v-else class="drawer-empty">暂无详情数据</div>
  </el-drawer>
</template>

<style scoped>
.work-order-grid {
  margin-bottom: 18px;
}

.summary-stack {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.summary-card {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.86);
}

.summary-card strong {
  display: block;
  margin-top: 10px;
  font-size: 28px;
}

.panel-tip {
  margin: 4px 0 0;
  color: #61746b;
}

.drawer-layout {
  display: grid;
  gap: 18px;
}

.drawer-block {
  padding: 18px;
  border-radius: 18px;
  background: #f4f7f1;
}

.drawer-block h4,
.drawer-block p {
  margin: 0 0 12px;
}

.drawer-title-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.drawer-desc {
  color: #61746b;
}

.drawer-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.drawer-meta {
  display: grid;
  gap: 8px;
  color: #61746b;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.record-stack {
  display: grid;
  gap: 12px;
}

.record-card {
  display: grid;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 16px;
  background: white;
}

.record-card a {
  color: #2563eb;
  text-decoration: none;
}

.drawer-empty {
  color: #61746b;
}

@media (max-width: 980px) {
  .summary-stack,
  .form-grid {
    grid-template-columns: 1fr;
  }

  .drawer-title-row {
    flex-direction: column;
  }
}
</style>
