const api = require('../../utils/api.js')
const ownerHome = require('../../utils/owner-home.js')

const ui = {
  summaryTag: '\u7269\u4e1a\u670d\u52a1\u5de5\u5355',
  summaryTitlePrefix: '\u5f53\u524d\u5904\u7406\u4e2d',
  summaryTitleSuffix: '\u5355',
  summaryDesc: '\u62a5\u4fee\u3001\u6295\u8bc9\u548c\u5efa\u8bae\u4f1a\u8fdb\u5165\u7edf\u4e00\u95ed\u73af\uff0c\u4e1a\u4e3b\u53ef\u968f\u65f6\u67e5\u770b\u53d7\u7406\u3001\u6d3e\u5355\u3001\u5904\u7406\u53cd\u9988\u548c\u5f52\u6863\u72b6\u6001\u3002',
  summaryActive: '\u5904\u7406\u4e2d',
  summaryCompleted: '\u5df2\u5b8c\u6210',
  summaryReview: '\u5f85\u8bc4\u4ef7',
  formTitle: '\u63d0\u4ea4\u5de5\u5355',
  formSubtitle: '\u652f\u6301\u62a5\u4fee\u3001\u6295\u8bc9\u548c\u5efa\u8bae\u5de5\u5355\uff0c\u53ef\u586b\u5199\u8054\u7cfb\u65b9\u5f0f\u5e76\u4e0a\u4f20\u73b0\u573a\u56fe\u7247\u3002',
  typeLabel: '\u5de5\u5355\u7c7b\u578b',
  priorityLabel: '\u4f18\u5148\u7ea7',
  phoneLabel: '\u8054\u7cfb\u7535\u8bdd',
  phonePlaceholder: '\u8bf7\u8f93\u5165\u8054\u7cfb\u7535\u8bdd',
  titlePlaceholder: '\u8bf7\u8f93\u5165\u5de5\u5355\u6807\u9898',
  descriptionPlaceholder: '\u8bf7\u63cf\u8ff0\u95ee\u9898\u4f4d\u7f6e\u3001\u73b0\u8c61\u548c\u5f71\u54cd\u8303\u56f4\uff0c\u4f8b\u5982\uff1a3\u53f7\u697c\u5730\u4e0b\u8f66\u5e93\u62d0\u89d2\u591c\u95f4\u7167\u660e\u8f83\u6697\u3002',
  attachmentLabel: '\u73b0\u573a\u56fe\u7247 / \u9644\u4ef6',
  attachmentAction: '\u4e0a\u4f20\u9644\u4ef6',
  attachmentHint: '\u6f14\u793a\u73af\u5883\u4e0b\u4f1a\u4fdd\u5b58\u9644\u4ef6\u4fe1\u606f\u548c\u6587\u4ef6\u540d\uff0c\u4fbf\u4e8e\u5de5\u5355\u5904\u7406\u4e0e\u56de\u6eaf\u3002',
  attachmentCountPrefix: '\u9644\u4ef6\u6570\u91cf\uff1a',
  removeAttachment: '\u79fb\u9664',
  submitLabel: '\u63d0\u4ea4\u5de5\u5355',
  progressTitle: '\u5de5\u5355\u8fdb\u5ea6',
  progressSubtitle: '\u4e1a\u4e3b\u53ef\u67e5\u770b\u53d7\u7406\u3001\u6d3e\u5355\u3001\u5904\u7406\u53cd\u9988\u3001\u8bc4\u4ef7\u4e0e\u5f52\u6863\u7684\u5b8c\u6574\u8fc7\u7a0b\u3002',
  orderNoPrefix: '\u5de5\u5355\u53f7\uff1a',
  priorityPrefix: '\u4f18\u5148\u7ea7\uff1a',
  assigneePrefix: '\u5904\u7406\u4eba\uff1a',
  unassigned: '\u5f85\u5206\u6d3e',
  acceptedPrefix: '\u53d7\u7406\u65f6\u95f4\uff1a',
  completedPrefix: '\u5b8c\u6210\u65f6\u95f4\uff1a',
  feedbackPrefix: '\u5904\u7406\u53cd\u9988\uff1a',
  satisfactionPrefix: '\u6ee1\u610f\u5ea6\uff1a',
  viewDetail: '\u67e5\u770b\u8be6\u60c5',
  collapseDetail: '\u6536\u8d77\u8be6\u60c5',
  reviewAction: '\u63d0\u4ea4\u8bc4\u4ef7',
  detailTitle: '\u5de5\u5355\u8be6\u60c5',
  detailSubtitle: '\u53ef\u67e5\u770b\u9644\u4ef6\u3001\u5904\u7406\u65e5\u5fd7\u548c\u8bc4\u4ef7\u5165\u53e3',
  detailType: '\u5de5\u5355\u7c7b\u578b',
  detailStatus: '\u5f53\u524d\u72b6\u6001',
  detailPhone: '\u8054\u7cfb\u7535\u8bdd',
  detailReporter: '\u63d0\u4ea4\u4eba',
  attachmentBlockTitle: '\u9644\u4ef6\u8bb0\u5f55',
  logBlockTitle: '\u5904\u7406\u6d41\u8f6c',
  reviewPanelTitle: '\u4e1a\u4e3b\u8bc4\u4ef7',
  reviewPanelDesc: '\u5b8c\u6210\u540e\u7684\u5de5\u5355\u53ef\u7531\u4e1a\u4e3b\u63d0\u4ea4\u6ee1\u610f\u5ea6\u4e0e\u53cd\u9988\uff0c\u8bc4\u4ef7\u540e\u5de5\u5355\u4f1a\u5f52\u6863\u3002',
  reviewPlaceholder: '\u53ef\u586b\u5199\u672c\u6b21\u670d\u52a1\u4f53\u9a8c\uff0c\u4f8b\u5982\uff1a\u5904\u7406\u53ca\u65f6\u3001\u6c9f\u901a\u987a\u7545\u3002',
  submitReview: '\u786e\u8ba4\u8bc4\u4ef7\u5e76\u5f52\u6863',
  emptyTitle: '\u6682\u65e0\u5de5\u5355\u8bb0\u5f55',
  emptyDesc: '\u63d0\u4ea4\u540e\u7684\u62a5\u4fee\u3001\u6295\u8bc9\u6216\u5efa\u8bae\u4f1a\u663e\u793a\u5728\u8fd9\u91cc\uff0c\u65b9\u4fbf\u6301\u7eed\u8ddf\u8fdb\u3002',
  loadFail: '\u5de5\u5355\u52a0\u8f7d\u5931\u8d25',
  detailFail: '\u5de5\u5355\u8be6\u60c5\u52a0\u8f7d\u5931\u8d25',
  validateFail: '\u8bf7\u586b\u5199\u5b8c\u6574\u5de5\u5355\u4fe1\u606f',
  submitSuccess: '\u63d0\u4ea4\u6210\u529f',
  submitFail: '\u63d0\u4ea4\u5931\u8d25',
  reviewSuccess: '\u8bc4\u4ef7\u63d0\u4ea4\u6210\u529f',
  reviewFail: '\u8bc4\u4ef7\u63d0\u4ea4\u5931\u8d25',
  attachmentPickFail: '\u9644\u4ef6\u9009\u62e9\u5931\u8d25',
  attachmentCopySuccess: '\u9644\u4ef6\u94fe\u63a5\u5df2\u590d\u5236',
  detailLoading: '\u6b63\u5728\u52a0\u8f7d\u5de5\u5355\u8be6\u60c5',
  reviewUnavailable: '\u5f53\u524d\u5de5\u5355\u6682\u4e0d\u53ef\u8bc4\u4ef7',
  reviewConfirmTitle: '\u786e\u8ba4\u63d0\u4ea4\u8bc4\u4ef7',
  reviewConfirmButton: '\u786e\u8ba4\u63d0\u4ea4',
  reviewConfirmContentPrefix: '\u5c06\u4ee5 ',
  reviewConfirmContentSuffix: ' \u63d0\u4ea4\u672c\u6b21\u5de5\u5355\u8bc4\u4ef7\uff0c\u63d0\u4ea4\u540e\u5de5\u5355\u4f1a\u81ea\u52a8\u5f52\u6863\u3002',
  maxAttachmentTip: '\u6700\u591a\u4e0a\u4f20 3 \u4e2a\u9644\u4ef6',
  quickReviewDefault: '\u4e1a\u4e3b\u5df2\u786e\u8ba4\u672c\u6b21\u5904\u7406\u7ed3\u679c\u3002',
}

