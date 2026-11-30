<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" class="merchant-aside">
      <div class="brand">
        <span class="brand-badge">衣</span>
        <div class="brand-text">
          <div class="brand-title">{{ auth.user?.merchantName || '商户工作台' }}</div>
          <div class="brand-sub">PC 管理端（支持扩展）</div>
        </div>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#ffffff"
        text-color="#374151"
        active-text-color="#e11d48"
        style="border-right: none"
      >
        <el-menu-item index="/merchant/garments">
          <el-icon><Goods /></el-icon>
          <span>服饰库与查价</span>
        </el-menu-item>
        <el-menu-item index="/merchant/categories">
          <el-icon><CollectionTag /></el-icon>
          <span>服饰分类</span>
        </el-menu-item>
        <el-menu-item index="/merchant/quotes">
          <el-icon><Tickets /></el-icon>
          <span>报价单记录</span>
        </el-menu-item>
        <el-menu-item v-if="auth.isMerchantOwner" index="/merchant/staff">
          <el-icon><User /></el-icon>
          <span>员工与权限</span>
        </el-menu-item>
        <el-menu-item index="/merchant/profile">
          <el-icon><Setting /></el-icon>
          <span>店铺资料</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="top-header">
        <div class="header-title">
          {{ auth.user?.merchantName }} · 商户 PC 端
        </div>
        <div class="header-right">
          <el-tag :type="auth.isMerchantOwner ? 'warning' : 'info'" effect="plain">
            {{ auth.isMerchantOwner ? '商户老板' : '店员（已屏蔽成本价）' }}
          </el-tag>
          <span class="user-name">{{ auth.user?.nickname }}</span>
          <el-button link type="primary" @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main style="padding: 20px; overflow-y: auto">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

function onLogout() {
  auth.logout()
  router.replace('/login')
}
</script>

<style scoped>
.merchant-aside {
  background: #ffffff;
  border-right: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px 16px;
  border-bottom: 1px solid #f1f5f9;
}
.brand-badge {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: linear-gradient(135deg, #f43f5e, #e11d48);
  color: #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  flex-shrink: 0;
}
.brand-text {
  overflow: hidden;
}
.brand-title {
  font-size: 15px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.brand-sub {
  font-size: 11px;
  color: #9ca3af;
}
.top-header {
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.header-title {
  font-weight: 600;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-name {
  font-size: 14px;
}
</style>
