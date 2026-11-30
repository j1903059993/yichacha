import http, { type PageResult } from './http'

export interface LoginUser {
  token?: string
  userId: number
  merchantId?: number | null
  merchantName?: string | null
  username: string
  nickname: string
  role: 'PLATFORM_ADMIN' | 'MERCHANT_OWNER' | 'MERCHANT_STAFF'
}

export interface MerchantItem {
  id: number
  name: string
  code: string
  contactName?: string
  contactPhone?: string
  address?: string
  logoUrl?: string
  quoteFooter?: string
  status: 'ACTIVE' | 'DISABLED'
  expireAt: string
  maxGarments: number
  maxStaff: number
  remark?: string
  createdAt?: string
}

export interface CategoryItem {
  id: number
  name: string
  sortOrder: number
}

export interface GarmentItem {
  id: number
  categoryId?: number | null
  categoryName?: string
  styleNo: string
  name: string
  pinyin?: string
  barcode?: string
  season?: string
  fabric?: string
  colors?: string
  sizes?: string
  coverImage?: string
  images?: string[]
  tags?: string[]
  pricingMode: 'UNIFIED' | 'SKU_OVERRIDE'
  costPrice?: number | null
  wholesalePrice?: number | null
  retailPrice: number
  floorPrice?: number | null
  remark?: string
  status: 'ON_SALE' | 'OFF_SALE'
  updatedAt?: string
}

export interface StaffItem {
  id: number
  username: string
  nickname: string
  phone?: string
  role: string
  status: 'ACTIVE' | 'DISABLED'
  lastLoginAt?: string
}

export interface QuoteRecordItem {
  id: number
  quoteNo: string
  operatorName?: string
  customerName?: string
  priceTier: string
  itemsJson: string
  originalAmount: number
  discountAmount: number
  totalAmount: number
  remark?: string
  createdAt: string
}

export const authApi = {
  login: (data: { username: string; password: string }) =>
    http.post<never, LoginUser>('/auth/login', data),
  me: () => http.get<never, LoginUser>('/auth/me')
}

export const adminApi = {
  dashboard: () =>
    http.get<
      never,
      {
        totalMerchants: number
        activeMerchants: number
        expiringSoon: number
        totalGarments: number
        totalQuotes: number
      }
    >('/admin/dashboard'),
  listMerchants: (params: { page?: number; size?: number; keyword?: string; status?: string }) =>
    http.get<never, PageResult<MerchantItem>>('/admin/merchants', { params }),
  createMerchant: (data: Record<string, unknown>) =>
    http.post<never, MerchantItem>('/admin/merchants', data),
  updateMerchant: (id: number, data: Record<string, unknown>) =>
    http.put<never, MerchantItem>(`/admin/merchants/${id}`, data),
  resetOwnerPassword: (id: number, password: string) =>
    http.post<never, void>(`/admin/merchants/${id}/reset-owner-password`, { password })
}

export const merchantApi = {
  getProfile: () => http.get<never, MerchantItem>('/merchant/profile'),
  updateProfile: (data: Record<string, unknown>) =>
    http.put<never, MerchantItem>('/merchant/profile', data),

  listCategories: () => http.get<never, CategoryItem[]>('/merchant/categories'),
  createCategory: (data: { name: string; sortOrder: number }) =>
    http.post<never, CategoryItem>('/merchant/categories', data),
  updateCategory: (id: number, data: { name: string; sortOrder: number }) =>
    http.put<never, CategoryItem>(`/merchant/categories/${id}`, data),
  deleteCategory: (id: number) => http.delete<never, void>(`/merchant/categories/${id}`),

  searchGarments: (params: Record<string, unknown>) =>
    http.get<never, PageResult<GarmentItem>>('/merchant/garments', { params }),
  latestGarment: () => http.get<never, GarmentItem | null>('/merchant/garments/latest'),
  createGarment: (data: Record<string, unknown>) =>
    http.post<never, GarmentItem>('/merchant/garments', data),
  updateGarment: (id: number, data: Record<string, unknown>) =>
    http.put<never, GarmentItem>(`/merchant/garments/${id}`, data),
  updateGarmentStatus: (id: number, status: 'ON_SALE' | 'OFF_SALE') =>
    http.patch<never, void>(`/merchant/garments/${id}/status`, { status }),
  deleteGarment: (id: number) => http.delete<never, void>(`/merchant/garments/${id}`),

  listStaff: () => http.get<never, StaffItem[]>('/merchant/staff'),
  createStaff: (data: { username: string; password: string; nickname: string; phone?: string }) =>
    http.post<never, StaffItem>('/merchant/staff', data),
  toggleStaffStatus: (id: number, status: 'ACTIVE' | 'DISABLED') =>
    http.patch<never, void>(`/merchant/staff/${id}/status`, { status }),
  resetStaffPassword: (id: number, password: string) =>
    http.post<never, void>(`/merchant/staff/${id}/reset-password`, { password }),

  listQuotes: (params: { page?: number; size?: number; keyword?: string }) =>
    http.get<never, PageResult<QuoteRecordItem>>('/merchant/quotes', { params }),
  deleteQuote: (id: number) => http.delete<never, void>(`/merchant/quotes/${id}`)
}

export const uploadImage = async (file: File): Promise<string> => {
  const form = new FormData()
  form.append('file', file)
  const res = await http.post<never, { url: string }>('/upload/image', form, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
  return res.url
}
