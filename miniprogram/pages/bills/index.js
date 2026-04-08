const api = require('../../utils/api.js')
const ownerHome = require('../../utils/owner-home.js')

const paymentChannels = [
  {
    label: '\u5fae\u4fe1\u652f\u4ed8\uff08\u6c99\u7bb1\uff09',
    shortLabel: '\u5fae\u4fe1',
    value: 'WECHAT',
  },
  {
    label: '\u652f\u4ed8\u5b9d\u652f\u4ed8\uff08\u6c99\u7bb1\uff09',
    shortLabel: '\u652f\u4ed8\u5b9d',
    value: 'ALIPAY',
  },
]

const ui = {
  summaryTag: '\u5728\u7ebf\u7f34\u8d39\u4e2d\u5fc3',
  summaryTitlePrefix: '\u5f53\u524d\u5f85\u7f34',
  summaryTitleSuffix: '\u7b14',
  summaryAmountLabel: '\u5f85\u7f34\u603b\u989d',
  summaryDesc: '\u5f53\u524d\u652f\u6301\u5fae\u4fe1\u652f\u4ed8\u3001\u652f\u4ed8\u5b9d\u6c99\u7bb1\u652f\u4ed8\u6d41\u7a0b\uff0c\u53ef\u7528\u4e8e\u7f34\u7eb3\u7269\u4e1a\u8d39\u3001\u8f66\u4f4d\u8d39\u548c\u6c34\u7535\u4ee3\u7f34\u3002',
  recordButton: '\u67e5\u770b\u7f34\u8d39\u8bb0\u5f55',
  sectionTitle: '\u5f85\u5904\u7406\u8d26\u5355',
  sectionDesc: '\u6309\u5e94\u7f34\u65f6\u95f4\u548c\u5f53\u524d\u72b6\u6001\u67e5\u770b',
  payerPrefix: '\u7f34\u8d39\u4eba\uff1a',
  dueDatePrefix: '\u5e94\u7f34\u65e5\u671f\uff1a',
  amountLabel: '\u5e94\u7f34\u91d1\u989d',
  payNow: '\u7acb\u5373\u7f34\u8d39',
  finished: '\u5df2\u5904\u7406',
  emptyTitle: '\u6682\u65e0\u53ef\u5c55\u793a\u8d26\u5355',
  emptyDesc: '\u5f53\u524d\u8d26\u53f7\u4e0b\u6682\u65e0\u65b0\u589e\u5f85\u7f34\u6216\u5df2\u7f34\u8d26\u5355\u3002',
  loadFail: '\u8d26\u5355\u52a0\u8f7d\u5931\u8d25',
  chooseChannelTitle: '\u9009\u62e9\u652f\u4ed8\u65b9\u5f0f',
  createOrderFail: '\u652f\u4ed8\u5355\u521b\u5efa\u5931\u8d25',
  confirmFail: '\u652f\u4ed8\u786e\u8ba4\u5931\u8d25',
  sandboxKept: '\u5df2\u4fdd\u7559\u6c99\u7bb1\u652f\u4ed8\u5355',
  paySuccessSuffix: '\u652f\u4ed8\u6210\u529f',
  payFail: '\u7f34\u8d39\u5931\u8d25',
  sandboxModalTitleSuffix: '\u6c99\u7bb1\u652f\u4ed8',
  sandboxHint: '\u8bf7\u5728\u6c99\u7bb1\u73af\u5883\u4e2d\u786e\u8ba4\u6b64\u7b14\u652f\u4ed8\uff0c\u70b9\u51fb\u201c\u786e\u8ba4\u5b8c\u6210\u652f\u4ed8\u201d\u540e\u5373\u53ef\u56de\u5199\u7f34\u8d39\u7ed3\u679c\u3002',
  sandboxConfirm: '\u786e\u8ba4\u5b8c\u6210\u652f\u4ed8',
  sandboxCancel: '\u7a0d\u540e\u518d\u4ed8',
  paymentNoLabel: '\u652f\u4ed8\u5355\u53f7',
  amountTextLabel: '\u652f\u4ed8\u91d1\u989d',
  expireAtLabel: '\u5931\u6548\u65f6\u95f4',
  billNoLabel: '\u5173\u8054\u8d26\u5355',
}

