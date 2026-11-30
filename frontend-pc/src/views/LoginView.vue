<template>
  <div class="login-page">
    <div class="login-card">
      <div class="logo-row">
        <div class="logo-icon">衣</div>
        <div>
          <h1>衣查查</h1>
          <p>平台总管理后台 · 商户 PC 工作台</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="handleLogin">
        <el-form-item label="登录账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号/手机号" size="large" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="登录密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" style="width: 100%; margin-top: 8px" @click="handleLogin">
          立即登录
        </el-button>
      </el-form>

      <div class="demo-box">
        <div class="demo-title">快速体验内置演示账号：</div>
        <div class="demo-btns">
          <el-button size="small" plain @click="fill('admin', 'admin123')">平台超管 (admin)</el-button>
          <el-button size="small" plain type="danger" @click="fill('demo_boss', '123456')">商户老板 (demo_boss)</el-button>
          <el-button size="small" plain type="info" @click="fill('demo_staff', '123456')">商户店员 (demo_staff)</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance } from 'element-plus'
import { authApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(u: string, p: string) {
  form.username = u
  form.password = p
}

async function handleLogin() {
  if (!formRef.value) return
  await formRef.value.validate()
  loading.value = true
  try {
    const res = await authApi.login(form)
    auth.setSession(res)
    ElMessage.success(`欢迎回来，${res.nickname}`)
    router.replace(res.role === 'PLATFORM_ADMIN' ? '/admin/dashboard' : '/merchant/garments')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #334155 100%);
  padding: 20px;
}
.login-card {
  width: 420px;
  max-width: 100%;
  background: #ffffff;
  border-radius: 16px;
  padding: 36px 32px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
}
.logo-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 28px;
}
.logo-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #fff;
  font-size: 24px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
}
.logo-row h1 {
  margin: 0;
  font-size: 22px;
  color: #0f172a;
}
.logo-row p {
  margin: 4px 0 0;
  font-size: 13px;
  color: #64748b;
}
.demo-box {
  margin-top: 22px;
  padding-top: 16px;
  border-top: 1px dashed #e2e8f0;
}
.demo-title {
  font-size: 12px;
  color: #64748b;
  margin-bottom: 10px;
}
.demo-btns {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
