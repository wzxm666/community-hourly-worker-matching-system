<template>
  <div class="page-card">
    <h3 class="page-title"><el-icon><List /></el-icon>我的接单</h3>
    <div class="filter-bar">
      <el-select v-model="orderStatus" placeholder="全部状态" clearable style="width: 140px" @change="load">
        <el-option v-for="(t, k) in STATUS" :key="k" :label="t" :value="Number(k)" />
      </el-select>
      <el-button :icon="Refresh" circle @click="load" />
    </div>

    <el-table :data="rows" v-loading="loading" size="small">
      <el-table-column prop="orderNo" label="订单号" width="150" />
      <el-table-column prop="skillName" label="服务项目" width="120" />
      <el-table-column prop="residentNickname" label="居民" width="110" />
      <el-table-column prop="serviceStart" label="服务开始" width="160" />
      <el-table-column prop="serviceEnd" label="结束" width="160" />
      <el-table-column label="金额/实得" width="130">
        <template #default="{ row }">￥{{ row.amount }} / ￥{{ row.workerIncome }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="TAG[row.orderStatus]">{{ STATUS[row.orderStatus] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.orderStatus === 2" link type="primary" @click="change(row, 'START')">开始服务</el-button>
          <el-button v-if="row.orderStatus === 3" link type="success" @click="change(row, 'FINISH')">提交完成</el-button>
          <span v-if="row.orderStatus === 1" class="muted">等待居民支付</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :total="total" layout="total, prev, pager, next" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { orderApi, workerApi } from '@/api'

const STATUS = { 1: '待支付', 2: '待服务', 3: '服务中', 4: '已完成', 5: '已取消', 6: '退款中' }
const TAG = { 1: 'warning', 2: 'success', 3: 'primary', 4: 'info', 5: 'danger', 6: 'warning' }
const rows = ref([])
const loading = ref(false)
const orderStatus = ref(null)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function load() {
  loading.value = true
  try {
    const data = await orderApi.list({ pageNum: page.value, pageSize: pageSize.value, orderStatus: orderStatus.value ?? '' })
    rows.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}
async function change(row, action) {
  if (action === 'START') {
    await ElMessageBox.confirm('确认开始本次服务？', '开始服务', { type: 'info' })
    await workerApi.changeStatus(row.orderId, { action })
    ElMessage.success('已开始服务')
  } else {
    await ElMessageBox.confirm('确认服务已完成？居民确认后将生成结算记录。', '提交完成', { type: 'warning' })
    await workerApi.changeStatus(row.orderId, { action })
    ElMessage.success('已提交完成')
  }
  load()
}
onMounted(load)
</script>
