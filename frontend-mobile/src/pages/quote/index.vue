<template>
  <view class="quote-page">
    <!-- 报价篮区 -->
    <view class="card">
      <view class="card-head">
        <text class="section-title">当前报价篮 ({{ store.basketCount }}件)</text>
        <view class="tier-switch">
          <text
            class="tier-btn"
            :class="{ active: store.priceTier === 'RETAIL' }"
            @click="store.switchPriceTier('RETAIL')"
          >
            零售价
          </text>
          <text
            class="tier-btn"
            :class="{ active: store.priceTier === 'WHOLESALE' }"
            @click="store.switchPriceTier('WHOLESALE')"
          >
            批发价
          </text>
        </view>
      </view>

      <view v-if="store.basket.length === 0" class="empty">
        报价篮还是空的，去「查价」页点「+ 加入报价篮」即可快速组单
      </view>

      <view v-else>
        <view v-for="item in store.basket" :key="item.garmentId" class="basket-row">
          <view class="b-info">
            <text class="b-title">[{{ item.styleNo }}] {{ item.name }}</text>
            <view class="b-edit-line">
              <text class="b-label">单价 ¥</text>
              <input
                :value="String(item.unitPrice)"
                type="digit"
                class="price-input"
                @input="(e: any) => (item.unitPrice = Number(e.detail.value || 0))"
              />
            </view>
          </view>
          <view class="qty-box">
            <text class="qty-btn" @click="changeQty(item.garmentId, -1)">-</text>
            <text class="qty-num">{{ item.quantity }}</text>
            <text class="qty-btn" @click="changeQty(item.garmentId, 1)">+</text>
          </view>
        </view>

        <view class="summary-form">
          <view class="s-row">
            <text>顾客称呼/微信</text>
            <input v-model="customerName" class="s-input" placeholder="选填，如：张姐" />
          </view>
          <view class="s-row">
            <text>整单优惠/抹零 (¥)</text>
            <input v-model="discountText" type="digit" class="s-input" placeholder="0" />
          </view>
          <view class="total-line">
            <text>最终对外报价</text>
            <text class="total-val">¥{{ finalAmount.toFixed(2) }}</text>
          </view>
        </view>

        <view class="btn-group">
          <button class="btn copy" @click="copyWechatText">复制微信报价文案</button>
          <button class="btn save" :loading="saving" @click="saveAndCopy">保存并复制发顾客</button>
        </view>
      </view>
    </view>

    <!-- 最近报价记录 -->
    <view class="card" style="margin-top: 24rpx">
      <view class="card-head">
        <text class="section-title">最近报价历史</text>
      </view>
      <view v-if="history.length === 0" class="empty">暂无保存过的报价记录</view>
      <view v-for="h in history" :key="h.id" class="hist-row">
        <view class="h-top">
          <text class="h-no">{{ h.customerName || '散客' }} · {{ h.quoteNo }}</text>
          <text class="h-amt">¥{{ h.totalAmount }}</text>
        </view>
        <text class="h-time">{{ h.createdAt }} · {{ h.operatorName }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request } from '@/utils/request'
import { useAppStore } from '@/stores/app'

interface QuoteHistory {
  id: number
  quoteNo: string
  customerName?: string
  operatorName?: string
  totalAmount: number
  createdAt: string
}

const store = useAppStore()
const customerName = ref('')
const discountText = ref('')
const saving = ref(false)
const history = ref<QuoteHistory[]>([])
const quoteFooter = ref('')

const discountAmount = computed(() => Math.max(0, Number(discountText.value || 0)))
const finalAmount = computed(() => Math.max(0, store.basketOriginalAmount - discountAmount.value))

function changeQty(garmentId: number, delta: number) {
  const item = store.basket.find((i) => i.garmentId === garmentId)
  if (!item) return
  item.quantity += delta
  if (item.quantity <= 0) {
    store.removeBasketItem(garmentId)
  }
}

function copyWechatText() {
  const text = store.buildWechatQuoteText(customerName.value, discountAmount.value, quoteFooter.value)
  uni.setClipboardData({
    data: text,
    success: () => uni.showToast({ title: '已复制微信报价单，快去粘贴发送吧', icon: 'none' })
  })
}

