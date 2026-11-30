<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" class="admin-aside">
      <div class="brand">
        <span class="brand-badge">总</span>
        <div>
          <div class="brand-title">衣查查总后台</div>
          <div class="brand-sub">Platform SaaS Admin</div>
        </div>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#0f172a"
        text-color="#cbd5e1"
        active-text-color="#38bdf8"
        style="border-right: none"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>平台总览</span>
        </el-menu-item>
        <el-menu-item index="/admin/merchants">
          <el-icon><Shop /></el-icon>
          <span>商户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="top-header">
        <div class="header-title">衣查查 · 多租户商户总管理中心</div>
        <div class="header-right">
          <el-tag type="danger" effect="plain">超级管理员</el-tag>
          <span class="user-name">{{ auth.user?.nickname }}</span>
          <el-button link type="primary" @click="onLogout">退出登录</el-button>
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
.admin-aside {
  background: #0f172a;
  color: #fff;
  display: flex;
  flex-direction: column;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.brand-badge {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: linear-gradient(135deg, #38bdf8, #2563eb);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}
.brand-title {
  font-size: 16px;
  font-weight: 700;
}
.brand-sub {
  font-size: 11px;
  color: #94a3b8;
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
  color: #111827;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-name {
  font-size: 14px;
  color: #374151;
}
</style>
