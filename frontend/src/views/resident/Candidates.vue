<template>
  <div>
    <div class="page-card">
      <h3 class="page-title"><el-icon><Star /></el-icon>候选推荐</h3>
      <el-descriptions v-if="demand" :column="3" border size="small">
        <el-descriptions-item label="需求单号">{{ demand.demandNo }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ demand.title }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ STATUS[demand.status] }}</el-descriptions-item>
        <el-descriptions-item label="服务项目">{{ demand.skillNames?.join('、') }}</el-descriptions-item>
        <el-descriptions-item label="服务时段" :span="2">{{ demand.serviceStart }} ~ {{ demand.serviceEnd }}</el-descriptions-item>
      </el-descriptions>

      <div class="filter-bar mt12">
        <el-button type="primary" :icon="Refresh" :loading="loading" @click="load(true)">重新计算推荐</el-button>
        <span class="muted">一级硬过滤：技能全覆盖、服务半径、可服务时段、资质有效；二级排序权重：评价 40% / 完成率 25% / 响应 20% / 价格 15%</span>
      </div>

      <el-alert v-if="reason" :title="reason" type="warning" :closable="false" show-icon />

      <el-table :data="rows" v-loading="loading" size="small" class="mt12">
        <el-table-column label="排名" width="70">
          <template #default="{ row }">
            <el-tag :type="row.rankNo <= 3 ? 'danger' : 'info'" effect="dark" size="small">{{ row.rankNo }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="钟点工" width="110" />
        <el-table-column prop="distance" label="距离(米)" width="100" />
        <el-table-column prop="scoreReview" label="评价分" width="90" />
        <el-table-column prop="scoreFinish" label="完成率分" width="95" />
        <el-table-column prop="scoreResponse" label="响应分" width="90" />
        <el-table-column prop="scorePrice" label="价格分" width="90" />
        <el-table-column prop="totalScore" label="加权总分" width="100">
          <template #default="{ row }">
            <strong style="color: #f56c6c">{{ row.totalScore }}</strong>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="choose(row)">选 TA 下单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { demandApi, orderApi } from '@/api'

const STATUS = { 0: '待推荐', 1: '已接单', 2: '服务中', 3: '已完成', 4: '已取消', 5: '已过期' }
const route = useRoute()
const r = useRouter()
const demandId = Number(route.params.demandId)
const rows = ref([])
const demand = ref(null)
const reason = ref('')
const loading = ref(false)

async function loadInfo() {
  const data = await demandApi.list({ pageNum: 1, pageSize: 100 })
  demand.value = data.list.find((d) => d.demandId === demandId) || null
}
async function load(refresh = false) {
  loading.value = true
  try {
    const data = await demandApi.candidates(demandId, refresh)
    rows.value = data.list
    reason.value = data.filterReason
    if (refresh) ElMessage.success(rows.value.length ? `已重新计算，共 ${rows.value.length} 位候选` : '重新计算完成，暂无候选')
  } finally {
    loading.value = false
  }
}

async function choose(row) {
  await ElMessageBox.confirm(
    `确认为「${row.nickname}」下单？下单后需求将锁定，不可再选择其他钟点工。`,
    '确认下单',
    { type: 'warning' }
  )
  const data = await orderApi.create({ demandId, workerId: row.workerId })
  ElMessage.success(`下单成功，订单号 ${data.orderNo}，应付 ￥${data.amount}`)
  const go = await ElMessageBox.confirm('是否立即进行模拟支付？', '下一步', {
    confirmButtonText: '去模拟支付',
    cancelButtonText: '稍后再说',
    type: 'info'
  }).catch(() => false)
  r.push('/app/order')
  if (go) ElMessage.info('请在订单列表点击「模拟支付」完成支付')
}

onMounted(async () => {
  await loadInfo()
  await load(false)
})
</script>
