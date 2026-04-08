<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  createAdminNotice,
  fetchAdminNoticeReadRecords,
  fetchAdminNotices,
  type Notice,
  type NoticeReadRecord,
  type UserRole,
} from '@smart-community/api-client'

const notices = ref<Notice[]>([])
const readRecords = ref<NoticeReadRecord[]>([])
const drawerVisible = ref(false)
const drawerTitle = ref('阅读明细')
const submitting = ref(false)
const drawerLoading = ref(false)

const targetRoleMap: Record<UserRole, string> = {
  OWNER: '业主',
  STAFF: '员工',
  ADMIN: '管理员',
}

const draft = reactive({
  title: '',
  content: '',
  targetRole: 'OWNER' as UserRole,
  expireAt: '',
  pinned: true,
  attachmentUrl: '',
})

function toLocalDateTimeInputValue(date: Date) {
  const pad = (value: number) => String(value).padStart(2, '0')
  return [
    date.getFullYear(),
    '-',
    pad(date.getMonth() + 1),
    '-',
    pad(date.getDate()),
    'T',
    pad(date.getHours()),
    ':',
    pad(date.getMinutes()),
  ].join('')
}

function toLocalDateTimePayload(value: string) {
  return `${value}:00`
}

function formatDate(value?: string) {
  if (!value) return '待发布'
  return value.replace('T', ' ').slice(0, 16)
}

async function loadNotices() {
  const { data } = await fetchAdminNotices()
  notices.value = data.data
}

async function publishDraft() {
  if (!draft.title || !draft.content || !draft.expireAt) {
    ElMessage.warning('请先填写完整的公告内容')
    return
  }

  submitting.value = true
  try {
    await createAdminNotice({
      title: draft.title,
      content: draft.content,
      targetRole: draft.targetRole,
      expireAt: toLocalDateTimePayload(draft.expireAt),
      pinned: draft.pinned,
      attachmentUrl: draft.attachmentUrl || undefined,
    })
    ElMessage.success('公告发布成功')
    draft.title = ''
    draft.content = ''
    draft.attachmentUrl = ''
    draft.expireAt = toLocalDateTimeInputValue(new Date(Date.now() + 7 * 24 * 60 * 60 * 1000))
    await loadNotices()
  } catch (error) {
    const message = (error as { response?: { data?: { message?: string } } }).response?.data?.message
    ElMessage.error(message || '公告发布失败')
  } finally {
    submitting.value = false
  }
}

async function openReadRecords(notice: Notice) {
  drawerVisible.value = true
  drawerTitle.value = `${notice.title} - 阅读明细`
  drawerLoading.value = true
  try {
    const { data } = await fetchAdminNoticeReadRecords(notice.id)
    readRecords.value = data.data
  } catch {
    readRecords.value = []
    ElMessage.error('阅读明细加载失败')
  } finally {
    drawerLoading.value = false
  }
}

onMounted(async () => {
  draft.expireAt = toLocalDateTimeInputValue(new Date(Date.now() + 7 * 24 * 60 * 60 * 1000))
  try {
    await loadNotices()
  } catch {
    ElMessage.error('公告数据加载失败，请刷新后重试')
  }
})
</script>

<template>
  <section class="grid-two">
    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>公告发布</h3>
          <p class="panel-tip">支持按角色投放公告、设置置顶和有效期。</p>
        </div>
      </div>

      <el-form label-position="top">
        <el-form-item label="公告标题">
          <el-input v-model="draft.title" />
        </el-form-item>
        <el-form-item label="公告内容">
          <el-input v-model="draft.content" type="textarea" :rows="6" />
        </el-form-item>
        <div class="form-grid">
          <el-form-item label="目标角色">
            <el-select v-model="draft.targetRole" style="width: 100%">
              <el-option label="业主" value="OWNER" />
              <el-option label="员工" value="STAFF" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
          </el-form-item>
          <el-form-item label="有效截止时间">
            <el-input v-model="draft.expireAt" type="datetime-local" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="附件地址（可选）">
            <el-input v-model="draft.attachmentUrl" placeholder="https://..." />
          </el-form-item>
          <el-form-item label="置顶设置">
            <el-switch v-model="draft.pinned" active-text="置顶" inactive-text="普通" />
          </el-form-item>
        </div>
        <el-button type="primary" :loading="submitting" @click="publishDraft">发布公告</el-button>
      </el-form>
    </article>

    <article class="panel">
      <div class="panel-head">
        <div>
          <h3>公告列表</h3>
          <p class="panel-tip">查看目标角色、发布时效、阅读量和已读明细。</p>
        </div>
      </div>

      <div class="notice-list">
        <section v-for="notice in notices" :key="notice.id" class="notice-item">
          <div class="notice-top">
            <div>
              <strong>{{ notice.title }}</strong>
              <p>{{ notice.content }}</p>
            </div>
            <el-tag :type="notice.pinned ? 'danger' : 'info'">{{ notice.pinned ? '置顶' : '普通' }}</el-tag>
          </div>
          <div class="notice-meta">
            <span>角色：{{ targetRoleMap[notice.targetRole] ?? notice.targetRole }}</span>
            <span>发布时间：{{ formatDate(notice.publishAt) }}</span>
            <span>有效期：{{ formatDate(notice.expireAt) }}</span>
          </div>
          <div class="notice-meta">
            <span>阅读量：{{ notice.readCount }}</span>
            <span v-if="notice.attachmentUrl">附件：{{ notice.attachmentUrl }}</span>
          </div>
          <div class="notice-actions">
            <el-button type="primary" plain size="small" @click="openReadRecords(notice)">查看阅读明细</el-button>
          </div>
        </section>
      </div>
    </article>
  </section>

  <el-drawer v-model="drawerVisible" :title="drawerTitle" size="40%">
    <div v-if="drawerLoading" class="drawer-empty">加载中...</div>
    <div v-else-if="readRecords.length" class="record-stack">
      <div v-for="item in readRecords" :key="item.id" class="record-card">
        <strong>{{ item.username }}</strong>
        <span>角色：{{ targetRoleMap[item.userRole] ?? item.userRole }}</span>
        <span>阅读时间：{{ formatDate(item.readAt) }}</span>
      </div>
    </div>
    <div v-else class="drawer-empty">暂无已读记录</div>
  </el-drawer>
</template>

<style scoped>
.panel-tip {
  margin: 4px 0 0;
  color: #5f6f82;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.notice-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.notice-top p {
  margin: 8px 0 0;
  color: #5f6f82;
  line-height: 1.7;
}

.notice-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin-top: 12px;
  color: #6a7b90;
}

.notice-actions {
  margin-top: 14px;
}

.record-stack {
  display: grid;
  gap: 12px;
}

.record-card {
  display: grid;
  gap: 6px;
  padding: 16px;
  border-radius: 16px;
  background: #f7f9fc;
}

.drawer-empty {
  color: #6a7b90;
}

@media (max-width: 1100px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
