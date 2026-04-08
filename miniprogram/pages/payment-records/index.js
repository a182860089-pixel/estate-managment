const api = require('../../utils/api.js')
const ownerHome = require('../../utils/owner-home.js')

const ui = {
  summaryTag: '\u7f34\u8d39\u8bb0\u5f55',
  summaryTitle: '\u5386\u53f2\u7f34\u8d39\u6d41\u6c34',
  summaryLabel: '\u5df2\u7f34\u603b\u989d',
  countLabel: '\u8bb0\u5f55\u7b14\u6570',
  sectionTitle: '\u5386\u53f2\u8ba2\u5355',
  sectionDesc: '\u53ef\u7528\u4e8e\u5bf9\u8d26\u548c\u8ffd\u6eaf\u67e5\u770b',
  channelPrefix: '\u652f\u4ed8\u65b9\u5f0f\uff1a',
  timePrefix: '\u652f\u4ed8\u65f6\u95f4\uff1a',
  emptyTitle: '\u6682\u65e0\u7f34\u8d39\u8bb0\u5f55',
  emptyDesc: '\u5b8c\u6210\u7f34\u8d39\u540e\uff0c\u76f8\u5e94\u6d41\u6c34\u4f1a\u5c55\u793a\u5728\u8fd9\u91cc\u3002',
  loadFail: '\u7f34\u8d39\u8bb0\u5f55\u52a0\u8f7d\u5931\u8d25',
}

Page({
  data: {
    ui,
    currencySymbol: '\uffe5',
    records: [],
    paidAmountText: '0.00',
    paidCount: 0,
  },

  onShow() {
    this.loadRecords()
  },

  async loadRecords() {
    if (!api.getToken()) {
      wx.reLaunch({
        url: '/pages/index/index',
      })
      return
    }

    try {
      const paymentBundle = await ownerHome.loadOwnerPaymentRecords()
      this.setData({
        records: paymentBundle.records,
        paidAmountText: paymentBundle.paidAmountText,
        paidCount: paymentBundle.paidCount,
      })
    } catch (error) {
      this.setData({
        records: [],
        paidAmountText: '0.00',
        paidCount: 0,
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
})
