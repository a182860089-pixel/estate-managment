const NAV_ITEMS = [
  {
    key: 'repair',
    label: '\u62a5\u4fee',
    path: '/pages/work-orders/index',
    glyph: '\u4fee',
  },
  {
    key: 'bills',
    label: '\u7f34\u8d39',
    path: '/pages/bills/index',
    glyph: '\u8d39',
  },
  {
    key: 'home',
    label: '\u9996\u9875',
    path: '/pages/index/index',
    glyph: '\u9996',
    center: true,
  },
  {
    key: 'community',
    label: '\u5c0f\u533a',
    path: '/pages/community/index',
    glyph: '\u533a',
  },
  {
    key: 'profile',
    label: '\u6211\u7684',
    path: '/pages/profile/index',
    glyph: '\u6211',
  },
]

Component({
  properties: {
    activeKey: {
      type: String,
      value: 'home',
      observer: 'syncItems',
    },
  },

  data: {
    items: [],
  },

  lifetimes: {
    attached() {
      this.syncItems(this.properties.activeKey)
    },
  },

  methods: {
    syncItems(activeKey) {
      this.setData({
        items: NAV_ITEMS.map((item) => {
          return Object.assign({}, item, {
            active: item.key === activeKey,
          })
        }),
      })
    },

    handleTap(e) {
      const dataset = e.currentTarget.dataset || {}
      const key = dataset.key
      const path = dataset.path

      if (!path || key === this.properties.activeKey) {
        return
      }

      wx.reLaunch({
        url: path,
      })
    },
  },
})
