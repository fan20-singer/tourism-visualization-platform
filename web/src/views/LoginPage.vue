<template>
  <div class="auth-page">
    <div class="auth-card">
      <h1 class="auth-title">管理员登录</h1>
      <p class="auth-subtitle">数据管理平台</p>

      <div class="form-group">
        <label>用户名</label>
        <input
          v-model="form.username"
          class="auth-input"
          placeholder="请输入用户名"
          @keyup.enter="doLogin"
        />
      </div>

      <div class="form-group">
        <label>密码</label>
        <input
          v-model="form.password"
          type="password"
          class="auth-input"
          placeholder="请输入密码"
          @keyup.enter="doLogin"
        />
      </div>

      <button class="auth-btn" @click="doLogin" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>

      <div class="auth-footer">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'

const router = useRouter()
const loading = ref(false)
const form = ref({ username: '', password: '' })

async function doLogin() {
  if (!form.value.username.trim() || !form.value.password) {
    alert('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await login(form.value)
    if (res.data.success) {
      localStorage.setItem('admin_token', res.data.token)
      localStorage.setItem('admin_user', res.data.username)
      alert('登录成功')
      router.push('/admin')
    } else {
      alert(res.data.message || '登录失败')
    }
  } catch (e) {
    console.error(e)
    alert('登录失败，请检查后端服务')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0b1121;
  padding: 24px;
}

.auth-card {
  width: 100%;
  max-width: 400px;
  background: #111827;
  border: 1px solid #1e293b;
  border-radius: 16px;
  padding: 40px 32px;
  box-shadow: 0 20px 40px rgba(0,0,0,0.4);
}

.auth-title {
  font-size: 24px;
  font-weight: 700;
  color: #e2e8f0;
  text-align: center;
  margin-bottom: 6px;
}

.auth-subtitle {
  font-size: 14px;
  color: #64748b;
  text-align: center;
  margin-bottom: 28px;
}

.form-group {
  margin-bottom: 18px;
}
.form-group label {
  display: block;
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 6px;
}

.auth-input {
  width: 100%;
  padding: 10px 14px;
  background: #0f172a;
  border: 1px solid #1e293b;
  border-radius: 8px;
  color: #e2e8f0;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}
.auth-input:focus {
  border-color: #3b82f6;
}

.auth-btn {
  width: 100%;
  padding: 12px;
  background: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 8px;
  transition: opacity 0.2s;
}
.auth-btn:hover { opacity: 0.9; }
.auth-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.auth-footer {
  margin-top: 20px;
  text-align: center;
  font-size: 13px;
  color: #64748b;
}
.auth-footer a {
  color: #3b82f6;
  text-decoration: none;
}
.auth-footer a:hover {
  text-decoration: underline;
}
</style>
