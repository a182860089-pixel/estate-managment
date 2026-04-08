<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchAdminWorkOrderDetail, fetchAdminWorkOrders, type WorkOrder, type WorkOrderDetail } from '@smart-community/api-client'

const loading = ref(false)
const detailLoading = ref(false)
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

const typeMap: Record<string, string> = {
  REPAIR: '报修',
  COMPLAINT: '投诉',
  SUGGESTION: '建议',
}

const priorityMap: Record<string, string> = {
  LOW: '低',
  MEDIUM: '中',
  HIGH: '高',
  URGENT: '紧急',
}

const pendingCount = computed(() => workOrders.value.filter((item) => item.status !== 'COMPLETED' && item.status !== 'CLOSED').length)
const completedCount = computed(() => workOrders.value.filter((item) => item.status === 'COMPLETED' || item.status === 'CLOSED').length)

function formatDate(value?: string) {
  if (!value) return '待更新'
  return value.replace('T', ' ').slice(0, 16)
}

async function loadWorkOrders() {
  loading.value = true
  try {
    const { data } = await fetchAdminWorkOrders()
    workOrders.value = data.data
  } catch {
    ElMessage.error('工单数据加载失败，请刷新后重试')
  } finally {
    loading.value = false
  }
}

async function openDetail(row: WorkOrder) {
  drawerVisible.value = true
  detailLoading.value = true
  try {
    const { data } = await fetchAdminWorkOrderDetail(row.id)
    detail.value = data.data
  } catch {
    detail.value = null
    ElMessage.error('工单详情加载失败')
  } finally {
    detailLoading.value = false
  }
}

onMounted(() => {
  loadWorkOrders()
})
</script>

<template>
  <section class="grid-cards">
    <article class="stat-card warm">
      <span>工单总量</span>
      <strong>{{ workOrders.length }}</strong>
    </article>
    <article class="stat-card cool">
      <span>待处理</span>
      <strong>{{ pendingCount }}</strong>
    </article>
    <article class="stat-card">
      <span>已闭环</span>
      <strong>{{ completedCount }}</strong>
    </article>
    <article class="stat-card">
      <span>投诉与建议</span>
      <strong>{{ workOrders.filter((item) => item.type !== 'REPAIR').length }}</strong>
    </article>
  </section>

  <article class="panel">
    <div class="panel-head">
      <div>
        <h3>工单流程总览</h3>
        <p class="table-tip">支持查看受理状态、处理人、评价和流转日志。</p>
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
      <el-table-column prop="propertyCode" label="房屋" width="120" />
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
      <el-table-column label="满意度" width="100">
        <template #default="{ row }">
          {{ row.satisfactionScore ? `${row.satisfactionScore} 星` : '待评价' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" plain size="small" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
  </article>

  <el-drawer v-model="drawerVisible" title="工单详情" size="48%">
    <div v-if="detailLoading" class="drawer-empty">加载中...</div>
    <div v-else-if="detail" class="drawer-section">
      <div class="drawer-block">
        <h4>{{ detail.workOrder.title }}</h4>
        <p>{{ detail.workOrder.description }}</p>
        <div class="drawer-meta">
          <span>工单号：{{ detail.workOrder.orderNo }}</span>
          <span>状态：{{ statusMap[detail.workOrder.status] ?? detail.workOrder.status }}</span>
          <span>处理人：{{ detail.workOrder.assigneeName || '待分配' }}</span>
          <span>满意度：{{ detail.workOrder.satisfactionScore ? `${detail.workOrder.satisfactionScore} 星` : '待评价' }}</span>
        </div>
      </div>

      <div class="drawer-block">
        <h4>附件记录</h4>
        <div v-if="detail.attachments.length" class="record-stack">
          <div v-for="item in detail.attachments" :key="`${item.fileUrl}-${item.createdAt || item.fileName}`" class="record-card">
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
            <span>
              {{ item.statusBefore || 'INIT' }} -> {{ item.statusAfter || 'INIT' }}
            </span>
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
.table-tip {
  margin: 4px 0 0;
  color: #5f6f82;
}

.drawer-section {
  display: grid;
  gap: 20px;
}

.drawer-block {
  padding: 18px;
  border-radius: 18px;
  background: #f7f9fc;
}

.drawer-block h4,
.drawer-block p {
  margin: 0 0 12px;
}

.drawer-meta {
  display: grid;
  gap: 8px;
  color: #5f6f82;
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
  color: #6a7b90;
}
</style>
