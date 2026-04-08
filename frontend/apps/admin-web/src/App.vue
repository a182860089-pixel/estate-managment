<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ADMIN_TOKEN_STORAGE_KEY,
  AUTH_FAILURE_EVENT,
  clearStoredToken,
  getStoredToken,
  login,
  saveStoredToken,
  setTokenStorageKey,
} from '@smart-community/api-client'
import DashboardView from './views/DashboardView.vue'
import PropertyView from './views/PropertyView.vue'
import BillingView from './views/BillingView.vue'
import NoticeView from './views/NoticeView.vue'
import AdminWorkOrderView from './views/AdminWorkOrderView.vue'
import UserReviewView from './views/UserReviewView.vue'

type SectionKey = 'dashboard' | 'property' | 'billing' | 'workorders' | 'notice' | 'registrations'

setTokenStorageKey(ADMIN_TOKEN_STORAGE_KEY)

const token = ref(getStoredToken())
const loading = ref(false)
const activeMenu = ref<SectionKey>('dashboard')
const form = ref({
  username: 'admin',
  password: 'admin123',
})

const localhostEntry = 'http://localhost:5173'
const openedFromLoopbackIp = typeof window !== 'undefined' && window.location.hostname === '127.0.0.1'

const menus: { key: SectionKey; label: string }[] = [
  { key: 'dashboard', label: '运营看板' },
  { key: 'property', label: '房产住户' },
  { key: 'billing', label: '收费账单' },
  { key: 'workorders', label: '工单总览' },
  { key: 'registrations', label: '注册审核' },
  { key: 'notice', label: '公告发布' },
]

const currentView = computed(() => {
  if (activeMenu.value === 'property') return PropertyView
  if (activeMenu.value === 'billing') return BillingView
  if (activeMenu.value === 'workorders') return AdminWorkOrderView
  if (activeMenu.value === 'registrations') return UserReviewView
  if (activeMenu.value === 'notice') return NoticeView
  return DashboardView
})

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
    return `无法连接后端，请确认后端已启动，并使用 ${localhostEntry} 打开管理后台。`
  }

  return '登录失败，请稍后重试。演示账号：admin / admin123'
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

onMounted(() => {
  localStorage.removeItem('smart-community-token')
  window.addEventListener(AUTH_FAILURE_EVENT, handleAuthFailure as EventListener)
})

onBeforeUnmount(() => {
  window.removeEventListener(AUTH_FAILURE_EVENT, handleAuthFailure as EventListener)
})
</script>

<template>
  <div v-if="!token" class="admin-login">
    <div class="login-panel">
      <p class="eyebrow">Smart Community</p>
      <h1>智慧社区物业管理后台</h1>
      <p class="subtitle">用于房产住户管理、收费账单、工单协同、公告发布和经营分析展示。</p>

      <div v-if="openedFromLoopbackIp" class="entry-tip">
        <strong>开发入口提示</strong>
        <p>当前页面使用 127.0.0.1 打开，请改用 {{ localhostEntry }}，否则浏览器可能拦截登录请求。</p>
        <el-button type="warning" plain @click="switchToLocalhost">切换到 localhost</el-button>
      </div>

      <el-form label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" show-password type="password" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="handleLogin">
          登录后台
        </el-button>
      </el-form>
      <p class="hint">演示账号：admin / admin123</p>
    </div>
  </div>

  <div v-else class="admin-shell">
    <aside class="sidebar">
      <div class="brand">
        <p>智慧社区</p>
        <strong>管理员中台</strong>
      </div>
      <button
        v-for="menu in menus"
        :key="menu.key"
        class="menu-button"
        :class="{ active: activeMenu === menu.key }"
        @click="activeMenu = menu.key"
      >
        {{ menu.label }}
      </button>
      <button class="menu-button ghost" @click="logout">退出登录</button>
    </aside>

    <main class="content">
      <header class="content-header">
        <div>
          <p class="eyebrow">物业运营数字化</p>
          <h2>{{ menus.find((item) => item.key === activeMenu)?.label }}</h2>
        </div>
      </header>
      <component :is="currentView" />
    </main>
  </div>
</template>
