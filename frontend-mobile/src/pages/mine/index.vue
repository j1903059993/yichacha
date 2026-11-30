<template>
  <view class="mine-page">
    <view class="profile-card">
      <view class="avatar">{{ (store.user?.nickname || '衣').slice(0, 1) }}</view>
      <view class="p-info">
        <text class="p-shop">{{ store.user?.merchantName || '未绑定商户' }}</text>
        <text class="p-user">
          {{ store.user?.nickname }} · {{ store.user?.role === 'MERCHANT_OWNER' ? '老板账号' : '店员账号(自动隐藏成本价)' }}
        </text>
      </view>
    </view>

    <view class="menu-card">
      <view class="menu-item">
        <view>
          <text class="m-title">顾客防窥模式</text>
          <text class="m-sub">开启后查价列表自动隐藏进货成本价与底价</text>
        </view>
        <switch :checked="store.privacyMode" color="#e11d48" @change="onTogglePrivacy" />
      </view>
      <view class="menu-item">
        <view>
          <text class="m-title">电脑端高级管理</text>
          <text class="m-sub">访问域名 /pc/ 路径进行分类、员工管理及后期进销存扩展</text>
        </view>
      </view>
    </view>

    <button class="logout-btn" @click="onLogout">退出当前账号</button>
  </view>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { useAppStore } from '@/stores/app'

const store = useAppStore()

function onTogglePrivacy(e: { detail: { value: boolean } }) {
  store.togglePrivacy(Boolean(e.detail.value))
}

function onLogout() {
  store.logout()
  uni.reLaunch({ url: '/pages/login/index' })
}

onShow(() => {
  if (!store.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/index' })
  }
})
</script>

<style scoped>
.mine-page {
  padding: 24rpx;
}
.profile-card {
  background: linear-gradient(135deg, #0f172a, #1e293b);
  color: #ffffff;
  border-radius: 24rpx;
  padding: 36rpx 28rpx;
  display: flex;
  align-items: center;
  gap: 24rpx;
}
.avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 999rpx;
  background: #e11d48;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  font-weight: 800;
}
.p-info {
  display: flex;
  flex-direction: column;
}
.p-shop {
  font-size: 34rpx;
  font-weight: 800;
}
.p-user {
  font-size: 24rpx;
  color: #cbd5e1;
  margin-top: 8rpx;
}
.menu-card {
  margin-top: 24rpx;
  background: #ffffff;
  border-radius: 20rpx;
  padding: 8rpx 24rpx;
}
.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 26rpx 0;
  border-bottom: 2rpx solid #f1f5f9;
}
.menu-item:last-child {
  border-bottom: none;
}
.m-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
}
.m-sub {
  display: block;
  font-size: 22rpx;
  color: #94a3b8;
  margin-top: 6rpx;
}
.logout-btn {
  margin-top: 40rpx;
  height: 84rpx;
  line-height: 84rpx;
  background: #ffffff;
  color: #e11d48;
  border-radius: 16rpx;
  font-size: 28rpx;
  font-weight: 700;
  border: 2rpx solid #fecdd3;
}
</style>
