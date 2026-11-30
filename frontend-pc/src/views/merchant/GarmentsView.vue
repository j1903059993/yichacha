<template>
  <div class="page-card">
    <div class="toolbar-row">
      <div class="toolbar-left">
        <el-input
          v-model="query.keyword"
          placeholder="输款号 / 名称 / 拼音首字母 / 条码极速查价..."
          clearable
          style="width: 300px"
          @input="debouncedSearch"
          @clear="loadData"
        />
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 130px" @change="loadData">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 110px" @change="loadData">
          <el-option label="在售" value="ON_SALE" />
          <el-option label="下架" value="OFF_SALE" />
        </el-select>
      </div>
      <div style="display: flex; gap: 10px; align-items: center">
        <el-switch
          v-model="privacyMode"
          active-text="顾客视角（隐藏底/成本价）"
          inactive-text="内部视角"
        />
        <el-button @click="openCopyLatest">复制上一款</el-button>
        <el-button type="primary" @click="openCreate">+ 录入新服饰</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column label="图片" width="76">
        <template #default="{ row }">
          <el-image
            v-if="row.coverImage"
            :src="row.coverImage"
            :preview-src-list="[row.coverImage]"
            fit="cover"
            style="width: 50px; height: 50px; border-radius: 6px"
            preview-teleported
          />
          <div v-else class="no-img">无图</div>
        </template>
      </el-table-column>
      <el-table-column prop="styleNo" label="款号" width="115" />
      <el-table-column label="服饰名称 / 规格" min-width="220">
        <template #default="{ row }">
          <div style="font-weight: 600">{{ row.name }}</div>
          <div style="font-size: 12px; color: #6b7280; margin-top: 2px">
            <span v-if="row.categoryName">[{{ row.categoryName }}] </span>
            <span v-if="row.colors">色：{{ row.colors }} </span>
            <span v-if="row.sizes">码：{{ row.sizes }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="对外报价" width="180">
        <template #default="{ row }">
          <div class="price-retail">零售：¥{{ row.retailPrice }}</div>
          <div v-if="row.wholesalePrice != null" class="price-wholesale">批发：¥{{ row.wholesalePrice }}</div>
        </template>
      </el-table-column>
      <el-table-column v-if="!privacyMode" label="内部参考价" width="150">
        <template #default="{ row }">
          <div v-if="row.floorPrice != null" style="font-size: 13px; color: #d97706">底价：¥{{ row.floorPrice }}</div>
          <div v-if="row.costPrice != null" class="price-cost">成本：¥{{ row.costPrice }}</div>
          <div v-else-if="auth.user?.role === 'MERCHANT_STAFF'" class="price-cost">成本：无权查看</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="85">
        <template #default="{ row }">
          <el-tag :type="row.status === 'ON_SALE' ? 'success' : 'info'" size="small">
            {{ row.status === 'ON_SALE' ? '在售' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="toggleSale(row)">
            {{ row.status === 'ON_SALE' ? '下架' : '上架' }}
          </el-button>
          <el-button link type="danger" @click="removeItem(row)">删除</el-button>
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

    <!-- 录入/编辑服饰弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑服饰' : '录入新服饰'" width="620px">
      <el-form :model="form" label-width="95px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="款号" required>
              <el-input v-model="form.styleNo" placeholder="如：YC8805" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" clearable placeholder="选择分类" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="服饰名称" required>
          <el-input v-model="form.name" placeholder="如：法式气质收腰连衣裙（自动建拼音索引）" />
        </el-form-item>

        <el-form-item label="主图上传">
          <div style="display: flex; align-items: center; gap: 12px">
            <el-image
              v-if="form.coverImage"
              :src="form.coverImage"
              fit="cover"
              style="width: 72px; height: 72px; border-radius: 8px; border: 1px solid #e5e7eb"
            />
            <input type="file" accept="image/*" @change="onFileSelect" />
          </div>
        </el-form-item>

        <el-divider content-position="left">统一价格设置（二期可扩展按 SKU 独立价）</el-divider>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="对外零售价" required>
              <el-input-number v-model="form.retailPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批发拿货价">
              <el-input-number v-model="form.wholesalePrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最低底价">
              <el-input-number v-model="form.floorPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col v-if="auth.isMerchantOwner" :span="12">
            <el-form-item label="进货成本价">
              <el-input-number v-model="form.costPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="可选颜色">
              <el-input v-model="form.colors" placeholder="黑色,米白,卡其" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可选尺码">
              <el-input v-model="form.sizes" placeholder="S,M,L,XL" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="季节">
              <el-select v-model="form.season" clearable style="width: 100%">
                <el-option v-for="s in ['春', '夏', '秋', '冬', '四季']" :key="s" :label="s" :value="s" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="吊牌条码">
              <el-input v-model="form.barcode" placeholder="选填，便于扫码查价" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="面料 / 备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="版型、面料、尺码建议等卖点" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存服饰</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantApi, uploadImage, type CategoryItem, type GarmentItem } from '@/api'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const loading = ref(false)
const saving = ref(false)
const privacyMode = ref(false)
const categories = ref<CategoryItem[]>([])
const rows = ref<GarmentItem[]>([])
const total = ref(0)

const query = reactive<{
  page: number
  size: number
  keyword: string
  categoryId?: number
  status: string
}>({ page: 1, size: 15, keyword: '', categoryId: undefined, status: '' })

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  styleNo: '',
  name: '',
  categoryId: undefined as number | undefined,
  coverImage: '',
  retailPrice: 0,
  wholesalePrice: undefined as number | undefined,
  floorPrice: undefined as number | undefined,
  costPrice: undefined as number | undefined,
  colors: '',
  sizes: 'S,M,L',
  season: '四季',
  barcode: '',
  remark: '',
  pricingMode: 'UNIFIED',
  status: 'ON_SALE'
})

let timer: ReturnType<typeof setTimeout> | null = null
function debouncedSearch() {
  if (timer) clearTimeout(timer)
  timer = setTimeout(() => {
    query.page = 1
    loadData()
  }, 200)
}

async function loadData() {
  loading.value = true
  try {
    const res = await merchantApi.searchGarments(query)
    rows.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  categories.value = await merchantApi.listCategories()
}

function resetForm() {
  Object.assign(form, {
    styleNo: '',
    name: '',
    categoryId: categories.value[0]?.id,
    coverImage: '',
    retailPrice: 0,
    wholesalePrice: undefined,
    floorPrice: undefined,
    costPrice: undefined,
    colors: '',
    sizes: 'S,M,L',
    season: '四季',
    barcode: '',
    remark: '',
    pricingMode: 'UNIFIED',
    status: 'ON_SALE'
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

async function openCopyLatest() {
  const latest = await merchantApi.latestGarment()
  if (!latest) {
    ElMessage.info('还没有可复制的历史服饰，请直接录入')
    openCreate()
    return
  }
  editingId.value = null
  Object.assign(form, {
    styleNo: '',
    name: latest.name,
    categoryId: latest.categoryId ?? undefined,
    coverImage: '',
    retailPrice: latest.retailPrice,
    wholesalePrice: latest.wholesalePrice ?? undefined,
    floorPrice: latest.floorPrice ?? undefined,
    costPrice: latest.costPrice ?? undefined,
    colors: latest.colors || '',
    sizes: latest.sizes || '',
    season: latest.season || '四季',
    barcode: '',
    remark: latest.remark || '',
    pricingMode: 'UNIFIED',
    status: 'ON_SALE'
  })
  dialogVisible.value = true
  ElMessage.success('已填充上一款信息，请输入新款号并传图')
}

function openEdit(row: GarmentItem) {
  editingId.value = row.id
  Object.assign(form, {
    styleNo: row.styleNo,
    name: row.name,
    categoryId: row.categoryId ?? undefined,
    coverImage: row.coverImage || '',
    retailPrice: row.retailPrice,
    wholesalePrice: row.wholesalePrice ?? undefined,
    floorPrice: row.floorPrice ?? undefined,
    costPrice: row.costPrice ?? undefined,
    colors: row.colors || '',
    sizes: row.sizes || '',
    season: row.season || '',
    barcode: row.barcode || '',
    remark: row.remark || '',
    pricingMode: row.pricingMode || 'UNIFIED',
    status: row.status
  })
  dialogVisible.value = true
}

async function onFileSelect(e: Event) {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  const url = await uploadImage(file)
  form.coverImage = url
  ElMessage.success('图片上传成功')
}

async function submitForm() {
  if (!form.styleNo.trim() || !form.name.trim()) {
    ElMessage.warning('请填写款号和服饰名称')
    return
  }
  saving.value = true
  try {
    const payload = {
      ...form,
      images: form.coverImage ? [form.coverImage] : []
    }
    if (editingId.value) {
      await merchantApi.updateGarment(editingId.value, payload)
      ElMessage.success('服饰更新成功')
    } else {
      await merchantApi.createGarment(payload)
      ElMessage.success('服饰录入成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function toggleSale(row: GarmentItem) {
  const next = row.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'
  await merchantApi.updateGarmentStatus(row.id, next)
  ElMessage.success(next === 'ON_SALE' ? '已重新上架' : '已下架')
  loadData()
}

async function removeItem(row: GarmentItem) {
  await ElMessageBox.confirm(`确认删除服饰【${row.styleNo} ${row.name}】吗？`, '提示', { type: 'warning' })
  await merchantApi.deleteGarment(row.id)
  ElMessage.success('已删除')
  loadData()
}

onMounted(async () => {
  await loadCategories()
  await loadData()
})
</script>

<style scoped>
.no-img {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  background: #f3f4f6;
  color: #9ca3af;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
