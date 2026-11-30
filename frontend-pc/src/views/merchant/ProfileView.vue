<template>
  <div class="page-card" style="max-width: 640px">
    <h3 style="margin-top: 0">店铺资料与报价单设置</h3>
    <el-form :model="form" label-width="110px">
      <el-form-item label="店铺名称">
        <el-input v-model="form.name" :disabled="!auth.isMerchantOwner" />
      </el-form-item>
      <el-form-item label="商户编码">
        <el-input v-model="form.code" disabled />
      </el-form-item>
      <el-form-item label="联系人">
        <el-input v-model="form.contactName" :disabled="!auth.isMerchantOwner" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.contactPhone" :disabled="!auth.isMerchantOwner" />
      </el-form-item>
      <el-form-item label="档口/门店地址">
        <el-input v-model="form.address" :disabled="!auth.isMerchantOwner" />
      </el-form-item>
      <el-form-item label="报价单底部说明">
        <el-input
          v-model="form.quoteFooter"
          type="textarea"
          :rows="2"
          :disabled="!auth.isMerchantOwner"
          placeholder="例如：档口现货直发，报价当日有效"
        />
      </el-form-item>
      <el-form-item label="服务到期时间">
        <el-tag type="info">{{ form.expireAt }}</el-tag>
      </el-form-item>
      <el-form-item v-if="auth.isMerchantOwner">
        <el-button type="primary" :loading="saving" @click="save">保存店铺资料</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { merchantApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const saving = ref(false)
const form = reactive({
  name: '',
  code: '',
  contactName: '',
  contactPhone: '',
  address: '',
  quoteFooter: '',
  expireAt: ''
})

onMounted(async () => {
  const res = await merchantApi.getProfile()
  Object.assign(form, res)
})

async function save() {
  saving.value = true
  try {
    await merchantApi.updateProfile({
      name: form.name,
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      address: form.address,
      quoteFooter: form.quoteFooter
    })
    ElMessage.success('店铺资料已保存')
  } finally {
    saving.value = false
  }
}
</script>
