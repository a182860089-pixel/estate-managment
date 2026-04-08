const api = require('./api.js')

const CURRENT_NOTICE_KEY = 'smart-community-current-notice'

const billCategoryMap = {
  PROPERTY_FEE: '物业费',
  PARKING_FEE: '停车费',
  WATER_FEE: '水费',
  ELECTRICITY_FEE: '电费',
}

const billStatusMap = {
  UNPAID: '待缴',
  OVERDUE: '已逾期',
  PAID: '已支付',
  REFUNDED: '已退款',
}

const workOrderStatusMap = {
  CREATED: '待受理',
  ACCEPTED: '已受理',
  ASSIGNED: '已派单',
  PROCESSING: '处理中',
  COMPLETED: '已完成',
  CLOSED: '已归档',
}

const workOrderTypeMap = {
  REPAIR: '报修',
  COMPLAINT: '投诉',
  SUGGESTION: '建议',
}

const workOrderPriorityMap = {
  HIGH: '紧急',
  URGENT: '特急',
  MEDIUM: '普通',
  LOW: '低优先',
}

const workOrderActionMap = {
  CREATED: '提交工单',
  STATUS_UPDATED: '状态更新',
  REVIEWED: '业主评价',
}

const roleLabelMap = {
  OWNER: '业主',
  STAFF: '员工',
  ADMIN: '管理员',
}

const paymentStatusMap = {
  CREATED: '待支付',
  SUCCESS: '支付成功',
  REFUNDED: '已退款',
  FAILED: '支付失败',
}

function cloneWith(source, additions) {
  return Object.assign({}, source || {}, additions || {})
}

function formatMoney(value) {
  return Number(value || 0).toFixed(2)
}

function formatDate(value) {
  if (!value) {
    return '待更新'
  }

  return String(value).replace('T', ' ').slice(0, 16)
}

function formatShortDate(value) {
  if (!value) {
    return '待更新'
  }

  return String(value).slice(0, 10).replace(/-/g, '/')
}

function formatNoticeList(notices) {
  return (notices || []).map((item) => {
    return cloneWith(item, {
      publishAtText: formatDate(item.publishAt),
      expireAtText: formatDate(item.expireAt),
      excerpt: item.content ? item.content.slice(0, 56) : '',
      pinnedLabel: item.pinned ? '置顶' : '',
    })
  })
}

function formatBills(bills) {
  return (bills || []).map((item) => {
    return cloneWith(item, {
      categoryLabel: billCategoryMap[item.category] || item.category || '物业账单',
      statusLabel: billStatusMap[item.status] || item.status || '处理中',
      amountText: formatMoney(item.amount),
      dueDateText: formatShortDate(item.dueDate),
      paidAtText: formatDate(item.paidAt),
      canPay: item.status !== 'PAID' && item.status !== 'REFUNDED',
      statusClass:
        item.status === 'PAID'
          ? 'is-paid'
          : item.status === 'OVERDUE'
            ? 'is-overdue'
            : item.status === 'REFUNDED'
              ? 'is-refunded'
              : 'is-unpaid',
      paymentChannelLabel:
        item.paymentChannel === 'WECHAT'
          ? '微信'
          : item.paymentChannel === 'ALIPAY'
            ? '支付宝'
            : '未支付',
    })
  })
}

function formatPaymentRecords(records) {
  return (records || []).map((item) => {
    return cloneWith(item, {
      categoryLabel: billCategoryMap[item.category] || item.category || '缴费记录',
      amountText: formatMoney(item.amount),
      createdAtText: formatDate(item.createdAt),
      paymentChannelLabel:
        item.channel === 'WECHAT'
          ? '微信'
          : item.channel === 'ALIPAY'
            ? '支付宝'
            : item.channel || '未知',
      statusLabel: paymentStatusMap[item.status] || item.status || '已处理',
    })
  })
}