const typeOptions = [
  { value: 'REPAIR', label: '\u62a5\u4fee', badge: '\u4fee' },
  { value: 'COMPLAINT', label: '\u6295\u8bc9', badge: '\u8bc9' },
  { value: 'SUGGESTION', label: '\u5efa\u8bae', badge: '\u8bae' },
]

const priorityOptions = [
  { value: 'LOW', label: '\u4f4e' },
  { value: 'MEDIUM', label: '\u666e\u901a' },
  { value: 'HIGH', label: '\u7d27\u6025' },
  { value: 'URGENT', label: '\u7279\u6025' },
]

const reviewScoreOptions = [
  { score: 5, label: '5\u661f \u975e\u5e38\u6ee1\u610f', feedback: '\u975e\u5e38\u6ee1\u610f\uff0c\u5904\u7406\u53ca\u65f6\uff0c\u73b0\u573a\u6c9f\u901a\u4e5f\u5f88\u987a\u7545\u3002' },
  { score: 4, label: '4\u661f \u6ee1\u610f', feedback: '\u6574\u4f53\u6ee1\u610f\uff0c\u95ee\u9898\u5df2\u89e3\u51b3\uff0c\u5e0c\u671b\u540e\u7eed\u7ee7\u7eed\u4fdd\u6301\u3002' },
  { score: 3, label: '3\u661f \u4e00\u822c', feedback: '\u95ee\u9898\u5df2\u5904\u7406\uff0c\u4f46\u4ecd\u6709\u4e00\u4e9b\u7ec6\u8282\u53ef\u4ee5\u7ee7\u7eed\u4f18\u5316\u3002' },
]

