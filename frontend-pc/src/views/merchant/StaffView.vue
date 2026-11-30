<template>
  <div class="page-card">
    <div class="toolbar-row">
      <div>
        <h3 style="margin: 0">员工账号与权限</h3>
        <div style="font-size: 12px; color: #6b7280; margin-top: 4px">
          店员账号在接口层自动屏蔽「进货成本价」，仅可查看零售/批发/底价用于查价和报价
        </div>
      </div>
      <el-button type="primary" @click="visible = true">+ 新增店员</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="username" label="登录账号" width="160" />
      <el-table-column prop="nickname" label="姓名" width="140" />
      <el-table-column prop="phone" label="手机号" width="150" />
      <el-table-column label="角色" width="120">
        <template #default="{ row }">
          <el-tag :type="row.role === 'MERCHANT_OWNER' ? 'warning' : 'info'">
            {{ row.role === 'MERCHANT_OWNER' ? '老板' : '店员' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="95">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ row.status === 'ACTIVE' ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastLoginAt" label="最近登录" width="175" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <template v-if="row.role !== 'MERCHANT_OWNER'">
            <el-button link :type="row.status === 'ACTIVE' ? 'danger' : 'success'" @click="toggle(row)">
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
          </template>
          <span v-else style="font-size: 12px; color: #9ca3af">主账号</span>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="新增店员账号" width="440px">
      <el-form :model="form" label-width="85px">
        <el-form-item label="登录账号" required>
          <el-input v-model="form.username" placeholder="建议填手机号或英文名" />
        </el-form-item>
        <el-form-item label="初始密码" required>
          <el-input v-model="form.password" placeholder="至少6位" />
        </el-form-item>
        <el-form-item label="店员姓名" required>
          <el-input v-model="form.nickname" placeholder="如：小芳" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="create">确认创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantApi, type StaffItem } from '@/api'

const loading = ref(false)
const rows = ref<StaffItem[]>([])
const visible = ref(false)
const form = reactive({ username: '', password: '', nickname: '', phone: '' })

async function loadData() {
  loading.value = true
  try {
    rows.value = await merchantApi.listStaff()
  } finally {
    loading.value = false
  }
}

async function create() {
  await merchantApi.createStaff({ ...form })
  ElMessage.success('店员账号创建成功')
  visible.value = false
  Object.assign(form, { username: '', password: '', nickname: '', phone: '' })
  loadData()
}

async function toggle(row: StaffItem) {
  const next = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await merchantApi.toggleStaffStatus(row.id, next)
  ElMessage.success('已更新状态')
  loadData()
}

async function resetPwd(row: StaffItem) {
  const { value } = await ElMessageBox.prompt(`重置【${row.nickname}】的登录密码（至少6位）`, '重置密码', {
    inputType: 'password'
  })
  await merchantApi.resetStaffPassword(row.id, value)
  ElMessage.success('密码已重置')
}

onMounted(loadData)
</script>
