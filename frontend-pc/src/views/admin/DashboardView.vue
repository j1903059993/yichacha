<template>
  <div>
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-label">平台总商户数</div>
          <div class="stat-value">{{ stats.totalMerchants }}</div>
          <div class="stat-sub">有效营业中：{{ stats.activeMerchants }} 家</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card warn">
          <div class="stat-label">15天内即将到期</div>
          <div class="stat-value">{{ stats.expiringSoon }}</div>
          <div class="stat-sub">建议提前联系续费</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-label">全平台服饰建档总数</div>
          <div class="stat-value">{{ stats.totalGarments }}</div>
          <div class="stat-sub">跨租户累计录入款数</div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-label">累计生成报价单</div>
          <div class="stat-value">{{ stats.totalQuotes }}</div>
          <div class="stat-sub">移动端 + PC 端汇总</div>
        </div>
      </el-col>
    </el-row>

    <div class="page-card" style="margin-top: 20px">
      <div class="toolbar-row">
        <h3 style="margin: 0">快速操作</h3>
        <el-button type="primary" @click="$router.push('/admin/merchants')">前往商户管理 →</el-button>
      </div>
      <el-alert
        title="多租户隔离已生效：所有商户的服饰库、分类、SKU与报价单均在 SQL 层按 merchant_id 自动强制隔离；平台停用商户后通过 Redis 实时拦截该商户所有登录态。"
        type="info"
        show-icon
        :closable="false"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { adminApi } from '@/api'

const stats = reactive({
  totalMerchants: 0,
  activeMerchants: 0,
  expiringSoon: 0,
  totalGarments: 0,
  totalQuotes: 0
})

onMounted(async () => {
  const res = await adminApi.dashboard()
  Object.assign(stats, res)
})
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.06);
  margin-bottom: 12px;
}
.stat-card.warn .stat-value {
  color: #f59e0b;
}
.stat-label {
  font-size: 13px;
  color: #6b7280;
}
.stat-value {
  font-size: 32px;
  font-weight: 800;
  color: #0f172a;
  margin: 8px 0 4px;
}
.stat-sub {
  font-size: 12px;
  color: #9ca3af;
}
</style>
