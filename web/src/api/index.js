import axios from 'axios'

const api = axios.create({
  baseURL: '/api/attractions',
  timeout: 10000
})

// 请求拦截器：为写操作自动带上 token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('admin_token')
  if (token && ['post', 'put', 'delete', 'patch'].includes(config.method)) {
    config.headers = config.headers || {}
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

// 响应拦截器：遇到 401 统一提示
api.interceptors.response.use(
  res => res,
  err => {
    if (err.response && err.response.status === 401) {
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_user')
      alert('登录已过期或权限不足，请重新登录')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export function getOverviewStats() {
  return api.get('/stats')
}

export function getProvinceCount() {
  return api.get('/provinces')
}

export function getProvinceAvgPrice() {
  return api.get('/province-avg-price')
}

export function getPriceDistribution() {
  return api.get('/price-distribution')
}

export function getStarDistribution() {
  return api.get('/star-distribution')
}

export function getTopSales(limit = 10) {
  return api.get('/top-sales', { params: { limit } })
}

export function getScorePrice(limit = 200) {
  return api.get('/score-price', { params: { limit } })
}

export function getMapData() {
  return api.get('/map')
}

export function getFreeStats() {
  return api.get('/free-stats')
}

export function getList(keyword, page = 1, size = 20) {
  return api.get('/list', { params: { keyword, page, size } })
}

export function getById(id) {
  return api.get(`/${id}`)
}

export function createAttraction(data) {
  return api.post('', data)
}

export function updateAttraction(id, data) {
  return api.put(`/${id}`, data)
}

export function deleteAttraction(id) {
  return api.delete(`/${id}`)
}
