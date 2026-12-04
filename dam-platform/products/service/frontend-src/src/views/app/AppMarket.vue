<template>
  <div class="market-page">
    <div class="page-head">
      <div>
        <h2 class="page-title">数据市场</h2>
        <p class="page-desc">数据产品上架、订阅审批、计量和评价。</p>
      </div>
      <el-tag type="success" effect="plain">DAPP / MKT</el-tag>
    </div>
    <el-row :gutter="16" class="stats">
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.products || 0 }}</b><span>数据产品</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.published || 0 }}</b><span>已上架</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.subscriptions || 0 }}</b><span>订阅</span></div></el-card></el-col>
      <el-col :xs="12" :md="6"><el-card shadow="never"><div class="stat"><b>{{ overview.meteringRecords || 0 }}</b><span>计量记录</span></div></el-card></el-col>
    </el-row>
    <el-tabs v-model="tab">
      <el-tab-pane label="数据产品" name="products">
        <el-table :data="products" size="small" border>
          <el-table-column prop="code" label="编码" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="category" label="分类" />
          <el-table-column prop="owner_name" label="Owner" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="price" label="价格" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button v-if="row.status !== 'PUBLISHED'" size="small" @click="publish(row.id)">上架</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="订阅" name="subscriptions">
        <el-table :data="subscriptions" size="small" border>
          <el-table-column prop="product_id" label="产品" />
          <el-table-column prop="subscriber" label="订阅方" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="created_at" label="申请时间" />
          <el-table-column label="操作">
            <template #default="{ row }">
              <el-button v-if="row.status === 'PENDING'" size="small" @click="approve(row.id)">通过</el-button>
              <el-button v-if="row.status === 'PENDING'" size="small" @click="reject(row.id)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="计量" name="metering">
        <el-table :data="metering" size="small" border>
          <el-table-column prop="product_id" label="产品" />
          <el-table-column prop="usage_count" label="用量" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="period" label="周期" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="账单" name="bills">
        <el-table :data="bills" size="small" border>
          <el-table-column prop="period" label="周期" />
          <el-table-column prop="product_id" label="产品" />
          <el-table-column prop="usage_count" label="用量" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="status" label="状态" />
          <el-table-column label="操作"><template #default="{ row }"><el-button v-if="row.status === 'PENDING'" size="small" @click="pay(row.id)">支付</el-button><el-button size="small" @click="invoice(row.id)">开票</el-button></template></el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="发票" name="invoices">
        <el-table :data="invoices" size="small" border>
          <el-table-column prop="bill_id" label="账单" />
          <el-table-column prop="invoice_no" label="发票号" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="status" label="状态" />
          <el-table-column prop="created_at" label="时间" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="评价" name="ratings">
        <el-table :data="ratings" size="small" border>
          <el-table-column prop="product_id" label="产品" />
          <el-table-column prop="user_name" label="用户" />
          <el-table-column prop="score" label="评分" />
          <el-table-column prop="comment" label="评价" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { marketApi, marketBillingApi } from '@/api'
import { ElMessage } from 'element-plus'
const tab = ref('products')
const overview = ref<any>({})
const products = ref<any[]>([])
const subscriptions = ref<any[]>([])
const metering = ref<any[]>([])
const ratings = ref<any[]>([])
const bills = ref<any[]>([])
const invoices = ref<any[]>([])
async function load() {
  const [o, p, s, m, r, b, inv] = await Promise.all([
    marketApi.overview(), marketApi.products(), marketApi.subscriptions(), marketApi.metering(), marketApi.ratings(), marketBillingApi.bills(), marketBillingApi.invoices()
  ])
  overview.value = o.data || {}
  products.value = p.data || []
  subscriptions.value = s.data || []
  metering.value = m.data || []
  ratings.value = r.data || []
  bills.value = b.data || []
  invoices.value = inv.data || []
}
async function publish(id: number) { await marketApi.publish(id); ElMessage.success('已上架'); await load() }
async function approve(id: number) { await marketApi.approve(id); ElMessage.success('已通过'); await load() }
async function invoice(id: number) { await marketBillingApi.invoice(id); ElMessage.success('已开票'); await load() }
async function pay(id: number) { await marketBillingApi.pay(id); ElMessage.success('已支付'); await load() }
async function reject(id: number) { await marketApi.reject(id); ElMessage.success('已拒绝'); await load() }
onMounted(load)
</script>
<style scoped>
.market-page { padding: 4px 0; }
.stats { margin-bottom: 16px; }
.stat b { display: block; font-size: 26px; }
.stat span { color: #6b7280; font-size: 12px; }
</style>