function createDefaultForm() {
  return {
    type: 'REPAIR',
    title: '',
    description: '',
    contactPhone: '13800000003',
    priority: 'MEDIUM',
    attachments: [],
  }
}

function createDefaultReviewForm() {
  return {
    score: 5,
    feedback: '',
  }
}

function resolveFileName(path) {
  if (!path) {
    return '\u9644\u4ef6\u6587\u4ef6'
  }

  const normalized = String(path).replace(/\\/g, '/')
  const slashIndex = normalized.lastIndexOf('/')
  return slashIndex >= 0 ? normalized.slice(slashIndex + 1) : normalized
}

function formatFileSize(size) {
  const numberValue = Number(size || 0)

  if (numberValue >= 1024 * 1024) {
    return `${(numberValue / 1024 / 1024).toFixed(1)} MB`
  }

  if (numberValue >= 1024) {
    return `${(numberValue / 1024).toFixed(1)} KB`
  }

  return `${numberValue} B`
}

function buildMockAttachmentUrl(filePath, index) {
  const fileName = resolveFileName(filePath)
  return `https://mock-storage.smart-community.local/work-orders/${Date.now()}-${index}-${fileName}`
}

Page({
  data: {
    loading: true,
    submitting: false,
    detailLoading: false,
    reviewSubmitting: false,
    workOrders: [],
    activeCount: 0,
    completedCount: 0,
    pendingReviewCount: 0,
    attachmentFiles: [],
    detail: null,
    detailOrderId: null,
    ui: ui,
    typeOptions: typeOptions,
    priorityOptions: priorityOptions,
    reviewScoreOptions: reviewScoreOptions,
    form: createDefaultForm(),
    reviewForm: createDefaultReviewForm(),
  },

  onShow() {
    this.loadWorkOrders()
  },

  onTypeTap(e) {
    this.setData({
      'form.type': e.currentTarget.dataset.value,
    })
  },

  onPriorityTap(e) {
    this.setData({
      'form.priority': e.currentTarget.dataset.value,
    })
  },

  onPhoneInput(e) {
    this.setData({
      'form.contactPhone': e.detail.value,
    })
  },

  onTitleInput(e) {
    this.setData({
      'form.title': e.detail.value,
    })
  },

  onDescriptionInput(e) {
    this.setData({
      'form.description': e.detail.value,
    })
  },

  onReviewFeedbackInput(e) {
    this.setData({
      'reviewForm.feedback': e.detail.value,
    })
  },

  chooseAttachments() {
    const remaining = 3 - this.data.attachmentFiles.length

    if (remaining <= 0) {
      wx.showToast({
        title: this.data.ui.maxAttachmentTip,
        icon: 'none',
      })
      return
    }

    wx.chooseImage({
      count: remaining,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const files = []
        const tempFiles = res.tempFiles || []

        tempFiles.forEach((item, index) => {
          const tempFilePath = item.path || item.tempFilePath
          files.push({
            id: `attachment-${Date.now()}-${index}`,
            fileName: resolveFileName(tempFilePath),
            tempFilePath: tempFilePath,
            fileUrl: buildMockAttachmentUrl(tempFilePath, index),
            sizeText: formatFileSize(item.size),
          })
        })

        const merged = this.data.attachmentFiles.concat(files).slice(0, 3)
        this.setData({
          attachmentFiles: merged,
          'form.attachments': merged.map((item) => item.fileUrl),
        })
      },
      fail: () => {
        wx.showToast({
          title: this.data.ui.attachmentPickFail,
          icon: 'none',
        })
      },
    })
  },

  removeAttachment(e) {
    const attachmentId = e.currentTarget.dataset.id
    const attachmentFiles = this.data.attachmentFiles.filter((item) => item.id !== attachmentId)
    this.setData({
      attachmentFiles: attachmentFiles,
      'form.attachments': attachmentFiles.map((item) => item.fileUrl),
    })
  },

  previewLocalAttachment(e) {
    const tempFilePath = e.currentTarget.dataset.temp

    if (!tempFilePath) {
      return
    }

    wx.previewImage({
      current: tempFilePath,
      urls: [tempFilePath],
    })
  },

  async loadWorkOrders() {
    if (!api.getToken()) {
      wx.reLaunch({
        url: '/pages/index/index',
      })
      return
    }

    this.setData({ loading: true })

    try {
      const workOrderBundle = await ownerHome.loadOwnerWorkOrders()
      const workOrders = workOrderBundle.workOrders
      const detailOrderId = this.data.detailOrderId
      const currentOrder = detailOrderId
        ? workOrders.find((item) => item.id === detailOrderId)
        : null

      this.setData({
        loading: false,
        workOrders: workOrders,
        activeCount: workOrderBundle.activeCount,
        completedCount: workOrderBundle.completedCount,
        pendingReviewCount: workOrderBundle.pendingReviewCount,
        detail: currentOrder ? this.data.detail : null,
        detailOrderId: currentOrder ? detailOrderId : null,
      })

      if (currentOrder) {
        await this.loadDetail(detailOrderId, true)
      }
    } catch (error) {
      this.setData({
        loading: false,
        workOrders: [],
        activeCount: 0,
        completedCount: 0,
        pendingReviewCount: 0,
      })

      if (error && error.statusCode === 401) {
        return
      }

      wx.showToast({
        title: this.data.ui.loadFail,
        icon: 'none',
      })
    }
  },

  async submitWorkOrder() {
    const form = this.data.form

    if (!form.title || !form.description || !form.contactPhone) {
      wx.showToast({
        title: this.data.ui.validateFail,
        icon: 'none',
      })
      return
    }

    this.setData({ submitting: true })

    try {
      await api.request({
        url: '/owner/work-orders',
        method: 'POST',
        data: form,
      })

      this.setData({
        submitting: false,
        form: createDefaultForm(),
        attachmentFiles: [],
      })
      wx.showToast({
        title: this.data.ui.submitSuccess,
        icon: 'success',
      })
      await this.loadWorkOrders()
    } catch (error) {
      this.setData({ submitting: false })

      if (error && error.statusCode === 401) {
        return
      }

      wx.showToast({
        title: this.data.ui.submitFail,
        icon: 'none',
      })
    }
  },

  async loadDetail(id, silent) {
    this.setData({
      detailLoading: true,
      detailOrderId: id,
    })

    try {
      const detail = await ownerHome.loadOwnerWorkOrderDetail(id)
      this.setData({
        detailLoading: false,
        detail: detail,
        detailOrderId: id,
        reviewForm: createDefaultReviewForm(),
      })
    } catch (error) {
      this.setData({
        detailLoading: false,
      })

      if (error && error.statusCode === 401) {
        return
      }

      if (!silent) {
        wx.showToast({
          title: this.data.ui.detailFail,
          icon: 'none',
        })
      }
    }
  },

  toggleDetail(e) {
    const workOrderId = e.currentTarget.dataset.id

    if (this.data.detailOrderId === workOrderId && this.data.detail) {
      this.setData({
        detail: null,
        detailOrderId: null,
        reviewForm: createDefaultReviewForm(),
      })
      return
    }

    this.loadDetail(workOrderId, false)
  },

  openReview(e) {
    const workOrderId = e.currentTarget.dataset.id
    const targetOrder = this.data.workOrders.find((item) => item.id === workOrderId)

    if (!targetOrder || !targetOrder.canReview) {
      wx.showToast({
        title: this.data.ui.reviewUnavailable,
        icon: 'none',
      })
      return
    }

    wx.showActionSheet({
      itemList: this.data.reviewScoreOptions.map((item) => item.label),
      success: (res) => {
        const selected = this.data.reviewScoreOptions[res.tapIndex]

        if (!selected) {
          return
        }

        wx.showModal({
          title: this.data.ui.reviewConfirmTitle,
          content: `${this.data.ui.reviewConfirmContentPrefix}${selected.label}${this.data.ui.reviewConfirmContentSuffix}`,
          confirmText: this.data.ui.reviewConfirmButton,
          success: async (modalRes) => {
            if (!modalRes.confirm) {
              return
            }

            this.setData({
              reviewSubmitting: true,
            })

            try {
              await ownerHome.reviewOwnerWorkOrder(workOrderId, selected.score, selected.feedback)
              wx.showToast({
                title: this.data.ui.reviewSuccess,
                icon: 'success',
              })

              this.setData({
                reviewSubmitting: false,
                reviewForm: {
                  score: selected.score,
                  feedback: selected.feedback,
                },
              })

              await this.loadWorkOrders()

              if (this.data.detailOrderId === workOrderId) {
                await this.loadDetail(workOrderId, true)
              }
            } catch (error) {
              this.setData({
                reviewSubmitting: false,
              })

              if (error && error.statusCode === 401) {
                return
              }

              wx.showToast({
                title: this.data.ui.reviewFail,
                icon: 'none',
              })
            }
          },
        })
      },
    })
  },

  selectReviewScore(e) {
    this.setData({
      'reviewForm.score': Number(e.currentTarget.dataset.score),
    })
  },

  async submitReview() {
    const detail = this.data.detail

    if (!detail || !detail.workOrder || !detail.workOrder.id) {
      wx.showToast({
        title: this.data.ui.detailFail,
        icon: 'none',
      })
      return
    }

    this.setData({ reviewSubmitting: true })

    try {
      await ownerHome.reviewOwnerWorkOrder(
        detail.workOrder.id,
        this.data.reviewForm.score,
        this.data.reviewForm.feedback || this.data.ui.quickReviewDefault
      )

      wx.showToast({
        title: this.data.ui.reviewSuccess,
        icon: 'success',
      })

      this.setData({
        reviewSubmitting: false,
        reviewForm: createDefaultReviewForm(),
      })

      await this.loadWorkOrders()
      await this.loadDetail(detail.workOrder.id, true)
    } catch (error) {
      this.setData({ reviewSubmitting: false })

      if (error && error.statusCode === 401) {
        return
      }

      wx.showToast({
        title: this.data.ui.reviewFail,
        icon: 'none',
      })
    }
  },

  copyAttachmentUrl(e) {
    const fileUrl = e.currentTarget.dataset.url

    if (!fileUrl) {
      return
    }

    wx.setClipboardData({
      data: fileUrl,
      success: () => {
        wx.showToast({
          title: this.data.ui.attachmentCopySuccess,
          icon: 'none',
        })
      },
    })
  },
})