async function saveAndCopy() {
  if (store.basket.length === 0) return
  saving.value = true
  try {
    await request({
      url: '/merchant/quotes',
      method: 'POST',
      data: {
        customerName: customerName.value.trim() || null,
        priceTier: store.priceTier,
        discountAmount: discountAmount.value,
        items: store.basket.map((i) => ({
          garmentId: i.garmentId,
          styleNo: i.styleNo,
          name: i.name,
          specText: i.specText,
          coverImage: i.coverImage,
          quantity: i.quantity,
          unitPrice: i.unitPrice
        }))
      }
    })
    copyWechatText()
    store.clearBasket()
    customerName.value = ''
    discountText.value = ''
    await loadHistory()
  } finally {
    saving.value = false
  }
}

async function loadHistory() {
  const res = await request<{ records: QuoteHistory[] }>({
    url: '/merchant/quotes',
    data: { page: 1, size: 15 }
  })
  history.value = res.records || []
}

onShow(async () => {
  if (!store.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/index' })
    return
  }
  const profile = await request<{ quoteFooter?: string }>({ url: '/merchant/profile' })
  quoteFooter.value = profile?.quoteFooter || ''
  await loadHistory()
})
</script>

<style scoped>
.quote-page {
  padding: 20rpx 24rpx 60rpx;
}
.card {
  background: #ffffff;
  border-radius: 20rpx;
  padding: 26rpx 24rpx;
}
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: 800;
}
.tier-switch {
  display: flex;
  background: #f1f5f9;
  border-radius: 10rpx;
  padding: 4rpx;
}
.tier-btn {
  font-size: 22rpx;
  padding: 8rpx 18rpx;
  border-radius: 8rpx;
  color: #64748b;
}
.tier-btn.active {
  background: #ffffff;
  color: #e11d48;
  font-weight: 700;
}
.empty {
  text-align: center;
  color: #94a3b8;
  padding: 48rpx 16rpx;
  font-size: 26rpx;
}
.basket-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18rpx 0;
  border-bottom: 2rpx solid #f1f5f9;
}
.b-info {
  flex: 1;
}
.b-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
}
.b-edit-line {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-top: 10rpx;
}
.b-label {
  font-size: 24rpx;
  color: #64748b;
}
.price-input {
  width: 140rpx;
  height: 54rpx;
  background: #f8fafc;
  border: 2rpx solid #e2e8f0;
  border-radius: 8rpx;
  padding: 0 12rpx;
  font-size: 26rpx;
  color: #e11d48;
  font-weight: 700;
}
.qty-box {
  display: flex;
  align-items: center;
  gap: 14rpx;
}
.qty-btn {
  width: 52rpx;
  height: 52rpx;
  line-height: 50rpx;
  text-align: center;
  background: #f1f5f9;
  border-radius: 10rpx;
  font-size: 32rpx;
  font-weight: 700;
}
.qty-num {
  min-width: 40rpx;
  text-align: center;
  font-weight: 700;
}
.summary-form {
  margin-top: 20rpx;
}
.s-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14rpx;
  font-size: 26rpx;
  color: #475569;
}
.s-input {
  width: 300rpx;
  height: 64rpx;
  background: #f8fafc;
  border: 2rpx solid #e2e8f0;
  border-radius: 10rpx;
  padding: 0 16rpx;
  text-align: right;
}
.total-line {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 18rpx;
  padding-top: 16rpx;
  border-top: 2rpx dashed #e2e8f0;
  font-weight: 700;
}
.total-val {
  font-size: 40rpx;
  font-weight: 800;
  color: #e11d48;
}
.btn-group {
  display: flex;
  gap: 16rpx;
  margin-top: 24rpx;
}
.btn {
  flex: 1;
  height: 82rpx;
  line-height: 82rpx;
  border-radius: 14rpx;
  font-size: 26rpx;
  font-weight: 700;
  border: none;
}
.btn.copy {
  background: #f1f5f9;
  color: #0f172a;
}
.btn.save {
  background: #e11d48;
  color: #ffffff;
}
.hist-row {
  padding: 16rpx 0;
  border-bottom: 2rpx solid #f1f5f9;
}
.h-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.h-no {
  font-size: 26rpx;
  font-weight: 600;
}
.h-amt {
  font-size: 28rpx;
  font-weight: 800;
  color: #e11d48;
}
.h-time {
  font-size: 22rpx;
  color: #94a3b8;
  margin-top: 6rpx;
  display: block;
}
</style>