function showActionSheet(itemList) {
  return new Promise((resolve, reject) => {
    wx.showActionSheet({
      itemList: itemList,
      success: resolve,
      fail: reject,
    })
  })
}

function showModal(options) {
  return new Promise((resolve, reject) => {
    wx.showModal({
      success: resolve,
      fail: reject,
      ...options,
    })
  })
}

function formatOrderContent(uiConfig, bill, order, channel) {
  return [
    `${uiConfig.billNoLabel}\uff1a${bill.billNo}`,
    `${uiConfig.paymentNoLabel}\uff1a${order.paymentNo}`,
    `${uiConfig.amountTextLabel}\uff1a\uffe5${bill.amountText}`,
    `${uiConfig.expireAtLabel}\uff1a${order.expireAt || '-'}`,
    '',
    channel.label,
    order.payUrl || '',
    order.qrCodeContent || '',
    '',
    uiConfig.sandboxHint,
  ].join('\n')
}

Page({
  data: {
    ui: ui,
    currencySymbol: '\uffe5',
    loading: true,
    payingId: null,
    bills: [],
    unpaidCount: 0,
    unpaidAmountText: '0.00',
  },

  onShow() {
    this.loadBills()
  },

  async loadBills() {
    if (!api.getToken()) {
      wx.reLaunch({
        url: '/pages/index/index',
      })
      return
    }

    this.setData({ loading: true })

    try {
      const billBundle = await ownerHome.loadOwnerBills()
      this.setData({
        loading: false,
        bills: billBundle.bills,
        unpaidCount: billBundle.unpaidCount,
        unpaidAmountText: billBundle.unpaidAmountText,
      })
    } catch (error) {
      this.setData({
        loading: false,
        bills: [],
        unpaidCount: 0,
        unpaidAmountText: '0.00',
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

  async payBill(e) {
    const id = Number(e.currentTarget.dataset.id)
    const bill = (this.data.bills || []).find((item) => Number(item.id) === id)

    if (!bill) {
      wx.showToast({
        title: this.data.ui.payFail,
        icon: 'none',
      })
      return
    }

    let selectedChannel = null

    try {
      const actionResult = await showActionSheet(paymentChannels.map((item) => item.label))
      if (typeof actionResult.tapIndex !== 'number') {
        return
      }
      selectedChannel = paymentChannels[actionResult.tapIndex]
      if (!selectedChannel) {
        return
      }
    } catch (error) {
      return
    }

    this.setData({ payingId: id })

    try {
      const createResult = await api.request({
        url: `/owner/bills/${id}/pay`,
        method: 'POST',
        data: {
          channel: selectedChannel.value,
        },
      })

      const order = createResult && createResult.data ? createResult.data : null
      if (!order || !order.paymentNo) {
        throw new Error('sandbox order missing paymentNo')
      }

      const modalResult = await showModal({
        title: `${selectedChannel.shortLabel}${this.data.ui.sandboxModalTitleSuffix}`,
        content: formatOrderContent(this.data.ui, bill, order, selectedChannel),
        confirmText: this.data.ui.sandboxConfirm,
        cancelText: this.data.ui.sandboxCancel,
      })

      if (!modalResult.confirm) {
        wx.showToast({
          title: this.data.ui.sandboxKept,
          icon: 'none',
        })
        return
      }

      await api.request({
        url: `/owner/payments/${order.paymentNo}/sandbox-confirm`,
        method: 'POST',
      })

      wx.showToast({
        title: `${selectedChannel.shortLabel}${this.data.ui.paySuccessSuffix}`,
        icon: 'success',
      })

      await this.loadBills()
    } catch (error) {
      if (error && error.statusCode === 401) {
        return
      }

      wx.showToast({
        title: error && error.message ? error.message : this.data.ui.createOrderFail,
        icon: 'none',
      })
    } finally {
      this.setData({ payingId: null })
    }
  },

  openPaymentRecords() {
    wx.navigateTo({
      url: '/pages/payment-records/index',
    })
  },
})
