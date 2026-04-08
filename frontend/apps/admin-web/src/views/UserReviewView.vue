<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  approveAdminUserRegistration,
  fetchAdminUserRegistrations,
  rejectAdminUserRegistration,
  type UserApprovalStatus,
  type UserRegistrationSummary,
} from '@smart-community/api-client'

type FilterKey = 'pending' | 'approved' | 'rejected' | 'all'

const loading = ref(false)
const actionLoadingId = ref<number | null>(null)
const activeFilter = ref<FilterKey>('pending')
const registrations = ref<UserRegistrationSummary[]>([])

const filteredRegistrations = computed(() => {
  if (activeFilter.value === 'all') {
    return registrations.value
  }
  return registrations.value.filter((item) => item.approvalStatus.toLowerCase() === activeFilter.value)
})

const stats = computed(() => {
  return {
    pending: registrations.value.filter((item) => item.approvalStatus === 'PENDING').length,
    approved: registrations.value.filter((item) => item.approvalStatus === 'APPROVED').length,
    rejected: registrations.value.filter((item) => item.approvalStatus === 'REJECTED').length,
    all: registrations.value.length,
  }
})

async function loadRegistrations() {
  loading.value = true
  try {
    const { data } = await fetchAdminUserRegistrations()
    registrations.value = data.data
  } catch (error) {
    ElMessage.error('加载注册申请失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

function roleLabel(role: UserRegistrationSummary['role']) {
  if (role === 'OWNER') return '业主'
  if (role === 'STAFF') return '员工'
  return '管理员'
}

function statusLabel(status: UserApprovalStatus) {
  if (status === 'APPROVED') return '已通过'
  if (status === 'REJECTED') return '已驳回'
  return '待审核'
}

function statusTagType(status: UserApprovalStatus) {
  if (status === 'APPROVED') return 'success'
  if (status === 'REJECTED') return 'danger'
  return 'warning'
}

function applicantExtra(item: UserRegistrationSummary) {
  if (item.role === 'OWNER') {
    return item.linkedPropertyCode ? `房屋编码：${item.linkedPropertyCode}` : '未填写房屋编码'
  }
  return item.department ? `所属部门：${item.department}` : '未填写所属部门'
}

async function handleApprove(item: UserRegistrationSummary) {
  actionLoadingId.value = item.id
  try {
    await approveAdminUserRegistration(item.id, {
      remark: '管理员审核通过',
    })
    ElMessage.success(`已通过 ${item.displayName} 的注册申请`)
    await loadRegistrations()
  } catch (error) {
    ElMessage.error('审核通过失败，请稍后重试')
  } finally {
    actionLoadingId.value = null
  }
}

async function handleReject(item: UserRegistrationSummary) {
  try {
    const result = await ElMessageBox.prompt('可填写驳回原因，用户登录时会看到该结果。', '驳回注册申请', {
      confirmButtonText: '确认驳回',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：房屋编码不匹配，请补充正确信息',
    })

    actionLoadingId.value = item.id
    await rejectAdminUserRegistration(item.id, {
      remark: result.value || '管理员驳回注册申请',
    })
    ElMessage.success(`已驳回 ${item.displayName} 的注册申请`)
    await loadRegistrations()
  } catch (error) {
    const message = (error as { message?: string }).message
    if (message === 'cancel' || message === 'close') {
      return
    }
    ElMessage.error('驳回失败，请稍后重试')
  } finally {
    actionLoadingId.value = null
  }
}

onMounted(() => {
  loadRegistrations()
})
</script>

<template>
  <section class="review-page">
    <div class="grid-cards review-stats">
      <article class="stat-card warm">
        <span>待审核申请</span>
        <strong>{{ stats.pending }}</strong>
        <p>新注册的业主和员工账号会先进入待审核列表。</p>
      </article>
      <article class="stat-card">
        <span>已通过</span>
        <strong>{{ stats.approved }}</strong>
        <p>审核通过后，用户即可使用注册账号登录对应端口。</p>
      </article>
      <article class="stat-card">
        <span>已驳回</span>
        <strong>{{ stats.rejected }}</strong>
        <p>驳回后用户会在登录时看到审核结果与驳回提示。</p>
      </article>
      <article class="stat-card cool">
        <span>全部申请</span>
        <strong>{{ stats.all }}</strong>
        <p>支持查看业主申请与员工申请的全部审核记录。</p>
      </article>
    </div>

    <section class="panel">
      <div class="panel-head">
        <div>
          <p class="eyebrow">Registration Review</p>
          <h3>注册审核中心</h3>
        </div>
        <div class="filter-row">
          <el-radio-group v-model="activeFilter" size="small">
            <el-radio-button label="pending">待审核</el-radio-button>
            <el-radio-button label="approved">已通过</el-radio-button>
            <el-radio-button label="rejected">已驳回</el-radio-button>
            <el-radio-button label="all">全部</el-radio-button>
          </el-radio-group>
          <el-button plain @click="loadRegistrations">刷新</el-button>
        </div>
      </div>

      <el-table :data="filteredRegistrations" v-loading="loading" empty-text="暂无注册申请">
        <el-table-column label="申请人" min-width="220">
          <template #default="{ row }">
            <div class="applicant-cell">
              <strong>{{ row.displayName }}</strong>
              <span>{{ row.username }}</span>
              <small>{{ applicantExtra(row) }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" prop="phone" min-width="140" />
        <el-table-column label="角色" min-width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ roleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核状态" min-width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.approvalStatus)">{{ statusLabel(row.approvalStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" min-width="180">
          <template #default="{ row }">
            {{ row.createdAt ? row.createdAt.replace('T', ' ') : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="审核信息" min-width="220">
          <template #default="{ row }">
            <div class="review-meta">
              <span>{{ row.reviewedBy || '待审核' }}</span>
              <small>{{ row.approvalRemark || '暂无审核备注' }}</small>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="action-row">
              <el-button
                type="success"
                size="small"
                :loading="actionLoadingId === row.id"
                :disabled="row.approvalStatus === 'APPROVED'"
                @click="handleApprove(row)"
              >
                通过
              </el-button>
              <el-button
                type="danger"
                plain
                size="small"
                :loading="actionLoadingId === row.id"
                :disabled="row.approvalStatus === 'REJECTED'"
                @click="handleReject(row)"
              >
                驳回
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </section>
</template>

<style scoped>
.review-page {
  display: grid;
  gap: 18px;
}

.review-stats {
  margin-bottom: 0;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.applicant-cell,
.review-meta {
  display: grid;
  gap: 4px;
}

.applicant-cell span,
.review-meta span {
  color: #4f647c;
}

.applicant-cell small,
.review-meta small {
  color: #71859c;
}

.action-row {
  display: flex;
  gap: 8px;
}
</style>
