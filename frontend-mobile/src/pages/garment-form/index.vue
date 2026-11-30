<template>
  <view class="form-page">
    <view class="top-tip">
      <text>快速建档：填款号、名称、价格即可秒录</text>
      <text class="copy-link" @click="copyLatest">复制上一款 →</text>
    </view>

    <view class="card">
      <view class="photo-row" @click="choosePhoto">
        <image v-if="form.coverImage" :src="form.coverImage" mode="aspectFill" class="photo-preview" />
        <view v-else class="photo-placeholder">
          <text class="plus">+</text>
          <text class="photo-hint">拍照 / 选服饰主图</text>
        </view>
      </view>

      <view class="field">
        <text class="label">款号 *</text>
        <input v-model="form.styleNo" class="input" placeholder="如：YC8809" />
      </view>

      <view class="field">
        <text class="label">服饰名称 *</text>
        <input v-model="form.name" class="input" placeholder="如：法式气质连衣裙（自动建拼音索引）" />
      </view>

      <view class="field">
        <text class="label">所属分类</text>
        <picker :range="categoryNames" :value="catIndex" @change="onCatChange">
          <view class="picker-val">{{ categoryNames[catIndex] || '请选择分类' }}</view>
        </picker>
      </view>

      <view class="row-2">
        <view class="field half">
          <text class="label">对外零售价 (¥) *</text>
          <input v-model="form.retailPrice" type="digit" class="input" placeholder="必填" />
        </view>
        <view class="field half">
          <text class="label">批发拿货价 (¥)</text>
          <input v-model="form.wholesalePrice" type="digit" class="input" placeholder="选填" />
        </view>
      </view>

      <view class="row-2">
        <view class="field half">
          <text class="label">最低底价 (¥)</text>
          <input v-model="form.floorPrice" type="digit" class="input" placeholder="选填" />
        </view>
        <view v-if="store.user?.role === 'MERCHANT_OWNER'" class="field half">
          <text class="label">进货成本价 (¥)</text>
          <input v-model="form.costPrice" type="digit" class="input" placeholder="仅老板可见" />
        </view>
      </view>

      <view class="row-2">
        <view class="field half">
          <text class="label">可选颜色</text>
          <input v-model="form.colors" class="input" placeholder="黑,白,米色" />
        </view>
        <view class="field half">
          <text class="label">可选尺码</text>
          <input v-model="form.sizes" class="input" placeholder="S,M,L,XL" />
        </view>
      </view>

      <view class="field">
        <text class="label">备注卖点 / 面料</text>
        <input v-model="form.remark" class="input" placeholder="选填：版型、面料、尺码建议" />
      </view>

      <button class="submit-btn" :loading="saving" @click="onSubmit">保存服饰并继续</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request, uploadImageFile } from '@/utils/request'
import { useAppStore, type GarmentCard } from '@/stores/app'

interface Category {
  id: number
  name: string
}

const store = useAppStore()
const categories = ref<Category[]>([])
const catIndex = ref(0)
const saving = ref(false)

const form = reactive({
  styleNo: '',
  name: '',
  categoryId: undefined as number | undefined,
  coverImage: '',
  retailPrice: '',
  wholesalePrice: '',
  floorPrice: '',
  costPrice: '',
  colors: '',
  sizes: 'S,M,L',
  remark: ''
})

const categoryNames = computed(() => categories.value.map((c) => c.name))

function onCatChange(e: { detail: { value: number } }) {
  catIndex.value = Number(e.detail.value)
  form.categoryId = categories.value[catIndex.value]?.id
}

function choosePhoto() {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['camera', 'album'],
    success: async (res) => {
      const path = res.tempFilePaths[0]
      if (!path) return
      uni.showLoading({ title: '上传中...' })
      try {
        form.coverImage = await uploadImageFile(path)
        uni.showToast({ title: '主图上传成功', icon: 'success' })
      } finally {
        uni.hideLoading()
      }
    }
  })
}

