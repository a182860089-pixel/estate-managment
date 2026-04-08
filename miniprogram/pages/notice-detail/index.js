const ownerHome = require('../../utils/owner-home.js')

const ui = {
  emptyTitle: '\u6682\u65e0\u516c\u544a\u5185\u5bb9',
  emptyDesc: '\u53ef\u4ece\u9996\u9875\u6216\u6211\u7684\u5c0f\u533a\u91cd\u65b0\u8fdb\u5165\u6700\u65b0\u516c\u544a\u3002',
  publisherPrefix: '\u53d1\u5e03\u4eba\uff1a',
  publishPrefix: '\u53d1\u5e03\u65f6\u95f4\uff1a',
  expirePrefix: '\u6709\u6548\u81f3\uff1a',
}

Page({
  data: {
    ui,
    notice: null,
  },

  async onShow() {
    const notice = ownerHome.getCurrentNotice()

    if (!notice || !notice.id) {
      this.setData({ notice: null })
      return
    }

    try {
      await ownerHome.markNoticeRead(notice.id)
      const detail = await ownerHome.loadNoticeDetail(notice.id)
      this.setData({
        notice: detail,
      })
    } catch (error) {
      if (error && error.statusCode === 401) {
        return
      }
      this.setData({ notice: null })
    }
  },
})