function formatWorkOrderCore(item) {
  const canReview =
    (item.status === 'COMPLETED' || item.status === 'CLOSED') && !item.satisfactionScore

  return cloneWith(item, {
    typeLabel: workOrderTypeMap[item.type] || item.type || '工单',
    statusLabel: workOrderStatusMap[item.status] || item.status || '处理中',
    priorityLabel: workOrderPriorityMap[item.priority] || item.priority || '普通',
    createdAtText: formatDate(item.createdAt),
    updatedAtText: formatDate(item.updatedAt),
    acceptedAtText: formatDate(item.acceptedAt),
    completedAtText: formatDate(item.completedAt),
    satisfactionLabel: item.satisfactionScore ? `${item.satisfactionScore}星` : '待评价',
    canReview: canReview,
    hasFeedback: !!item.feedback,
    attachmentCount: item.attachments ? String(item.attachments).split(',').filter(Boolean).length : 0,
    statusClass:
      item.status === 'COMPLETED'
        ? 'is-completed'
        : item.status === 'CLOSED'
          ? 'is-closed'
          : item.status === 'PROCESSING'
            ? 'is-processing'
            : 'is-pending',
    typeClass:
      item.type === 'COMPLAINT'
        ? 'type-complaint'
        : item.type === 'SUGGESTION'
          ? 'type-suggestion'
          : 'type-repair',
  })
}

function formatWorkOrders(workOrders) {
  return (workOrders || []).map((item) => {
    return formatWorkOrderCore(item)
  })
}

function formatAttachmentList(attachments) {
  return (attachments || []).map((item, index) => {
    const fileUrl = item.fileUrl || ''
    const slashIndex = fileUrl.lastIndexOf('/')
    const fallbackName = slashIndex >= 0 ? fileUrl.slice(slashIndex + 1) : fileUrl

    return cloneWith(item, {
      key: item.id || `${index}-${fallbackName}`,
      fileName: item.fileName || fallbackName || '附件文件',
      createdAtText: formatDate(item.createdAt),
      uploaderRoleLabel: roleLabelMap[item.uploaderRole] || item.uploaderRole || '上传人',
    })
  })
}

function formatWorkOrderLogs(logs) {
  return (logs || []).map((item, index) => {
    const beforeLabel = item.statusBefore ? (workOrderStatusMap[item.statusBefore] || item.statusBefore) : ''
    const afterLabel = item.statusAfter ? (workOrderStatusMap[item.statusAfter] || item.statusAfter) : ''
    let transitionText = ''

    if (beforeLabel && afterLabel) {
      transitionText = `${beforeLabel} → ${afterLabel}`
    } else if (afterLabel) {
      transitionText = afterLabel
    }

    return cloneWith(item, {
      key: item.id || `${index}-${item.action || 'log'}`,
      actionLabel: workOrderActionMap[item.action] || item.action || '工单处理',
      operatorRoleLabel: roleLabelMap[item.operatorRole] || item.operatorRole || '处理人',
      createdAtText: formatDate(item.createdAt),
      transitionText: transitionText,
      remarkText: item.remark || '已更新工单状态',
    })
  })
}

function formatWorkOrderDetail(payload) {
  const workOrder = payload && payload.workOrder ? formatWorkOrderCore(payload.workOrder) : null
  return {
    workOrder: workOrder,
    attachments: formatAttachmentList(payload && payload.attachments),
    logs: formatWorkOrderLogs(payload && payload.logs),
  }
}

function countActiveWorkOrders(workOrders) {
  return (workOrders || []).filter((item) => item.status !== 'COMPLETED' && item.status !== 'CLOSED').length
}

function formatOwnerHomePayload(payload) {
  const property = payload.property || null
  const latestNotices = formatNoticeList(payload.latestNotices || payload.notices || [])
  const recentWorkOrders = formatWorkOrders(payload.recentWorkOrders || [])

  return {
    property: property,
    residents: payload.residents || [],
    latestNotices: latestNotices,
    notices: latestNotices,
    recentWorkOrders: recentWorkOrders,
    unpaidBillCount: Number(payload.unpaidBillCount || 0),
    unpaidAmount: Number(payload.unpaidAmount || 0),
    unpaidAmountText: formatMoney(payload.unpaidAmount),
    pendingWorkOrderCount: Number(payload.pendingWorkOrderCount || countActiveWorkOrders(recentWorkOrders)),
  }
}

