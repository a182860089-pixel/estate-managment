const api = require('../../utils/api.js')
const ownerHome = require('../../utils/owner-home.js')

const SUPPORT_PHONE = '02163192301'

const ui = {
  heroTag: '\u7269\u4e1a\u670d\u52a1\u4e2d\u5fc3',
  heroTitle: '\u6211\u7684\u7269\u4e1a\u670d\u52a1',
  heroDesc: '\u53ef\u4ece\u8fd9\u91cc\u5feb\u901f\u8fdb\u5165\u5de5\u5355\u8ddf\u8fdb\u3001\u7f34\u8d39\u8bb0\u5f55\u548c\u7269\u4e1a\u8054\u7cfb\u4fe1\u606f\u3002',
  statHouse: '\u6211\u7684\u623f\u5c4b',
  statBills: '\u5f85\u7f34\u8d26\u5355',
  statOrders: '\u5de5\u5355\u8fdb\u5ea6',
  sectionTitle: '\u5e38\u7528\u529f\u80fd',
  sectionDesc: '\u66f4\u50cf\u7269\u4e1a\u4e1a\u4e3b\u7aef\u7684\u5e38\u7528\u5165\u53e3',
  menuOrders: '\u6211\u7684\u62a5\u4fee/\u6295\u8bc9',
  menuRecords: '\u7f34\u8d39\u8bb0\u5f55',
  menuVersion: '\u5f53\u524d\u7248\u672c',
  menuAbout: '\u5173\u4e8e\u6211\u4eec',
  menuPhone: '\u6280\u672f\u652f\u6301\u7535\u8bdd',
  menuLogout: '\u9000\u51fa\u767b\u5f55',
  aboutTitle: '\u5173\u4e8e\u667a\u6167\u793e\u533a',
  aboutContent: '\u667a\u6167\u793e\u533a\u4e1a\u4e3b\u7aef\u7528\u4e8e\u63d0\u4f9b\u5728\u7ebf\u7f34\u8d39\u3001\u62a5\u4e8b\u62a5\u4fee\u3001\u793e\u533a\u516c\u544a\u548c\u623f\u5c4b\u4fe1\u606f\u67e5\u770b\u670d\u52a1\u3002',
}

Page({
  data: {
    ui,
    avatarText: '\u4e1a',
    ownerName: '\u4e1a\u4e3b',
    propertySummary: '',
    stats: [],
    menus: [],
  },

  onShow() {
    this.loadPage()
  },

  buildMenus() {
    return [
      {
        key: 'orders',
        title: this.data.ui.menuOrders,
        value: '',
      },
      {
        key: 'records',
        title: this.data.ui.menuRecords,
        value: '',
      },
      {
        key: 'version',
        title: this.data.ui.menuVersion,
        value: 'v1.0.0',
      },
      {
        key: 'about',
        title: this.data.ui.menuAbout,
        value: '',
      },
      {
        key: 'phone',
        title: this.data.ui.menuPhone,
        value: '021-63192301',
      },
      {
        key: 'logout',
        title: this.data.ui.menuLogout,
        value: '',
      },
    ]
  },

  async loadPage() {
    if (!api.getToken()) {
      wx.reLaunch({
        url: '/pages/index/index',
      })
      return
    }

    try {
      const bundles = await Promise.all([
        ownerHome.loadOwnerHome(),
        ownerHome.loadOwnerBills(),
        ownerHome.loadOwnerWorkOrders(),
      ])
      const homeBundle = bundles[0]
      const billBundle = bundles[1]
      const workOrderBundle = bundles[2]

      const property = homeBundle.property || {}
      const ownerName = property.ownerName || '\u4e1a\u4e3b'
      const propertySummary = property.propertyCode
        ? `${property.buildingName} ${property.unitNo} ${property.roomNo}`
        : '\u6682\u672a\u7ed1\u5b9a\u623f\u5c4b'

      this.setData({
        avatarText: ownerName.slice(0, 1),
        ownerName,
        propertySummary,
        stats: [
          {
            key: 'house',
            value: '1',
            label: this.data.ui.statHouse,
          },
          {
            key: 'bills',
            value: String(billBundle.unpaidCount),
            label: this.data.ui.statBills,
          },
          {
            key: 'orders',
            value: String(workOrderBundle.activeCount),
            label: this.data.ui.statOrders,
          },
        ],
        menus: this.buildMenus(),
      })
    } catch (error) {
      this.setData({
        avatarText: '\u4e1a',
        ownerName: '\u4e1a\u4e3b',
        propertySummary: '',
        stats: [],
        menus: [],
      })

      if (error && error.statusCode === 401) {
        return
      }

      wx.showToast({
        title: '\u4e2a\u4eba\u4fe1\u606f\u52a0\u8f7d\u5931\u8d25',
        icon: 'none',
      })
    }
  },

  handleMenuTap(e) {
    const key = e.currentTarget.dataset.key

    if (key === 'orders') {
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

    if (key === 'about') {
      wx.showModal({
        title: this.data.ui.aboutTitle,
        content: this.data.ui.aboutContent,
        showCancel: false,
      })
      return
    }

    if (key === 'phone') {
      wx.makePhoneCall({
        phoneNumber: SUPPORT_PHONE,
      })
      return
    }

    if (key === 'logout') {
      api.clearToken()
      wx.reLaunch({
        url: '/pages/index/index',
      })
    }
  },
})
