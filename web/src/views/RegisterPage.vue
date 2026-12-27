<template>
  <div class="auth-page">
    <div class="auth-card">
      <h1 class="auth-title">管理员注册</h1>
      <p class="auth-subtitle">首次使用请先注册管理员账号</p>

      <div class="form-group">
        <label>用户名</label>
        <input
          v-model="form.username"
          class="auth-input"
          placeholder="至少3个字符"
          @keyup.enter="doRegister"
        />
      </div>

      <div class="form-group">
        <label>密码</label>
        <input
          v-model="form.password"
          type="password"
          class="auth-input"
          placeholder="至少4个字符"
          @keyup.enter="doRegister"
        />
      </div>

      <div class="form-group">
        <label>
          流动密钥
          <span class="hint">（请在 IDEA 控制台查看）</span>
        </label>
        <input
          v-model="form.secret"
          class="auth-input"
          placeholder="请输入启动时控制台打印的密钥"
          @keyup.enter="doRegister"
        />
        <div class="secret-tip" v-if="autoSecret">
          已自动获取密钥：<code>{{ autoSecret }}</code>
        </div>
      </div>

      <button class="auth-btn" @click="doRegister" :disabled="loading">
        {{ loading ? '注册中...' : '注册' }}
      </button>

      <div class="auth-footer">
        已有账号？<router-link to="/login">直接登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { register, getSecretKey } from '../api/auth'

const router = useRouter()
const loading = ref(false)
const autoSecret = ref('')
const form = ref({ username: '', password: '', secret: '' })

// 页面加载时自动获取流动密钥
onMounted(async () => {
  try {
    const res = await getSecretKey()
    if (res.data && res.data.secret) {
      autoSecret.value = res.data.secret
      form.value.secret = res.data.secret
    }
  } catch (e) {
    console.warn('自动获取密钥失败，请手动查看 IDEA 控制台')
  }
})

async function doRegister() {
  if (!form.value.username.trim() || !form.value.password || !form.value.secret) {
    alert('请填写完整信息')
    return
  }
  loading.value = true
  try {
    const res = await register(form.value)
    if (res.data.success) {
      alert('注册成功，请登录')
      router.push('/login')
    } else {
      alert(res.data.message || '注册失败')
    }
  } catch (e) {
    console.error(e)
    alert('注册失败，请检查后端服务')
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
  max-width: 420px;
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
.hint {
  color: #64748b;
  font-size: 12px;
  margin-left: 4px;
}

.secret-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #10b981;
}
.secret-tip code {
  background: rgba(16,185,129,0.1);
  padding: 2px 6px;
  border-radius: 4px;
  font-family: monospace;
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
