<template>
  <view class="page">
    <!-- 顶部吸顶查价栏 -->
    <view class="sticky-header">
      <view class="top-row">
        <view class="shop-name">{{ store.user?.merchantName || '衣查查' }}</view>
        <view class="privacy-chip" :class="{ active: store.privacyMode }" @click="store.togglePrivacy()">
          <text>{{ store.privacyMode ? '🙈 顾客视角(已藏底价)' : '👁 内部视角(显底/成本)' }}</text>
        </view>
      </view>

      <view class="search-bar">
        <input
          v-model="keyword"
          class="search-input"
          placeholder="输款号 / 名称 / 拼音(如lyq) / 条码快查"
          confirm-type="search"
          @input="debouncedLoad"
          @confirm="loadGarments"
        />
        <text v-if="keyword" class="clear-btn" @click="clearSearch">✕</text>
        <view class="scan-btn" @click="onScan">扫码</view>
      </view>

      <scroll-view scroll-x class="cat-scroll" show-scrollbar="false">
        <view class="cat-row">
          <view class="cat-pill" :class="{ active: selectedCat === null }" @click="selectCat(null)">全部</view>
          <view
            v-for="c in categories"
            :key="c.id"
            class="cat-pill"
            :class="{ active: selectedCat === c.id }"
            @click="selectCat(c.id)"
          >
            {{ c.name }}
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 服饰卡片列表 -->
    <view class="list-wrap">
      <view v-if="loading" class="empty-tip">查价中...</view>
      <view v-else-if="items.length === 0" class="empty-tip">
        未找到匹配服饰，可点击底部「录款」快速建档
      </view>

      <view v-for="g in items" :key="g.id" class="garment-card">
        <view class="card-main">
          <image v-if="g.coverImage" :src="g.coverImage" mode="aspectFill" class="thumb" @click="preview(g.coverImage)" />
          <view v-else class="thumb placeholder">无图</view>

          <view class="info">
            <view class="title-line">
              <text class="style-no">{{ g.styleNo }}</text>
              <text class="name">{{ g.name }}</text>
            </view>
            <view class="meta-line">
              <text v-if="g.categoryName" class="tag">{{ g.categoryName }}</text>
              <text v-if="g.colors" class="meta-text">色：{{ g.colors }}</text>
              <text v-if="g.sizes" class="meta-text">码：{{ g.sizes }}</text>
            </view>

            <!-- 报价区 -->
            <view class="price-grid">
              <view class="price-box">
                <text class="p-label">零售价</text>
                <text class="p-retail">¥{{ g.retailPrice }}</text>
              </view>
              <view v-if="g.wholesalePrice != null" class="price-box">
                <text class="p-label">批发价</text>
                <text class="p-wholesale">¥{{ g.wholesalePrice }}</text>
              </view>
              <view v-if="!store.privacyMode && g.floorPrice != null" class="price-box">
                <text class="p-label">底价</text>
                <text class="p-floor">¥{{ g.floorPrice }}</text>
              </view>
              <view v-if="!store.privacyMode && g.costPrice != null" class="price-box">
                <text class="p-label">成本</text>
                <text class="p-cost">¥{{ g.costPrice }}</text>
              </view>
            </view>
          </view>
        </view>

        <view v-if="g.remark" class="remark-line">备注：{{ g.remark }}</view>

        <view class="card-actions">
          <view class="act-btn ghost" @click="copySingleQuote(g)">复制单款报价</view>
          <view class="act-btn primary" @click="addBasket(g)">+ 加入报价篮</view>
        </view>
      </view>
    </view>

    <!-- 悬浮报价篮快捷条 -->
    <view v-if="store.basketCount > 0" class="floating-bar" @click="goQuote">
      <view>
        <text class="fb-count">已选 {{ store.basketCount }} 件</text>
        <text class="fb-total">合计 ¥{{ store.basketOriginalAmount.toFixed(2) }}</text>
      </view>
      <text class="fb-go">去生成报价单 →</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request } from '@/utils/request'
import { useAppStore, type GarmentCard } from '@/stores/app'

interface Category {
  id: number
  name: string
}

const store = useAppStore()
const keyword = ref('')
const selectedCat = ref<number | null>(null)
const categories = ref<Category[]>([])
const items = ref<GarmentCard[]>([])
const loading = ref(false)

let timer: ReturnType<typeof setTimeout> | null = null
function debouncedLoad() {
  if (timer) clearTimeout(timer)
  timer = setTimeout(() => loadGarments(), 180)
}

function clearSearch() {
  keyword.value = ''
  loadGarments()
}

function selectCat(catId: number | null) {
  selectedCat.value = catId
  loadGarments()
}

async function loadCategories() {
  categories.value = await request<Category[]>({ url: '/merchant/categories' })
}

async function loadGarments() {
  loading.value = true
  try {
    const params: Record<string, unknown> = {
      page: 1,
      size: 50,
      status: 'ON_SALE'
    }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (selectedCat.value !== null) params.categoryId = selectedCat.value
    const res = await request<{ records: GarmentCard[] }>({
      url: '/merchant/garments',
      data: params
    })
    items.value = res.records || []
  } finally {
    loading.value = false
  }
}

function onScan() {
  // 微信小程序原生支持 uni.scanCode；H5 可降级提示输入条码/款号
  // #ifdef MP-WEIXIN
  uni.scanCode({
    success: (res) => {
      keyword.value = res.result
      loadGarments()
    }
  })
  // #endif
  // #ifdef H5
  uni.showToast({ title: 'H5 请直接输入款号/条码，小程序版支持原生扫码', icon: 'none' })
  // #endif
}

function preview(url: string) {
  uni.previewImage({ urls: [url] })
}

