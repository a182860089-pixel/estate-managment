<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchStaffInspections, type InspectionTask } from '@smart-community/api-client'

const inspections = ref<InspectionTask[]>([])

const todayTips = computed(() => {
  const nextTask = inspections.value.find((item) => item.status !== 'COMPLETED')
  return [
    nextTask ? `优先处理任务：${nextTask.taskName}` : '今日巡检任务已全部完成',
    '紧急工单需在 30 分钟内完成首次响应。',
    '完成后请补充现场图片与处理结果。',
  ]
})

onMounted(async () => {
  try {
    const { data } = await fetchStaffInspections()
    inspections.value = data.data
  } catch {
    ElMessage.error('巡检任务加载失败，请稍后重试')
  }
})
</script>

<template>
  <section class="grid-two">
    <article class="panel">
      <h3>巡检任务列表</h3>
      <el-table :data="inspections">
        <el-table-column prop="taskNo" label="任务号" min-width="140" />
        <el-table-column prop="taskName" label="任务名称" min-width="180" />
        <el-table-column prop="deviceName" label="设备" min-width="140" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="scheduledAt" label="计划时间" min-width="160" />
      </el-table>
    </article>
    <article class="panel highlight">
      <h3>今日提醒</h3>
      <ul class="reminder-list">
        <li v-for="tip in todayTips" :key="tip">{{ tip }}</li>
      </ul>
    </article>
  </section>
</template>
