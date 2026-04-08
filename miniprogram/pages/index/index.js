const api = require('../../utils/api.js')
const ownerHome = require('../../utils/owner-home.js')

const ui = {
  brandGlyph: '\u5bb6',
  heroTag: '\u667a\u6167\u7269\u4e1a\u4e1a\u4e3b\u7aef',
  heroCommunity: '\u5e78\u798f\u91cc\u667a\u6167\u793e\u533a',
  loginTitle: '\u4e00\u4e2a\u5165\u53e3\u7ba1\u7f34\u8d39\u3001\u62a5\u4fee\u548c\u793e\u533a\u901a\u77e5',
  loginSubtitle: '\u7528\u66f4\u50cf\u7269\u4e1a\u5c0f\u7a0b\u5e8f\u7684\u65b9\u5f0f\u5b8c\u6210\u65e5\u5e38\u67e5\u770b\u3001\u7f34\u8d39\u548c\u670d\u52a1\u8ddf\u8e2a\u3002',
  loginCardTitle: '\u6b22\u8fce\u56de\u5230\u667a\u6167\u793e\u533a',
  loginCardDesc: '\u672c\u5730\u6f14\u793a\u8d26\u53f7\u5df2\u51c6\u5907\u597d\uff0c\u53ef\u76f4\u63a5\u4f53\u9a8c\u5728\u7ebf\u7f34\u8d39\u3001\u62a5\u4e8b\u62a5\u4fee\u3001\u793e\u533a\u516c\u544a\u4e0e\u7f34\u8d39\u8bb0\u5f55\u3002',
  loginCardEyebrow: '\u4e1a\u4e3b\u670d\u52a1\u767b\u5f55',
  loginButton: '\u4e1a\u4e3b\u767b\u5f55',
  demoButton: '\u586b\u5165\u6f14\u793a\u8d26\u53f7',
  registerButton: '\u63d0\u4ea4\u4e1a\u4e3b\u6ce8\u518c\u7533\u8bf7',
  loginHint: '\u6f14\u793a\u8d26\u53f7\uff1aowner01 / owner123',
  usernameLabel: '\u7528\u6237\u540d',
  usernamePlaceholder: '\u8bf7\u8f93\u5165\u4e1a\u4e3b\u8d26\u53f7',
  passwordLabel: '\u5bc6\u7801',
  passwordPlaceholder: '\u8bf7\u8f93\u5165\u767b\u5f55\u5bc6\u7801',
  communityName: '\u5e78\u798f\u91cc\u667a\u6167\u793e\u533a',
  heroDesc: '\u4eca\u65e5\u670d\u52a1\u7531\u7269\u4e1a\u4e2d\u5fc3\u548c\u7ebf\u4e0a\u5de5\u5355\u5e73\u53f0\u5171\u540c\u63d0\u4f9b',
  welcomeSuffix: '\uff0c\u6b22\u8fce\u56de\u5bb6',
  logout: '\u9000\u51fa',
  sectionService: '\u5e38\u7528\u670d\u52a1',
  sectionServiceDesc: '\u9009\u62e9\u6700\u5e38\u7528\u7684\u793e\u533a\u4e1a\u52a1\u5165\u53e3',
  sectionNotice: '\u793e\u533a\u516c\u544a',
  sectionNoticeDesc: '\u7269\u4e1a\u901a\u77e5\u3001\u6d3b\u52a8\u548c\u65e5\u5e38\u670d\u52a1\u63d0\u9192',
  sectionRepair: '\u6700\u8fd1\u5de5\u5355',
  sectionRepairDesc: '\u6700\u65b0\u62a5\u4fee\u4e0e\u6295\u8bc9\u8fdb\u5ea6\u4f1a\u4f18\u5148\u663e\u793a\u5728\u8fd9\u91cc',
  cardHouse: '\u6211\u7684\u623f\u5c4b',
  cardBills: '\u5f85\u7f34\u8d26\u5355',
  cardOrders: '\u5904\u7406\u4e2d',
  houseHint: '\u5df2\u7ed1\u5b9a\u623f\u5c4b',
  unpaidHintPrefix: '\u5f85\u7f34\u91d1\u989d ',
  activeHint: '\u9700\u8981\u8ddf\u8fdb',
  noNoticeTitle: '\u6682\u65e0\u65b0\u516c\u544a',
  noNoticeDesc: '\u540e\u7eed\u53d1\u5e03\u7684\u793e\u533a\u901a\u77e5\u5c06\u5728\u8fd9\u91cc\u5c55\u793a\u3002',
  noWorkOrderTitle: '\u8fd8\u6ca1\u6709\u65b0\u5de5\u5355',
  noWorkOrderDesc: '\u5982\u9700\u62a5\u4fee\u6216\u6295\u8bc9\uff0c\u53ef\u4ece\u9875\u9762\u5e95\u90e8\u76f4\u63a5\u8fdb\u5165\u62a5\u4fee\u9875\u3002',
  loginSuccess: '\u767b\u5f55\u6210\u529f',
  loginFail: '\u767b\u5f55\u5931\u8d25\uff0c\u8bf7\u786e\u8ba4\u540e\u7aef\u5df2\u542f\u52a8',
  registerHint: '\u65b0\u8d26\u53f7\u9700\u7ecf\u7ba1\u7406\u5458\u5ba1\u6838\u901a\u8fc7\u540e\u624d\u80fd\u767b\u5f55',
  loginExpired: '\u767b\u5f55\u72b6\u6001\u5df2\u5931\u6548',
  noticeMore: '\u67e5\u770b\u8be6\u60c5',
}

