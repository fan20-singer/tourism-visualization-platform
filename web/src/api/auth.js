import axios from 'axios'

const authApi = axios.create({
  baseURL: '/api/auth',
  timeout: 10000
})

// 获取流动密钥
export function getSecretKey() {
  return authApi.get('/secret')
}

// 注册
export function register(data) {
  return authApi.post('/register', data)
}

// 登录
export function login(data) {
  return authApi.post('/login', data)
}

// 验证 token
export function verifyToken() {
  const token = localStorage.getItem('admin_token')
  if (!token) return Promise.resolve({ data: { valid: false } })
  return authApi.get('/verify', {
    headers: { Authorization: 'Bearer ' + token }
  })
}
