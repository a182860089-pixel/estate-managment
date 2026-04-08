const api = require('../../utils/api.js')
const ownerHome = require('../../utils/owner-home.js')

const ui = {
  pageTag: '\u793e\u533a\u5f00\u53d1\u4ecb\u7ecd',
  pageTitle: '\u5e78\u798f\u91cc\u667a\u6167\u793e\u533a',
  pageDesc: '\u793e\u533a\u91c7\u7528\u82b1\u56ed\u5f0f\u666f\u89c2\u5e03\u5c40\u4e0e\u4eba\u8f66\u5206\u6d41\u52a8\u7ebf\uff0c\u56f4\u7ed5\u5f52\u5bb6\u793c\u5e8f\u3001\u4eb2\u5b50\u4f11\u95f2\u4e0e\u4fbf\u6c11\u670d\u52a1\u6253\u9020\u8212\u9002\u5b9c\u5c45\u4f4f\u533a\u3002',
  pageCaption: '\u5df2\u63a5\u5165\u5728\u7ebf\u7f34\u8d39\u3001\u62a5\u4e8b\u62a5\u4fee\u3001\u793e\u533a\u516c\u544a\u4e0e\u667a\u6167\u7269\u4e1a\u670d\u52a1\uff0c\u4e1a\u4e3b\u53ef\u5728\u5c0f\u7a0b\u5e8f\u5185\u4e00\u7ad9\u5f0f\u529e\u7406\u65e5\u5e38\u4e8b\u52a1\u3002',
  detailTitle: '\u6211\u7684\u623f\u5c4b\u4fe1\u606f',
  detailDesc: '\u5f53\u524d\u7ed1\u5b9a\u623f\u5c4b\u548c\u4e1a\u4e3b\u6863\u6848',
  propertyCode: '\u623f\u5c4b\u7f16\u53f7',
  propertyArea: '\u5efa\u7b51\u9762\u79ef',
  ownerName: '\u4e1a\u4e3b\u59d3\u540d',
  ownerPhone: '\u8054\u7cfb\u7535\u8bdd',
  parkingTitle: '\u4e13\u5c5e\u8f66\u4f4d',
  parkingNo: '\u8f66\u4f4d\u7f16\u53f7',
  parkingArea: '\u6240\u5728\u533a\u57df',
  parkingLocation: '\u4f4d\u7f6e\u8bf4\u660e',
  parkingHint: '\u9a7e\u8f66\u8fdb\u5165\u5730\u4e0b\u8f66\u5e93\u540e\uff0c\u53ef\u6309\u5bf9\u5e94\u6807\u8bc6\u76f4\u63a5\u5bfb\u627e\u3002',
  areaUnit: '\u33a1',
  unpaidBills: '\u5f85\u7f34\u8d26\u5355',
  unpaidAmount: '\u5f85\u7f34\u91d1\u989d',
  activeOrders: '\u5904\u7406\u4e2d\u5de5\u5355',
  noticeTitle: '\u5c0f\u533a\u901a\u77e5',
  noticeDesc: '\u7269\u4e1a\u6700\u65b0\u516c\u544a\u548c\u6d3b\u52a8\u63d0\u9192',
  serviceTitle: '\u7269\u4e1a\u670d\u52a1\u4e2d\u5fc3',
  serviceDesc: '\u7ebf\u4e0b\u670d\u52a1\u70b9\u548c\u4fbf\u6c11\u63d0\u793a',
  actionRepair: '\u53bb\u62a5\u4fee',
  actionBills: '\u53bb\u7f34\u8d39',
  actionNotice: '\u516c\u544a\u8be6\u60c5',
  emptyNoticeTitle: '\u6682\u65e0\u516c\u544a',
  emptyNoticeDesc: '\u6709\u65b0\u7684\u793e\u533a\u901a\u77e5\u65f6\uff0c\u4f1a\u4f18\u5148\u5728\u8fd9\u91cc\u5c55\u793a\u3002',
  addressHint: '\u5f85\u7f34\uff0c\u53ef\u4ece\u672c\u9875\u76f4\u63a5\u524d\u5f80\u7f34\u8d39\u6216\u62a5\u4fee\u3002',
  noPhone: '\u672a\u767b\u8bb0',
}

const parkingMap = {
  'A-1-101': {
    spotNo: 'B1-027',
    area: '\u5730\u4e0b\u8f66\u5e93 B1 \u533a',
    location: '1 \u5355\u5143\u7535\u68af\u5385\u4e1c\u4fa7\uff0c\u9760\u8fd1\u56de\u5bb6\u901a\u9053',
  },
  'A-1-102': {
    spotNo: 'B1-031',
    area: '\u5730\u4e0b\u8f66\u5e93 B1 \u533a',
    location: '1 \u5355\u5143\u8f66\u884c\u9053\u5357\u4fa7\uff0c\u9760\u8fd1\u7269\u4e1a\u670d\u52a1\u901a\u9053',
  },
  'B-2-201': {
    spotNo: 'B2-118',
    area: '\u5730\u4e0b\u8f66\u5e93 B2 \u533a',
    location: '2 \u5355\u5143\u6d88\u9632\u901a\u9053\u5317\u4fa7\uff0c\u4e34\u8fd1 2 \u53f7\u697c\u5165\u53e3',
  },
}