function createGuestServices() {
  return [
    {
      key: 'bills',
      badge: '\u8d39',
      title: '\u5728\u7ebf\u7f34\u8d39',
      desc: '\u8d26\u5355\u548c\u7f34\u8d39\u8bb0\u5f55',
      meta: '\u7269\u4e1a\u8d39 /\u8f66\u4f4d\u8d39 /\u4ee3\u7f34',
    },
    {
      key: 'repair',
      badge: '\u4fee',
      title: '\u62a5\u4e8b\u62a5\u4fee',
      desc: '\u4e00\u952e\u63d0\u4ea4\u5de5\u5355',
      meta: '\u53d7\u7406 /\u5904\u7406 /\u53cd\u9988',
    },
    {
      key: 'records',
      badge: '\u8bb0',
      title: '\u7f34\u8d39\u8bb0\u5f55',
      desc: '\u5386\u53f2\u8ba2\u5355\u53ef\u8ffd\u6eaf',
      meta: '\u6d41\u6c34\u66f4\u6e05\u6670',
    },
    {
      key: 'notice',
      badge: '\u544a',
      title: '\u793e\u533a\u516c\u544a',
      desc: '\u6700\u65b0\u7269\u4e1a\u901a\u77e5',
      meta: '\u7f6e\u9876\u516c\u544a\u5b9e\u65f6\u901a\u77e5',
    },
  ]
}

