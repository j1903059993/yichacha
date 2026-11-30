// H5 环境走同域 /api（由 Nginx 或 Vite 代理）；微信小程序可通过环境变量 VITE_API_BASE 指定 HTTPS 域名
const API_BASE = import.meta.env.VITE_API_BASE || '/api'

export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

export function getToken(): string {
  return uni.getStorageSync('ycc_mobile_token') || ''
}

export function request<T = unknown>(options: {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: Record<string, unknown>
}): Promise<T> {
  const token = getToken()
  return new Promise((resolve, reject) => {
    uni.request({
      url: API_BASE + options.url,
      method: options.method || 'GET',
      data: options.data,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {})
      },
      success: (res) => {
        const body = res.data as ApiResult<T>
        if (body && body.code === 0) {
          resolve(body.data)
          return
        }
        if (body && body.code === 401) {
          uni.removeStorageSync('ycc_mobile_token')
          uni.removeStorageSync('ycc_mobile_user')
          uni.reLaunch({ url: '/pages/login/index' })
        }
        const msg = body?.message || '请求失败'
        uni.showToast({ title: msg, icon: 'none' })
        reject(new Error(msg))
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请检查连接', icon: 'none' })
        reject(err)
      }
    })
  })
}

export function uploadImageFile(filePath: string): Promise<string> {
  const token = getToken()
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: API_BASE + '/upload/image',
      filePath,
      name: 'file',
      header: token ? { Authorization: `Bearer ${token}` } : {},
      success: (res) => {
        try {
          const body = JSON.parse(res.data) as ApiResult<{ url: string }>
          if (body.code === 0 && body.data?.url) {
            resolve(body.data.url)
            return
          }
          uni.showToast({ title: body.message || '图片上传失败', icon: 'none' })
          reject(new Error(body.message || '图片上传失败'))
        } catch (e) {
          reject(e)
        }
      },
      fail: (err) => {
        uni.showToast({ title: '图片上传失败', icon: 'none' })
        reject(err)
      }
    })
  })
}
