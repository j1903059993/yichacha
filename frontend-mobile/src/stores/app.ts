import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export interface MobileUser {
  token?: string
  userId: number
  merchantId?: number | null
  merchantName?: string | null
  username: string
  nickname: string
  role: string
}

export interface GarmentCard {
  id: number
  categoryId?: number | null
  categoryName?: string
  styleNo: string
  name: string
  colors?: string
  sizes?: string
  season?: string
  coverImage?: string
  costPrice?: number | null
  wholesalePrice?: number | null
  retailPrice: number
  floorPrice?: number | null
  remark?: string
  status: string
}

export interface BasketItem {
  garmentId: number
  styleNo: string
  name: string
  coverImage?: string
  retailPrice: number
  wholesalePrice: number
  unitPrice: number
  quantity: number
  specText: string
}

export const useAppStore = defineStore('mobileApp', () => {
  const token = ref<string>(uni.getStorageSync('ycc_mobile_token') || '')
  const user = ref<MobileUser | null>(uni.getStorageSync('ycc_mobile_user') || null)
  /** 防窥模式（顾客视角）：默认关闭；开启后隐藏成本价与最低底价 */
  const privacyMode = ref<boolean>(Boolean(uni.getStorageSync('ycc_privacy_mode')))
  /** 报价篮 */
  const basket = ref<BasketItem[]>([])
  const priceTier = ref<'RETAIL' | 'WHOLESALE'>('RETAIL')

  const isLoggedIn = computed(() => Boolean(token.value && user.value))
  const basketCount = computed(() => basket.value.reduce((sum, item) => sum + item.quantity, 0))
  const basketOriginalAmount = computed(() =>
    Number(basket.value.reduce((sum, item) => sum + item.unitPrice * item.quantity, 0).toFixed(2))
  )

  function setSession(data: MobileUser) {
    if (data.token) {
      token.value = data.token
      uni.setStorageSync('ycc_mobile_token', data.token)
    }
    user.value = data
    uni.setStorageSync('ycc_mobile_user', data)
  }

  function logout() {
    token.value = ''
    user.value = null
    basket.value = []
    uni.removeStorageSync('ycc_mobile_token')
    uni.removeStorageSync('ycc_mobile_user')
  }

  function togglePrivacy(val?: boolean) {
    privacyMode.value = typeof val === 'boolean' ? val : !privacyMode.value
    uni.setStorageSync('ycc_privacy_mode', privacyMode.value)
  }

  function addToBasket(g: GarmentCard) {
    const existing = basket.value.find((i) => i.garmentId === g.id)
    if (existing) {
      existing.quantity += 1
      return
    }
    const retail = Number(g.retailPrice || 0)
    const wholesale = Number(g.wholesalePrice ?? g.retailPrice ?? 0)
    basket.value.push({
      garmentId: g.id,
      styleNo: g.styleNo,
      name: g.name,
      coverImage: g.coverImage,
      retailPrice: retail,
      wholesalePrice: wholesale,
      unitPrice: priceTier.value === 'WHOLESALE' ? wholesale : retail,
      quantity: 1,
      specText: [g.colors, g.sizes].filter(Boolean).join(' / ')
    })
  }

  function switchPriceTier(tier: 'RETAIL' | 'WHOLESALE') {
    priceTier.value = tier
    basket.value.forEach((item) => {
      item.unitPrice = tier === 'WHOLESALE' ? item.wholesalePrice : item.retailPrice
    })
  }

  function removeBasketItem(garmentId: number) {
    basket.value = basket.value.filter((i) => i.garmentId !== garmentId)
  }

  function clearBasket() {
    basket.value = []
  }

  function buildWechatQuoteText(customerName: string, discountAmount: number, footer?: string): string {
    const total = Math.max(0, basketOriginalAmount.value - discountAmount)
    const lines: string[] = []
    lines.push(`【${user.value?.merchantName || '衣查查'} · 服饰报价单】`)
    if (customerName.trim()) {
      lines.push(`顾客：${customerName.trim()}`)
    }
    lines.push(`报价类型：${priceTier.value === 'WHOLESALE' ? '批发拿货价' : '零售精选价'}`)
    lines.push('------------------------')
    basket.value.forEach((item, idx) => {
      const sub = (item.unitPrice * item.quantity).toFixed(2)
      lines.push(`${idx + 1}. [${item.styleNo}] ${item.name}`)
      lines.push(`   单价 ¥${item.unitPrice} × ${item.quantity}件 = ¥${sub}`)
    })
    lines.push('------------------------')
    if (discountAmount > 0) {
      lines.push(`原价合计：¥${basketOriginalAmount.value.toFixed(2)}`)
      lines.push(`专属优惠：-¥${discountAmount.toFixed(2)}`)
    }
    lines.push(`最终报价：¥${total.toFixed(2)}`)
    if (footer) {
      lines.push(footer)
    }
    return lines.join('\n')
  }

  return {
    token,
    user,
    privacyMode,
    basket,
    priceTier,
    isLoggedIn,
    basketCount,
    basketOriginalAmount,
    setSession,
    logout,
    togglePrivacy,
    addToBasket,
    switchPriceTier,
    removeBasketItem,
    clearBasket,
    buildWechatQuoteText
  }
})
