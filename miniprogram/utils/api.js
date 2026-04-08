const DEFAULT_BASE_URL = 'http://192.168.5.8:8080/api'
const BASE_URL_KEY = 'smart-community-base-url'
const TOKEN_KEY = 'smart-community-owner-token'
const LEGACY_BASE_URLS = [
  'http://192.168.5.11:8080/api',
  'http://192.168.88.130:8080/api',
]
const FALLBACK_BASE_URLS = [
  DEFAULT_BASE_URL,
  'http://127.0.0.1:8080/api',
  'http://localhost:8080/api',
]

let authRedirecting = false

function getBaseUrl() {
  const storedBaseUrl = wx.getStorageSync(BASE_URL_KEY)

  if (!storedBaseUrl) {
    return DEFAULT_BASE_URL
  }

  if (LEGACY_BASE_URLS.indexOf(storedBaseUrl) !== -1) {
    wx.removeStorageSync(BASE_URL_KEY)
    return DEFAULT_BASE_URL
  }

  return storedBaseUrl
}

function buildCandidateBaseUrls() {
  const candidates = []
  const storedBaseUrl = wx.getStorageSync(BASE_URL_KEY)

  ;[storedBaseUrl, DEFAULT_BASE_URL].concat(FALLBACK_BASE_URLS).forEach((baseUrl) => {
    if (!baseUrl) {
      return
    }

    if (candidates.indexOf(baseUrl) === -1) {
      candidates.push(baseUrl)
    }
  })

  return candidates
}

function shouldRetryStatusCode(statusCode) {
  return statusCode === 502 || statusCode === 503 || statusCode === 504
}

function normalizeFailurePayload(payload, statusCode) {
  if (payload) {
    if (typeof payload === 'object') {
      if (!payload.statusCode) {
        payload.statusCode = statusCode
      }
      return payload
    }

    return {
      message: String(payload),
      statusCode: statusCode,
    }
  }

  return {
    message: 'Request failed',
    statusCode: statusCode,
  }
}

function doRequest(baseUrl, options, headers) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${baseUrl}${options.url}`,
      method: options.method || 'GET',
      data: options.data,
      header: headers,
      success(res) {
        resolve(res)
      },
      fail(error) {
        reject(error)
      },
    })
  })
}

function requestWithFallback(candidates, index, options, headers) {
  const baseUrl = candidates[index]

  return doRequest(baseUrl, options, headers)
    .then((res) => {
      if (res.statusCode === 401) {
        handleUnauthorized(res.data)
        return Promise.reject({
          statusCode: 401,
          message: res.data && res.data.message ? res.data.message : 'Unauthorized',
          handled: true,
        })
      }

      if (res.statusCode >= 200 && res.statusCode < 300) {
        setBaseUrl(baseUrl)
        return res.data
      }

      if (shouldRetryStatusCode(res.statusCode) && index < candidates.length - 1) {
        return requestWithFallback(candidates, index + 1, options, headers)
      }

      return Promise.reject(normalizeFailurePayload(res.data, res.statusCode))
    })
    .catch((error) => {
      if (error && error.handled) {
        return Promise.reject(error)
      }

      if (error && error.statusCode && !shouldRetryStatusCode(error.statusCode)) {
        return Promise.reject(error)
      }

      if (index < candidates.length - 1) {
        return requestWithFallback(candidates, index + 1, options, headers)
      }

      return Promise.reject(error)
    })
}

function request(options) {
  const token = wx.getStorageSync(TOKEN_KEY)
  const headers = {
    'Content-Type': 'application/json',
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  if (options.header) {
    Object.keys(options.header).forEach((key) => {
      headers[key] = options.header[key]
    })
  }

  return requestWithFallback(buildCandidateBaseUrls(), 0, options, headers)
}

function handleUnauthorized(payload) {
  clearToken()

  if (authRedirecting) {
    return
  }

  authRedirecting = true
  wx.showToast({
    title:
      payload && payload.message
        ? payload.message
        : '\u767b\u5f55\u72b6\u6001\u5df2\u5931\u6548\uff0c\u8bf7\u91cd\u65b0\u767b\u5f55',
    icon: 'none',
    duration: 1800,
  })

  setTimeout(() => {
    wx.reLaunch({
      url: '/pages/index/index',
    })

    setTimeout(() => {
      authRedirecting = false
    }, 400)
  }, 150)
}

function saveToken(token) {
  wx.setStorageSync(TOKEN_KEY, token)
}

function clearToken() {
  wx.removeStorageSync(TOKEN_KEY)
}

function getToken() {
  return wx.getStorageSync(TOKEN_KEY)
}

function setBaseUrl(baseUrl) {
  wx.setStorageSync(BASE_URL_KEY, baseUrl)
}

function clearBaseUrl() {
  wx.removeStorageSync(BASE_URL_KEY)
}

function loginDemoOwner() {
  return loginOwner({
    username: 'owner01',
    password: 'owner123',
  })
}

function loginOwner(payload) {
  return request({
    url: '/auth/login',
    method: 'POST',
    data: payload,
  })
}

function registerOwner(payload) {
  return request({
    url: '/auth/register/owner',
    method: 'POST',
    data: payload,
  })
}

function fetchPublicPropertyOptions() {
  return request({
    url: '/common/property-options',
    method: 'GET',
  })
}

module.exports = {
  DEFAULT_BASE_URL,
  BASE_URL_KEY,
  TOKEN_KEY,
  request,
  saveToken,
  clearToken,
  getToken,
  getBaseUrl,
  setBaseUrl,
  clearBaseUrl,
  handleUnauthorized,
  loginOwner,
  loginDemoOwner,
  registerOwner,
  fetchPublicPropertyOptions,
}
