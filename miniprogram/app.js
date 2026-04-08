App({
  onLaunch() {
    const logs = wx.getStorageSync('logs') || []
    logs.unshift(Date.now())
    wx.setStorageSync('logs', logs)

    // The root miniprogram is still a local demo shell.
    // Avoid calling wx.login in DevTools before real backend auth is wired.
  },

  globalData: {
    userInfo: null,
  },
})
