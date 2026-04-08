const api = require('../../utils/api.js')

const ui = {
  title: '业主注册申请',
  subtitle: '提交基础信息后，等待管理员审核通过再登录业主端。',
  fieldUsername: '用户名',
  fieldPassword: '密码',
  fieldDisplayName: '业主姓名',
  fieldPhone: '联系电话',
  fieldPropertyCode: '房屋编码',
  usernamePlaceholder: '请设置登录用户名',
  passwordPlaceholder: '请设置登录密码',
  displayNamePlaceholder: '请输入真实姓名',
  phonePlaceholder: '请输入手机号',
  propertyCodePlaceholder: '如 A-1-101',
  propertyPickerTitle: '从房屋编码列表中选择',
  propertyPickerPlaceholder: '请选择房屋编码',
  propertyHint: '如果列表里没有，也可以手动输入房屋编码，管理员会按编码审核。',
  popularTitle: '可选房屋编码',
  submitText: '提交业主注册申请',
  successTitle: '申请已提交',
  successContent: '业主注册申请已提交，请等待管理员审核通过后再登录。',
  loadFail: '房屋编码加载失败，请稍后重试',
  fillAll: '请先完整填写注册信息',
  noPropertyOptions: '暂无房屋编码数据',
}

function formatPropertyOption(option) {
  return {
    propertyCode: option.propertyCode,
    displayLabel: option.displayLabel || `${option.buildingName} ${option.unitNo} ${option.roomNo}`,
    ownerName: option.ownerName || '',
    shortLabel: `${option.propertyCode}  ${option.displayLabel || ''}`.trim(),
  }
}

Page({
  data: {
    ui,
    loading: false,
    propertyLoading: false,
    form: {
      username: '',
      password: '',
      displayName: '',
      phone: '',
      linkedPropertyCode: '',
    },
    propertyOptions: [],
    propertyOptionLabels: [],
    selectedPropertyIndex: -1,
  },

  onLoad() {
    this.loadPropertyOptions()
  },

  async loadPropertyOptions() {
    this.setData({ propertyLoading: true })

    try {
      const res = await api.fetchPublicPropertyOptions()
      const propertyOptions = (res.data || []).map(formatPropertyOption)
      this.setData({
        propertyLoading: false,
        propertyOptions,
        propertyOptionLabels: propertyOptions.map((item) => item.shortLabel),
      })
    } catch (error) {
      this.setData({ propertyLoading: false })
      wx.showToast({
        title: ui.loadFail,
        icon: 'none',
      })
    }
  },

  handleInput(event) {
    const field = event.currentTarget.dataset.field
    const value = event.detail.value
    this.setData({
      [`form.${field}`]: value,
    })

    if (field === 'linkedPropertyCode') {
      const index = this.data.propertyOptions.findIndex((item) => item.propertyCode === value.trim())
      this.setData({
        selectedPropertyIndex: index,
      })
    }
  },

  handlePropertyChange(event) {
    const selectedPropertyIndex = Number(event.detail.value)
    const selected = this.data.propertyOptions[selectedPropertyIndex]

    this.setData({
      selectedPropertyIndex,
      'form.linkedPropertyCode': selected ? selected.propertyCode : '',
    })
  },

  chooseQuickProperty(event) {
    const propertyCode = event.currentTarget.dataset.code
    const selectedPropertyIndex = this.data.propertyOptions.findIndex((item) => item.propertyCode === propertyCode)

    this.setData({
      selectedPropertyIndex,
      'form.linkedPropertyCode': propertyCode,
    })
  },

  async submitRegistration() {
    if (this.data.loading) {
      return
    }

    const form = this.data.form
    if (!form.username || !form.password || !form.displayName || !form.phone || !form.linkedPropertyCode) {
      wx.showToast({
        title: ui.fillAll,
        icon: 'none',
      })
      return
    }

    this.setData({ loading: true })

    try {
      await api.registerOwner(form)
      wx.showModal({
        title: ui.successTitle,
        content: ui.successContent,
        showCancel: false,
        success: () => {
          wx.navigateBack()
        },
      })
    } catch (error) {
      wx.showToast({
        title: error && error.message ? error.message : '注册申请提交失败',
        icon: 'none',
        duration: 2200,
      })
    } finally {
      this.setData({ loading: false })
    }
  },
})
