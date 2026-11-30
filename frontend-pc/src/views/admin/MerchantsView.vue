<template>
  <div class="page-card">
    <div class="toolbar-row">
      <div class="toolbar-left">
        <el-input
          v-model="query.keyword"
          placeholder="搜索商户名称 / 编码 / 电话"
          clearable
          style="width: 260px"
          @keyup.enter="loadData"
          @clear="loadData"
        />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px" @change="loadData">
          <el-option label="正常营业" value="ACTIVE" />
          <el-option label="已停用" value="DISABLED" />
        </el-select>
        <el-button type="primary" @click="loadData">查询</el-button>
      </div>
      <el-button type="primary" @click="openCreate">+ 新增开户商户</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="code" label="商户编码" width="120" />
      <el-table-column prop="name" label="商户/档口名称" min-width="180" />
      <el-table-column label="联系人" width="160">
        <template #default="{ row }">
          <div>{{ row.contactName || '-' }}</div>
          <div style="font-size: 12px; color: #6b7280">{{ row.contactPhone || '' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="套餐配额" width="150">
        <template #default="{ row }">
          <div>服饰上限：{{ row.maxGarments }}</div>
          <div style="font-size: 12px; color: #6b7280">员工上限：{{ row.maxStaff }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="expireAt" label="到期时间" width="175" />
      <el-table-column label="状态" width="95">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'danger'">
            {{ row.status === 'ACTIVE' ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑/续期</el-button>
          <el-button
            link
            :type="row.status === 'ACTIVE' ? 'danger' : 'success'"
            @click="toggleStatus(row)"
          >
            {{ row.status === 'ACTIVE' ? '停用' : '启用' }}
          </el-button>
          <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top: 16px; display: flex; justify-content: flex-end">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <!-- 开户/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑/续期商户' : '新增商户开户'" width="560px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="商户名称" required>
          <el-input v-model="form.name" placeholder="例如：十三行潮流女装店" />
        </el-form-item>
        <el-form-item v-if="!editingId" label="商户编码" required>
          <el-input v-model="form.code" placeholder="唯一英文数字编码，如 M202601" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactName" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="到期时间" required>
          <el-date-picker
            v-model="form.expireAt"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择服务到期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="最大服饰数">
              <el-input-number v-model="form.maxGarments" :min="50" :step="500" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大员工数">
              <el-input-number v-model="form.maxStaff" :min="1" :max="200" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <template v-if="!editingId">
          <el-divider content-position="left">商户老板初始账号</el-divider>
          <el-form-item label="老板登录账号" required>
            <el-input v-model="form.ownerUsername" placeholder="建议填老板手机号" />
          </el-form-item>
          <el-form-item label="老板初始密码" required>
            <el-input v-model="form.ownerPassword" placeholder="至少6位" />
          </el-form-item>
          <el-form-item label="老板姓名">
            <el-input v-model="form.ownerNickname" placeholder="选填，默认商户名+店主" />
          </el-form-item>
        </template>

        <el-form-item label="平台备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">确定保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, type MerchantItem } from '@/api'

const loading = ref(false)
const saving = ref(false)
const rows = ref<MerchantItem[]>([])
const total = ref(0)
const query = reactive({ page: 1, size: 15, keyword: '', status: '' })

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  code: '',
  contactName: '',
  contactPhone: '',
  expireAt: '',
  maxGarments: 2000,
  maxStaff: 10,
  ownerUsername: '',
  ownerPassword: '',
  ownerNickname: '',
  remark: ''
})

async function loadData() {
  loading.value = true
  try {
    const res = await adminApi.listMerchants(query)
    rows.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  const nextYear = new Date()
  nextYear.setFullYear(nextYear.getFullYear() + 1)
  const iso = nextYear.toISOString().slice(0, 10) + ' 23:59:59'
  Object.assign(form, {
    name: '',
    code: 'M' + Date.now().toString().slice(-6),
    contactName: '',
    contactPhone: '',
    expireAt: iso,
    maxGarments: 2000,
    maxStaff: 10,
    ownerUsername: '',
    ownerPassword: '',
    ownerNickname: '',
    remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: MerchantItem) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    code: row.code,
    contactName: row.contactName || '',
    contactPhone: row.contactPhone || '',
    expireAt: row.expireAt,
    maxGarments: row.maxGarments,
    maxStaff: row.maxStaff,
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

async function submitForm() {
  saving.value = true
  try {
    if (editingId.value) {
      await adminApi.updateMerchant(editingId.value, {
        name: form.name,
        contactName: form.contactName,
        contactPhone: form.contactPhone,
        expireAt: form.expireAt,
        maxGarments: form.maxGarments,
        maxStaff: form.maxStaff,
        remark: form.remark
      })
      ElMessage.success('商户更新成功')
    } else {
      await adminApi.createMerchant({ ...form })
      ElMessage.success('商户开户成功，已自动初始化默认服饰分类')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row: MerchantItem) {
  const next = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await ElMessageBox.confirm(`确认要${next === 'DISABLED' ? '停用' : '启用'}商户【${row.name}】吗？`, '提示')
  await adminApi.updateMerchant(row.id, { status: next })
  ElMessage.success('状态已更新并实时生效')
  loadData()
}

async function resetPassword(row: MerchantItem) {
  const { value } = await ElMessageBox.prompt(`为商户【${row.name}】老板重置新密码（至少6位）`, '重置密码', {
    inputType: 'password'
  })
  await adminApi.resetOwnerPassword(row.id, value)
  ElMessage.success('老板密码已重置')
}

onMounted(loadData)
</script>