Page({
  data: {
    ui,
    hasLogin: false,
    loading: false,
    loginForm: {
      username: 'owner01',
      password: 'owner123',
    },
    property: null,
    propertySummary: '',
    overviewCards: [],
    quickServices: createGuestServices(),
    latestNotices: [],
    recentWorkOrders: [],
  },

  onShow() {
    this.refreshPage()
  },

  buildOverviewCards(homeBundle, activeCount) {
    return [
      {
        key: 'house',
        badge: '\u623f',
        value: '1',
        label: this.data.ui.cardHouse,
        hint: this.data.ui.houseHint,
      },
      {
        key: 'bills',
        badge: '\u8d39',
        value: String(homeBundle.unpaidBillCount),
        label: this.data.ui.cardBills,
        hint: `${this.data.ui.unpaidHintPrefix}\uffe5${homeBundle.unpaidAmountText}`,
      },
      {
        key: 'orders',
        badge: '\u4fee',
        value: String(activeCount),
        label: this.data.ui.cardOrders,
        hint: this.data.ui.activeHint,
      },
    ]
  },

  buildQuickServices(homeBundle, activeCount) {
    return [
      {
        key: 'bills',
        badge: '\u8d39',
        title: '\u5728\u7ebf\u7f34\u8d39',
        desc: '\u67e5\u770b\u6240\u6709\u5f85\u7f34\u8d26\u5355',
        meta: `\u5f53\u524d ${homeBundle.unpaidBillCount} \u7b14\u5f85\u5904\u7406`,
      },
      {
        key: 'repair',
        badge: '\u4fee',
        title: '\u62a5\u4e8b\u62a5\u4fee',
        desc: '\u63d0\u4ea4\u95ee\u9898\u5e76\u8ddf\u8fdb\u8fdb\u5ea6',
        meta: `\u5de5\u5355\u4e2d ${activeCount} \u7b14\u5904\u7406\u4e2d`,
      },
      {
        key: 'records',
        badge: '\u8bb0',
        title: '\u7f34\u8d39\u8bb0\u5f55',
        desc: '\u5386\u53f2\u7f34\u8d39\u6d41\u6c34',
        meta: '\u5bf9\u8d26\u66f4\u65b9\u4fbf',
      },
      {
        key: 'notice',
        badge: '\u544a',
        title: '\u793e\u533a\u516c\u544a',
        desc: '\u67e5\u770b\u6700\u65b0\u7269\u4e1a\u901a\u77e5',
        meta: '\u70ed\u70b9\u516c\u544a\u76f4\u8fbe\u4e1a\u4e3b',
      },
    ]
  },

  async refreshPage() {
    if (!api.getToken()) {
      this.setData({
        hasLogin: false,
        loading: false,
        property: null,
        propertySummary: '',
        overviewCards: [],
        quickServices: createGuestServices(),
        latestNotices: [],
        recentWorkOrders: [],
      })
      return
    }

    this.setData({ loading: true, hasLogin: true })

    try {
      const bundles = await Promise.all([
        ownerHome.loadOwnerHome(),
        ownerHome.loadOwnerWorkOrders(),
      ])
      const homeBundle = bundles[0]
      const workOrderBundle = bundles[1]

      const property = homeBundle.property
      const propertySummary = property
        ? `${property.buildingName} ${property.unitNo} ${property.roomNo}`
        : '\u6682\u672a\u7ed1\u5b9a\u623f\u5c4b'

      const activeCount = workOrderBundle.activeCount

      this.setData({
        loading: false,
        hasLogin: true,
        property,
        propertySummary,
        overviewCards: this.buildOverviewCards(homeBundle, activeCount),
        quickServices: this.buildQuickServices(homeBundle, activeCount),
        latestNotices: homeBundle.latestNotices.slice(0, 3),
        recentWorkOrders: workOrderBundle.workOrders.slice(0, 3),
      })
    } catch (error) {
      api.clearToken()
      this.setData({
        loading: false,
        hasLogin: false,
        property: null,
        propertySummary: '',
        overviewCards: [],
        quickServices: createGuestServices(),
        latestNotices: [],
        recentWorkOrders: [],
      })

      if (error && error.statusCode === 401) {
        return
      }

      wx.showToast({
        title: this.data.ui.loginExpired,
        icon: 'none',
      })
    }
  },

  handleLoginInput(event) {
    const field = event.currentTarget.dataset.field
    const value = event.detail.value
    this.setData({
      [`loginForm.${field}`]: value,
    })
  },

  fillDemoAccount() {
    this.setData({
      loginForm: {
        username: 'owner01',
        password: 'owner123',
      },
    })
  },

  async loginDemoOwner() {
    this.setData({ loading: true })

    try {
      const res = await api.loginOwner(this.data.loginForm)
      api.saveToken(res.data.accessToken)
      await this.refreshPage()
      wx.showToast({
        title: this.data.ui.loginSuccess,
        icon: 'success',
      })
    } catch (error) {
      this.setData({ loading: false })
      wx.showToast({
        title: error && error.message ? error.message : this.data.ui.loginFail,
        icon: 'none',
      })
    }
  },

  logout() {
    api.clearToken()
    this.setData({
      hasLogin: false,
      property: null,
      propertySummary: '',
      overviewCards: [],
      quickServices: createGuestServices(),
      latestNotices: [],
      recentWorkOrders: [],
    })
  },

  handleServiceTap(e) {
    const key = e.currentTarget.dataset.key

    if (key === 'bills') {
      wx.reLaunch({
        url: '/pages/bills/index',
      })
      return
    }

    if (key === 'repair') {
      wx.reLaunch({
        url: '/pages/work-orders/index',
      })
      return
    }

    if (key === 'records') {
      wx.navigateTo({
        url: '/pages/payment-records/index',
      })
      return
    }

    this.openLatestNotice()
  },

  openLatestNotice() {
    if (!this.data.latestNotices.length) {
      wx.showToast({
        title: this.data.ui.noNoticeTitle,
        icon: 'none',
      })
      return
    }

    ownerHome.saveCurrentNotice(this.data.latestNotices[0])
    wx.navigateTo({
      url: '/pages/notice-detail/index',
    })
  },

  openRegisterPage() {
    wx.navigateTo({
      url: '/pages/register/index',
    })
  },

  openNoticeDetail(e) {
    const notice = this.data.latestNotices[e.currentTarget.dataset.index]

    if (!notice) {
      return
    }

    ownerHome.saveCurrentNotice(notice)
    wx.navigateTo({
      url: '/pages/notice-detail/index',
    })
  },
})