const heroHighlights = [
  {
    title: '\u82b1\u56ed\u4f4f\u533a',
    value: '\u4e2d\u5fc3\u666f\u89c2\u4e0e\u4f11\u95f2\u6d3b\u52a8\u7a7a\u95f4',
  },
  {
    title: '24H \u7269\u4e1a',
    value: '\u5b89\u9632\u5de1\u68c0\u3001\u7ba1\u5bb6\u54cd\u5e94\u4e0e\u79e9\u5e8f\u7ef4\u62a4',
  },
  {
    title: '\u667a\u6167\u670d\u52a1',
    value: '\u7f34\u8d39\u3001\u62a5\u4fee\u4e0e\u516c\u544a\u901a\u77e5\u4e00\u7ad9\u89e6\u8fbe',
  },
]

const serviceRows = [
  {
    title: '\u7269\u4e1a\u670d\u52a1\u4e2d\u5fc3',
    value: '\u5e78\u798f\u91cc 1 \u53f7\u697c\u4e00\u5c42\u5927\u5802\u65c1',
  },
  {
    title: '\u670d\u52a1\u65f6\u95f4',
    value: '\u6bcf\u65e5 08:30 - 20:30',
  },
  {
    title: '\u8054\u7cfb\u7535\u8bdd',
    value: '021-63192301',
  },
  {
    title: '\u6e29\u99a8\u63d0\u793a',
    value: '\u516c\u533a\u5de1\u68c0\u4e0e\u7535\u68af\u4fdd\u517b\u4fe1\u606f\u4f1a\u901a\u8fc7\u516c\u544a\u5b9e\u65f6\u53d1\u5e03\u3002',
  },
]

Page({
  data: {
    ui,
    currencySymbol: '\uffe5',
    property: null,
    parkingInfo: null,
    activeCount: 0,
    unpaidBillCount: 0,
    unpaidAmountText: '0.00',
    latestNotices: [],
    heroHighlights,
    serviceRows,
  },

  onShow() {
    this.loadPage()
  },

  buildParkingInfo(property) {
    if (!property || !property.propertyCode) {
      return {
        spotNo: '\u5f85\u5206\u914d',
        area: '\u672a\u767b\u8bb0',
        location: '\u5f53\u524d\u672a\u914d\u7f6e\u8f66\u4f4d\u6863\u6848\uff0c\u53ef\u8054\u7cfb\u7269\u4e1a\u4e2d\u5fc3\u67e5\u8be2\u3002',
      }
    }

    if (parkingMap[property.propertyCode]) {
      return parkingMap[property.propertyCode]
    }

    return {
      spotNo: 'B1-0' + String(property.roomNo || '01'),
      area: '\u5730\u4e0b\u8f66\u5e93\u5c31\u8fd1\u5206\u533a',
      location: `${property.buildingName || ''} ${property.unitNo || ''} \u5c31\u8fd1\u8f66\u4f4d\u5206\u533a\uff0c\u53ef\u6309\u73b0\u573a\u8f66\u4f4d\u6807\u8bc6\u5bfb\u627e\u3002`,
    }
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
        ownerHome.loadOwnerWorkOrders(),
      ])
      const homeBundle = bundles[0]
      const workOrderBundle = bundles[1]

      this.setData({
        property: homeBundle.property,
        parkingInfo: this.buildParkingInfo(homeBundle.property),
        activeCount: workOrderBundle.activeCount,
        unpaidBillCount: homeBundle.unpaidBillCount,
        unpaidAmountText: homeBundle.unpaidAmountText,
        latestNotices: homeBundle.latestNotices.slice(0, 3),
      })
    } catch (error) {
      this.setData({
        property: null,
        parkingInfo: null,
        activeCount: 0,
        unpaidBillCount: 0,
        unpaidAmountText: '0.00',
        latestNotices: [],
      })

      if (error && error.statusCode === 401) {
        return
      }

      wx.showToast({
        title: '\u5c0f\u533a\u4fe1\u606f\u52a0\u8f7d\u5931\u8d25',
        icon: 'none',
      })
    }
  },

  goBills() {
    wx.reLaunch({
      url: '/pages/bills/index',
    })
  },

  goRepairs() {
    wx.reLaunch({
      url: '/pages/work-orders/index',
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
