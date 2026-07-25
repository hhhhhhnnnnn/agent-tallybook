<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { User, Lock } from '@element-plus/icons-vue'

const auth = useAuthStore()
const router = useRouter()

const isRegister = ref(false)
const form = ref({ username: '', password: '', confirmPassword: '' })
const loading = ref(false)
const error = ref('')

async function submit() {
  error.value = ''
  if (!form.value.username.trim() || !form.value.password) {
    error.value = '请填写用户名和密码'
    return
  }
  if (isRegister.value && form.value.password !== form.value.confirmPassword) {
    error.value = '两次密码不一致'
    return
  }
  if (isRegister.value && form.value.password.length < 6) {
    error.value = '密码至少 6 位'
    return
  }

  loading.value = true
  try {
    if (isRegister.value) {
      await auth.register({ username: form.value.username.trim(), password: form.value.password })
    } else {
      await auth.login({ username: form.value.username.trim(), password: form.value.password })
    }
    router.push('/notes')
  } catch (e: any) {
    error.value = e.response?.data?.message || e.message || '操作失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <div class="brand-mark">T</div>
        <h1>Agent Tallybook</h1>
        <p>AI 知识训练账本</p>
      </div>

      <el-form @submit.prevent="submit" class="login-form">
        <el-alert v-if="error" :title="error" type="error" show-icon :closable="false" class="login-error" />

        <el-form-item>
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
            maxlength="50"
            autocomplete="username"
          />
        </el-form-item>

        <el-form-item>
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>

        <el-form-item v-if="isRegister">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="确认密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" size="large" class="submit-btn">
            {{ isRegister ? '注 册' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span>{{ isRegister ? '已有账号？' : '没有账号？' }}</span>
        <el-link type="primary" :underline="false" @click="isRegister = !isRegister; error = ''">
          {{ isRegister ? '去登录' : '去注册' }}
        </el-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f1923 0%, #1a2a3a 50%, #0f1923 100%);
}

.login-card {
  width: 400px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.brand-mark {
  width: 48px;
  height: 48px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #4f7cff, #6c5ce7);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 700;
  color: #fff;
}

.login-header h1 {
  font-size: 22px;
  margin: 0 0 4px;
  color: #e8edf2;
}

.login-header p {
  font-size: 13px;
  color: #8899aa;
  margin: 0;
}

.login-error {
  margin-bottom: 16px;
}

.login-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: none;
}

.login-form :deep(.el-input__inner) {
  color: #e8edf2;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: #556677;
}

.submit-btn {
  width: 100%;
}

.login-footer {
  text-align: center;
  margin-top: 16px;
  font-size: 13px;
  color: #8899aa;
}
</style>
