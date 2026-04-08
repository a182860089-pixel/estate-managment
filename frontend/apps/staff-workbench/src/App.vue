<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  AUTH_FAILURE_EVENT,
  STAFF_TOKEN_STORAGE_KEY,
  clearStoredToken,
  getStoredToken,
  login,
  registerStaff,
  saveStoredToken,
  setTokenStorageKey,
} from '@smart-community/api-client'
import WorkOrderView from './views/WorkOrderView.vue'
import InspectionView from './views/InspectionView.vue'
import NoticeBoardView from './views/NoticeBoardView.vue'
import ResidentBillingView from './views/ResidentBillingView.vue'

type ResidentBillingPanel = 'owner' | 'billing'
type SectionKey = 'workorders' | 'inspection' | 'notice' | 'residentBilling'

type ResidentBillingContext = {
  propertyCode?: string
  activePanel?: ResidentBillingPanel
  syncKey: number
}

setTokenStorageKey(STAFF_TOKEN_STORAGE_KEY)

const token = ref(getStoredToken())
const loading = ref(false)
const registerLoading = ref(false)
const registerDialogVisible = ref(false)
const activeMenu = ref<SectionKey>('workorders')
const residentBillingContext = ref<ResidentBillingContext>({
  activePanel: 'owner',
  syncKey: 0,
})
const form = ref({
  username: 'staff01',
  password: 'staff123',
})
const registerForm = ref({
  username: '',
  password: '',
  displayName: '',
  phone: '',
  department: '',
})

const localhostEntry = 'http://localhost:5174'
const openedFromLoopbackIp = typeof window !== 'undefined' && window.location.hostname === '127.0.0.1'

const menus: { key: SectionKey; label: string }[] = [
  { key: 'workorders', label: '工单中心' },
  { key: 'inspection', label: '巡检任务' },
  { key: 'notice', label: '公告提醒' },
  { key: 'residentBilling', label: '住户缴费查询' },
]

function getLoginErrorMessage(error: unknown) {
  const apiError = error as {
    code?: string
    response?: {
      data?: {
        message?: string
      }
    }
  }

  if (typeof apiError.response?.data?.message === 'string' && apiError.response.data.message.trim()) {
    return apiError.response.data.message
  }

  if (apiError.code === 'ERR_NETWORK') {
    if (openedFromLoopbackIp) {
      return `当前页面使用 127.0.0.1 打开，请改用 ${localhostEntry} 后重试。`
    }
    return `无法连接后端，请确认后端已启动，并使用 ${localhostEntry} 打开工作台。`
  }

  return '登录失败，请稍后重试。演示账号：staff01 / staff123'
}

async function handleLogin() {
  loading.value = true
  try {
    const { data } = await login(form.value)
    localStorage.removeItem('smart-community-token')
    saveStoredToken(data.data.accessToken)
    token.value = getStoredToken()
    ElMessage.success(`欢迎回来，${data.data.user.displayName}`)
  } catch (error) {
    ElMessage.error(getLoginErrorMessage(error))
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  registerLoading.value = true
  try {
    await registerStaff(registerForm.value)
    ElMessage.success('员工注册申请已提交，请等待管理员审核通过后登录')
    registerDialogVisible.value = false
    registerForm.value = {
      username: '',
      password: '',
      displayName: '',
      phone: '',
      department: '',
    }
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '注册申请提交失败，请稍后重试')
  } finally {
    registerLoading.value = false
  }
}

function switchToLocalhost() {
  window.location.href = localhostEntry
}

function logout() {
  clearStoredToken()
  token.value = ''
}

function handleAuthFailure(event: Event) {
  const detail = (event as CustomEvent<{ message?: string }>).detail
  token.value = ''
  ElMessage.warning(detail?.message || '登录状态已失效，请重新登录')
}

function handleOpenResidentBilling(payload: { propertyCode: string; activePanel: ResidentBillingPanel }) {
  residentBillingContext.value = {
    propertyCode: payload.propertyCode,
    activePanel: payload.activePanel,
    syncKey: Date.now(),
  }
  activeMenu.value = 'residentBilling'
}

onMounted(() => {
  localStorage.removeItem('smart-community-token')
  window.addEventListener(AUTH_FAILURE_EVENT, handleAuthFailure as EventListener)
})

onBeforeUnmount(() => {
  window.removeEventListener(AUTH_FAILURE_EVENT, handleAuthFailure as EventListener)
})
</script>

<template>
  <div v-if="!token" class="staff-login">
    <div class="login-card">
      <p class="eyebrow">Staff Workbench</p>
      <h1>物业员工工作台</h1>
      <p class="hint">支持工单处理、住户信息查询、缴费信息查看和公告提醒。</p>

      <div v-if="openedFromLoopbackIp" class="entry-tip">
        <strong>开发入口提示</strong>
        <p>当前页面使用 127.0.0.1 打开，请改用 {{ localhostEntry }}，否则浏览器可能拦截登录请求。</p>
        <el-button type="success" plain @click="switchToLocalhost">切换到 localhost</el-button>
      </div>

      <el-form label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" show-password type="password" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="handleLogin">
          登录工作台
        </el-button>
        <el-button plain size="large" @click="registerDialogVisible = true">
          提交员工注册申请
        </el-button>
      </el-form>
      <p class="hint">演示账号：staff01 / staff123</p>
    </div>

    <el-dialog v-model="registerDialogVisible" title="员工注册申请" width="480px">
      <el-form label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="registerForm.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="registerForm.displayName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="registerForm.phone" />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="registerForm.department" placeholder="如：客户服务部 / 工程维修部" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="registerLoading" @click="handleRegister">提交申请</el-button>
      </template>
    </el-dialog>
  </div>

  <div v-else class="staff-shell">
    <header class="staff-header">
      <div>
        <p class="eyebrow">现场协同处理</p>
        <h2>员工工作台</h2>
      </div>
      <div class="header-actions">
        <el-segmented
          v-model="activeMenu"
          :options="menus.map((item) => ({ label: item.label, value: item.key }))"
        />
        <el-button plain @click="logout">退出登录</el-button>
      </div>
    </header>

    <WorkOrderView
      v-if="activeMenu === 'workorders'"
      @open-resident-billing="handleOpenResidentBilling"
    />
    <InspectionView v-else-if="activeMenu === 'inspection'" />
    <NoticeBoardView v-else-if="activeMenu === 'notice'" />
    <ResidentBillingView
      v-else
      :context="residentBillingContext"
    />
  </div>
</template>

<style scoped>
.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

@media (max-width: 980px) {
  .header-actions {
    width: 100%;
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
