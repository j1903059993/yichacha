<template>
  <div class="page-card">
    <div class="toolbar-row">
      <div class="toolbar-left">
        <el-input
          v-model="query.keyword"
          placeholder="搜索顾客称呼 / 报价单号 / 备注"
          clearable
          style="width: 260px"
          @keyup.enter="loadData"
          @clear="loadData"
        />
        <el-button type="primary" @click="loadData">查询</el-button>
      </div>
      <span style="font-size: 13px; color: #6b7280">手机端与 PC 端生成的报价单均会同步归档到此</span>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="quoteNo" label="报价单号" width="190" />
      <el-table-column prop="customerName" label="顾客/微信备注" width="150">
        <template #default="{ row }">{{ row.customerName || '散客' }}</template>
      </el-table-column>
      <el-table-column label="报价口径" width="95">
        <template #default="{ row }">
          <el-tag size="small" :type="row.priceTier === 'WHOLESALE' ? 'primary' : 'danger'">
            {{ row.priceTier === 'WHOLESALE' ? '批发' : '零售' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报价商品明细" min-width="260">
        <template #default="{ row }">
          <div v-for="(item, idx) in parseItems(row.itemsJson)" :key="idx" style="font-size: 13px">
            {{ item.styleNo }} {{ item.name }} × {{ item.quantity }}（¥{{ item.unitPrice }}）
          </div>
        </template>
      </el-table-column>
      <el-table-column label="最终报价" width="130">
        <template #default="{ row }">
          <div class="price-retail">¥{{ row.totalAmount }}</div>
          <div v-if="row.discountAmount > 0" style="font-size: 12px; color: #16a34a">
            优惠 -¥{{ row.discountAmount }}
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="operatorName" label="报价人" width="100" />
      <el-table-column prop="createdAt" label="时间" width="170" />
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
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
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantApi, type QuoteRecordItem } from '@/api'

const loading = ref(false)
const rows = ref<QuoteRecordItem[]>([])
const total = ref(0)
const query = reactive({ page: 1, size: 15, keyword: '' })

function parseItems(json: string): Array<{ styleNo: string; name: string; quantity: number; unitPrice: number }> {
  try {
    return JSON.parse(json)
  } catch {
    return []
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await merchantApi.listQuotes(query)
    rows.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function removeItem(row: QuoteRecordItem) {
  await ElMessageBox.confirm(`确认删除报价单【${row.quoteNo}】吗？`, '提示', { type: 'warning' })
  await merchantApi.deleteQuote(row.id)
  ElMessage.success('已删除')
  loadData()
}

onMounted(loadData)
</script>
