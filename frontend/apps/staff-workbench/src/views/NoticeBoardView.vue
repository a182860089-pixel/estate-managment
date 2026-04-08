<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchCommonNotices, fetchCommonNoticeDetail, markCommonNoticeRead, type Notice } from '@smart-community/api-client'

const notices = ref<Notice[]>([])
const detail = ref<Notice | null>(null)
const drawerVisible = ref(false)
const loading = ref(false)

function formatDate(value?: string) {
  if (!value) return '待更新'
  return value.replace('T', ' ').slice(0, 16)
}

async function loadNotices() {
  loading.value = true
  try {
    const { data } = await fetchCommonNotices()
    notices.value = data.data
  } catch {
    ElMessage.error('公告加载失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

async function openNotice(notice: Notice) {
  drawerVisible.value = true
  try {
    const [{ data: detailData }] = await Promise.all([
      fetchCommonNoticeDetail(notice.id),
      markCommonNoticeRead(notice.id),
    ])
    detail.value = detailData.data
    await loadNotices()
  } catch {
    detail.value = null
    ElMessage.error('公告详情加载失败')
  }
}

onMounted(() => {
  loadNotices()
})
</script>

<template>
  <article class="panel">
    <div class="panel-head">
      <div>
        <h3>班组公告</h3>
        <p class="hint">支持查看员工公告详情和阅读情况同步。</p>
      </div>
      <el-button plain @click="loadNotices">刷新</el-button>
    </div>

    <div class="notice-stack" v-loading="loading">
      <section v-for="notice in notices" :key="notice.id" class="notice-card">
        <strong>{{ notice.title }}</strong>
        <p>{{ notice.content }}</p>
        <div class="notice-meta">
          <span>发布时间：{{ formatDate(notice.publishAt) }}</span>
          <span>阅读量：{{ notice.readCount }}</span>
        </div>
        <el-button type="primary" plain size="small" @click="openNotice(notice)">查看详情</el-button>
      </section>
    </div>
  </article>

  <el-drawer v-model="drawerVisible" title="公告详情" size="40%">
    <div v-if="detail" class="notice-detail">
      <h3>{{ detail.title }}</h3>
      <div class="notice-meta">
        <span>发布人：{{ detail.publisherName }}</span>
        <span>发布时间：{{ formatDate(detail.publishAt) }}</span>
        <span>有效期：{{ formatDate(detail.expireAt) }}</span>
      </div>
      <p>{{ detail.content }}</p>
      <a v-if="detail.attachmentUrl" :href="detail.attachmentUrl" target="_blank" rel="noreferrer">查看附件</a>
    </div>
    <div v-else class="hint">暂无公告详情</div>
  </el-drawer>
</template>

<style scoped>
.notice-card p {
  margin: 8px 0 12px;
  color: #61746b;
  line-height: 1.7;
}

.notice-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
  color: #61746b;
}

.notice-detail {
  display: grid;
  gap: 14px;
}

.notice-detail p {
  line-height: 1.8;
}

.notice-detail a {
  color: #2563eb;
  text-decoration: none;
}
</style>