async function loadOwnerHome() {
  const res = await api.request({
    url: '/owner/home',
  })

  return formatOwnerHomePayload(res.data || {})
}

async function loadOwnerBills() {
  const res = await api.request({
    url: '/owner/bills',
  })

  const bills = formatBills(res.data || [])
  const unpaidBills = bills.filter((item) => item.canPay)
  const paidBills = bills.filter((item) => !item.canPay)

  return {
    bills: bills,
    unpaidBills: unpaidBills,
    paidBills: paidBills,
    unpaidCount: unpaidBills.length,
    paidCount: paidBills.length,
    unpaidAmountText: formatMoney(
      unpaidBills.reduce((sum, item) => sum + Number(item.amount || 0), 0)
    ),
    paidAmountText: formatMoney(
      paidBills.reduce((sum, item) => sum + Number(item.amount || 0), 0)
    ),
  }
}

async function loadOwnerPaymentRecords() {
  const res = await api.request({
    url: '/owner/payment-records',
  })

  const records = formatPaymentRecords(res.data || [])
  return {
    records: records,
    paidCount: records.length,
    paidAmountText: formatMoney(
      records.reduce((sum, item) => sum + Number(item.amount || 0), 0)
    ),
  }
}

async function loadOwnerWorkOrders() {
  const res = await api.request({
    url: '/owner/work-orders',
  })

  const workOrders = formatWorkOrders(res.data || [])
  return {
    workOrders: workOrders,
    activeCount: countActiveWorkOrders(workOrders),
    completedCount: workOrders.filter((item) => item.status === 'COMPLETED' || item.status === 'CLOSED').length,
    pendingReviewCount: workOrders.filter((item) => item.canReview).length,
  }
}

async function loadOwnerWorkOrderDetail(id) {
  const res = await api.request({
    url: `/owner/work-orders/${id}`,
  })

  return formatWorkOrderDetail(res.data || {})
}

async function reviewOwnerWorkOrder(id, satisfactionScore, feedback) {
  return api.request({
    url: `/owner/work-orders/${id}/review`,
    method: 'POST',
    data: {
      satisfactionScore: satisfactionScore,
      feedback: feedback,
    },
  })
}

async function loadNoticeDetail(id) {
  const res = await api.request({
    url: `/common/notices/${id}`,
  })

  return cloneWith(res.data || {}, {
    publishAtText: formatDate(res.data && res.data.publishAt),
    expireAtText: formatDate(res.data && res.data.expireAt),
  })
}

async function markNoticeRead(id) {
  return api.request({
    url: `/common/notices/${id}/read`,
    method: 'POST',
  })
}

function saveCurrentNotice(notice) {
  wx.setStorageSync(CURRENT_NOTICE_KEY, notice)
}

function getCurrentNotice() {
  return wx.getStorageSync(CURRENT_NOTICE_KEY) || null
}

function clearCurrentNotice() {
  wx.removeStorageSync(CURRENT_NOTICE_KEY)
}

module.exports = {
  CURRENT_NOTICE_KEY: CURRENT_NOTICE_KEY,
  formatDate: formatDate,
  formatShortDate: formatShortDate,
  formatMoney: formatMoney,
  formatBills: formatBills,
  formatPaymentRecords: formatPaymentRecords,
  formatWorkOrders: formatWorkOrders,
  formatWorkOrderDetail: formatWorkOrderDetail,
  countActiveWorkOrders: countActiveWorkOrders,
  loadOwnerHome: loadOwnerHome,
  loadOwnerBills: loadOwnerBills,
  loadOwnerPaymentRecords: loadOwnerPaymentRecords,
  loadOwnerWorkOrders: loadOwnerWorkOrders,
  loadOwnerWorkOrderDetail: loadOwnerWorkOrderDetail,
  reviewOwnerWorkOrder: reviewOwnerWorkOrder,
  loadNoticeDetail: loadNoticeDetail,
  markNoticeRead: markNoticeRead,
  saveCurrentNotice: saveCurrentNotice,
  getCurrentNotice: getCurrentNotice,
  clearCurrentNotice: clearCurrentNotice,
}