async function copyLatest() {
  const latest = await request<GarmentCard | null>({ url: '/merchant/garments/latest' })
  if (!latest) {
    uni.showToast({ title: '暂无可复制的历史款', icon: 'none' })
    return
  }
  form.styleNo = ''
  form.name = latest.name
  form.retailPrice = String(latest.retailPrice ?? '')
  form.wholesalePrice = latest.wholesalePrice != null ? String(latest.wholesalePrice) : ''
  form.floorPrice = latest.floorPrice != null ? String(latest.floorPrice) : ''
  form.costPrice = latest.costPrice != null ? String(latest.costPrice) : ''
  form.colors = latest.colors || ''
  form.sizes = latest.sizes || ''
  form.remark = latest.remark || ''
  const idx = categories.value.findIndex((c) => c.id === latest.categoryId)
  if (idx >= 0) {
    catIndex.value = idx
    form.categoryId = latest.categoryId ?? undefined
  }
  uni.showToast({ title: '已复制上一款，请填新款号', icon: 'none' })
}

async function onSubmit() {
  if (!form.styleNo.trim() || !form.name.trim() || !form.retailPrice) {
    uni.showToast({ title: '请填写款号、名称和零售价', icon: 'none' })
    return
  }
  saving.value = true
  try {
    await request({
      url: '/merchant/garments',
      method: 'POST',
      data: {
        styleNo: form.styleNo.trim(),
        name: form.name.trim(),
        categoryId: form.categoryId || categories.value[0]?.id,
        coverImage: form.coverImage || null,
        images: form.coverImage ? [form.coverImage] : [],
        pricingMode: 'UNIFIED',
        retailPrice: Number(form.retailPrice),
        wholesalePrice: form.wholesalePrice ? Number(form.wholesalePrice) : null,
        floorPrice: form.floorPrice ? Number(form.floorPrice) : null,
        costPrice: form.costPrice ? Number(form.costPrice) : null,
        colors: form.colors,
        sizes: form.sizes,
        remark: form.remark,
        status: 'ON_SALE'
      }
    })
    uni.showToast({ title: '录入成功！', icon: 'success' })
    Object.assign(form, {
      styleNo: '',
      name: '',
      coverImage: '',
      retailPrice: '',
      wholesalePrice: '',
      floorPrice: '',
      costPrice: '',
      remark: ''
    })
  } finally {
    saving.value = false
  }
}

onShow(async () => {
  if (!store.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/index' })
    return
  }
  categories.value = await request<Category[]>({ url: '/merchant/categories' })
  if (categories.value.length > 0 && !form.categoryId) {
    form.categoryId = categories.value[0].id
  }
})
</script>

<style scoped>
.form-page {
  padding: 20rpx 24rpx 60rpx;
}
.top-tip {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 24rpx;
  color: #64748b;
  margin-bottom: 16rpx;
}
.copy-link {
  color: #e11d48;
  font-weight: 700;
}
.card {
  background: #ffffff;
  border-radius: 20rpx;
  padding: 28rpx 24rpx;
}
.photo-row {
  display: flex;
  justify-content: center;
  margin-bottom: 24rpx;
}
.photo-preview {
  width: 220rpx;
  height: 220rpx;
  border-radius: 16rpx;
}
.photo-placeholder {
  width: 220rpx;
  height: 220rpx;
  border-radius: 16rpx;
  border: 2rpx dashed #cbd5e1;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #64748b;
}
.plus {
  font-size: 56rpx;
  line-height: 1;
}
.photo-hint {
  font-size: 22rpx;
  margin-top: 8rpx;
}
.field {
  margin-bottom: 22rpx;
}
.row-2 {
  display: flex;
  gap: 16rpx;
}
.half {
  flex: 1;
}
.label {
  display: block;
  font-size: 24rpx;
  color: #475569;
  margin-bottom: 8rpx;
}
.input,
.picker-val {
  height: 76rpx;
  line-height: 76rpx;
  background: #f8fafc;
  border: 2rpx solid #e2e8f0;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
}
.submit-btn {
  margin-top: 16rpx;
  height: 86rpx;
  line-height: 86rpx;
  background: #e11d48;
  color: #ffffff;
  border-radius: 16rpx;
  font-size: 30rpx;
  font-weight: 700;
  border: none;
}
</style>
