<template>
  <view class="login-wrap">
    <view class="hero">
      <view class="logo">衣</view>
      <text class="title">衣查查 · 商户查价端</text>
      <text class="subtitle">手机极速查价 · 拍照录款 · 一键报价发微信</text>
    </view>

    <view class="card">
      <view class="field">
        <text class="label">登录账号</text>
        <input v-model="username" class="input" placeholder="请输入账号或手机号" />
      </view>
      <view class="field">
        <text class="label">登录密码</text>
        <input v-model="password" class="input" password placeholder="请输入密码" />
      </view>
      <button class="submit-btn" :loading="loading" @click="onLogin">登录进入查价台</button>

      <view class="demo-row">
        <text class="demo-tip">快速体验演示账号：</text>
        <view class="demo-btns">
          <button size="mini" class="mini-btn" @click="fill('demo_boss', '123456')">老板 (看成本价)</button>
          <button size="mini" class="mini-btn" @click="fill('demo_staff', '123456')">店员 (屏蔽成本)</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { request } from '@/utils/request'
import { useAppStore, type MobileUser } from '@/stores/app'

const store = useAppStore()
const username = ref('')
const password = ref('')
const loading = ref(false)

function fill(u: string, p: string) {
  username.value = u
  password.value = p
}

async function onLogin() {
  if (!username.value.trim() || !password.value.trim()) {
    uni.showToast({ title: '请输入账号和密码', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const res = await request<MobileUser>({
      url: '/auth/login',
      method: 'POST',
      data: { username: username.value.trim(), password: password.value }
    })
    if (res.role === 'PLATFORM_ADMIN') {
      uni.showToast({ title: '平台总管请前往 PC 端 /pc/ 登录', icon: 'none' })
      return
    }
    store.setSession(res)
    uni.showToast({ title: `欢迎 ${res.nickname}`, icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/search/index' })
    }, 300)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  min-height: 100vh;
  background: linear-gradient(160deg, #fff1f2 0%, #f5f6fa 55%);
  padding: 120rpx 40rpx 40rpx;
  box-sizing: border-box;
}
.hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 56rpx;
}
.logo {
  width: 112rpx;
  height: 112rpx;
  border-radius: 28rpx;
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #fff;
  font-size: 56rpx;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
  box-shadow: 0 12rpx 28rpx rgba(225, 29, 72, 0.28);
}
.title {
  font-size: 40rpx;
  font-weight: 800;
  color: #0f172a;
}
.subtitle {
  font-size: 24rpx;
  color: #64748b;
  margin-top: 10rpx;
}
.card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 40rpx 32rpx;
  box-shadow: 0 8rpx 24rpx rgba(15, 23, 42, 0.06);
}
.field {
  margin-bottom: 28rpx;
}
.label {
  display: block;
  font-size: 26rpx;
  color: #475569;
  margin-bottom: 12rpx;
}
.input {
  height: 84rpx;
  background: #f8fafc;
  border: 2rpx solid #e2e8f0;
  border-radius: 14rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
}
.submit-btn {
  margin-top: 16rpx;
  height: 88rpx;
  line-height: 88rpx;
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #ffffff;
  font-size: 30rpx;
  font-weight: 700;
  border-radius: 16rpx;
  border: none;
}
.demo-row {
  margin-top: 36rpx;
  padding-top: 24rpx;
  border-top: 2rpx dashed #e2e8f0;
}
.demo-tip {
  display: block;
  font-size: 22rpx;
  color: #94a3b8;
  margin-bottom: 16rpx;
}
.demo-btns {
  display: flex;
  gap: 16rpx;
}
.mini-btn {
  background: #f1f5f9;
  color: #334155;
  border-radius: 10rpx;
}
</style>