function addBasket(g: GarmentCard) {
  store.addToBasket(g)
  uni.showToast({ title: `已加入报价篮 (${g.styleNo})`, icon: 'none' })
}

function copySingleQuote(g: GarmentCard) {
  const text = `[${g.styleNo}] ${g.name}\n报价：¥${g.retailPrice}${g.colors ? '\n颜色：' + g.colors : ''}${g.sizes ? '\n尺码：' + g.sizes : ''}`
  uni.setClipboardData({
    data: text,
    success: () => uni.showToast({ title: '已复制单款报价，可粘贴发微信', icon: 'none' })
  })
}

function goQuote() {
  uni.switchTab({ url: '/pages/quote/index' })
}

onShow(async () => {
  if (!store.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/index' })
    return
  }
  await loadCategories()
  await loadGarments()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding-bottom: 140rpx;
}
.sticky-header {
  position: sticky;
  top: 0;
  z-index: 20;
  background: #ffffff;
  padding: 24rpx 24rpx 16rpx;
  box-shadow: 0 4rpx 14rpx rgba(15, 23, 42, 0.05);
}
.top-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18rpx;
}
.shop-name {
  font-size: 32rpx;
  font-weight: 800;
  color: #0f172a;
}
.privacy-chip {
  font-size: 22rpx;
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  background: #f1f5f9;
  color: #475569;
}
.privacy-chip.active {
  background: #0f172a;
  color: #ffffff;
}
.search-bar {
  display: flex;
  align-items: center;
  background: #f1f5f9;
  border-radius: 16rpx;
  padding: 0 14rpx 0 22rpx;
  height: 78rpx;
}
.search-input {
  flex: 1;
  font-size: 28rpx;
}
.clear-btn {
  padding: 0 16rpx;
  color: #94a3b8;
}
.scan-btn {
  background: #e11d48;
  color: #fff;
  font-size: 24rpx;
  padding: 10rpx 20rpx;
  border-radius: 12rpx;
}
.cat-scroll {
  margin-top: 16rpx;
  white-space: nowrap;
}
.cat-row {
  display: flex;
  gap: 14rpx;
}
.cat-pill {
  display: inline-block;
  padding: 10rpx 24rpx;
  border-radius: 999rpx;
  background: #f8fafc;
  color: #475569;
  font-size: 24rpx;
  border: 2rpx solid #e2e8f0;
}
.cat-pill.active {
  background: #fff1f2;
  color: #e11d48;
  border-color: #fda4af;
  font-weight: 700;
}
.list-wrap {
  padding: 20rpx 24rpx;
}
.empty-tip {
  text-align: center;
  padding: 100rpx 20rpx;
  color: #94a3b8;
  font-size: 26rpx;
}
.garment-card {
  background: #ffffff;
  border-radius: 20rpx;
  padding: 22rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 14rpx rgba(15, 23, 42, 0.04);
}
.card-main {
  display: flex;
  gap: 20rpx;
}
.thumb {
  width: 156rpx;
  height: 156rpx;
  border-radius: 14rpx;
  flex-shrink: 0;
  background: #f1f5f9;
}
.thumb.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 22rpx;
}
.info {
  flex: 1;
  min-width: 0;
}
.title-line {
  display: flex;
  align-items: baseline;
  gap: 10rpx;
  flex-wrap: wrap;
}
.style-no {
  background: #0f172a;
  color: #fff;
  font-size: 22rpx;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  font-weight: 700;
}
.name {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
}
.meta-line {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-top: 8rpx;
  align-items: center;
}
.tag {
  font-size: 20rpx;
  background: #f1f5f9;
  color: #475569;
  padding: 2rpx 10rpx;
  border-radius: 6rpx;
}
.meta-text {
  font-size: 22rpx;
  color: #64748b;
}
.price-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 18rpx;
  margin-top: 14rpx;
}
.price-box {
  display: flex;
  flex-direction: column;
}
.p-label {
  font-size: 20rpx;
  color: #94a3b8;
}
.p-retail {
  font-size: 34rpx;
  font-weight: 800;
  color: #e11d48;
}
.p-wholesale {
  font-size: 30rpx;
  font-weight: 700;
  color: #2563eb;
}
.p-floor {
  font-size: 28rpx;
  font-weight: 700;
  color: #d97706;
}
.p-cost {
  font-size: 26rpx;
  color: #64748b;
}
.remark-line {
  margin-top: 14rpx;
  padding: 10rpx 14rpx;
  background: #f8fafc;
  border-radius: 10rpx;
  font-size: 22rpx;
  color: #64748b;
}
.card-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
  padding-top: 14rpx;
  border-top: 2rpx solid #f1f5f9;
}
.act-btn {
  flex: 1;
  text-align: center;
  height: 68rpx;
  line-height: 68rpx;
  border-radius: 12rpx;
  font-size: 26rpx;
  font-weight: 600;
}
.act-btn.ghost {
  background: #f8fafc;
  color: #334155;
  border: 2rpx solid #e2e8f0;
}
.act-btn.primary {
  background: #e11d48;
  color: #ffffff;
}
.floating-bar {
  position: fixed;
  left: 24rpx;
  right: 24rpx;
  bottom: 120rpx;
  background: #0f172a;
  color: #fff;
  border-radius: 999rpx;
  padding: 20rpx 30rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.3);
  z-index: 30;
}
.fb-count {
  font-size: 24rpx;
  color: #cbd5e1;
  margin-right: 14rpx;
}
.fb-total {
  font-size: 32rpx;
  font-weight: 800;
  color: #fb7185;
}
.fb-go {
  font-size: 26rpx;
  font-weight: 700;
}
</style>
