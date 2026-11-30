import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { LoginUser } from '@/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string>(localStorage.getItem('ycc_token') || '')
  const user = ref<LoginUser | null>(
    localStorage.getItem('ycc_user') ? JSON.parse(localStorage.getItem('ycc_user')!) : null
  )

  const isLoggedIn = computed(() => Boolean(token.value && user.value))
  const isPlatformAdmin = computed(() => user.value?.role === 'PLATFORM_ADMIN')
  const isMerchantOwner = computed(() => user.value?.role === 'MERCHANT_OWNER')

  function setSession(data: LoginUser) {
    if (data.token) {
      token.value = data.token
      localStorage.setItem('ycc_token', data.token)
    }
    user.value = data
    localStorage.setItem('ycc_user', JSON.stringify(data))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('ycc_token')
    localStorage.removeItem('ycc_user')
  }

  return { token, user, isLoggedIn, isPlatformAdmin, isMerchantOwner, setSession, logout }
})
