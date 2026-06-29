<template>
  <div class="login-wrapper">
    <div class="login-bg">
      <div class="bg-circle c1"></div>
      <div class="bg-circle c2"></div>
      <div class="bg-circle c3"></div>
    </div>

    <div class="login-card">
      <div class="card-header">
        <div class="card-logo">
          <svg viewBox="0 0 100 100" width="36" height="36">
            <ellipse cx="50" cy="62" rx="22" ry="18" fill="#fff"/>
            <ellipse cx="28" cy="35" rx="12" ry="14" fill="#fff" transform="rotate(-15, 28, 35)"/>
            <ellipse cx="42" cy="28" rx="12" ry="14" fill="#fff" transform="rotate(-5, 42, 28)"/>
            <ellipse cx="58" cy="28" rx="12" ry="14" fill="#fff" transform="rotate(5, 58, 28)"/>
            <ellipse cx="72" cy="35" rx="12" ry="14" fill="#fff" transform="rotate(15, 72, 35)"/>
          </svg>
        </div>
        <h1 class="card-title">黑马宠物生活馆</h1>
        <p class="card-subtitle">Smart Pet Living Hall · 管理后台</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="login-form"
        size="large"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入账号"
            :prefix-icon="UserFilled"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <p class="login-footer">Copyright &copy; 2024 黑马宠物生活馆 · All Rights Reserved</p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { UserFilled, Lock } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'

const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: '123456'
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur', min: 4, max: 20 }]
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authStore.login(form)
  } catch {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-wrapper {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
  background: #fff;

  &.c1 {
    width: 600px;
    height: 600px;
    top: -200px;
    right: -100px;
  }
  &.c2 {
    width: 400px;
    height: 400px;
    bottom: -100px;
    left: -100px;
  }
  &.c3 {
    width: 200px;
    height: 200px;
    top: 50%;
    left: 10%;
  }
}

.login-card {
  width: 420px;
  background: #fff;
  border-radius: 16px;
  padding: 48px 40px 36px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  z-index: 1;
  position: relative;
}

.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.card-logo {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.card-title {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 8px;
  letter-spacing: 2px;
}

.card-subtitle {
  font-size: 13px;
  color: #909399;
  letter-spacing: 1px;
}

.login-form {
  .el-input {
    height: 48px;
  }
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;

  &:hover {
    opacity: 0.9;
  }
}

.login-footer {
  position: absolute;
  bottom: 24px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 12px;
  z-index: 1;
}
</style>