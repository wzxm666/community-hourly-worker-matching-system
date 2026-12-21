<template>
  <div class="page-card">
    <h3 class="page-title"><el-icon><Tickets /></el-icon>我的需求与订单</h3>

    <!-- 顶部双 Tab：需求（发单→找钟点工）/ 订单（支付→服务→评价） -->
    <el-tabs v-model="tab" @tab-change="onTabChange">
      <!-- ================= Tab 1：我的需求 ================= -->
      <el-tab-pane label="我的需求" name="demand">
        <div class="filter-bar">
          <el-select v-model="status" placeholder="全部状态" clearable style="width: 150px" @change="loadDemand">
            <el-option v-for="(t, k) in D_STATUS" :key="k" :label="t" :value="Number(k)" />
          </el-select>
          <el-button type="primary" plain @click="$router.push('/app/demand')">发布新需求</el-button>
          <el-button :icon="Refresh" circle @click="loadDemand" />
        </div>

        <el-table :data="demandRows" v-loading="demandLoading" size="small">
          <el-table-column prop="demandNo" label="需求单号" width="150" />
          <el-table-column prop="title" label="标题" min-width="130" />
          <el-table-column label="服务项目" min-width="160">
            <template #default="{ row }">
              <el-tag v-for="n in row.skillNames" :key="n" size="small" class="tag-gap">{{ n }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="addressText" label="服务地址" min-width="180" show-overflow-tooltip />
          <el-table-column prop="serviceStart" label="期望开始" width="160" />
          <el-table-column prop="durationHours" label="时长(h)" width="80" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="D_TAG[row.status]">{{ D_STATUS[row.status] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" link type="primary" @click="$router.push(`/app/candidates/${row.id}`)">查看候选</el-button>
              <el-button v-else link type="primary" @click="tab = 'order'">查看订单</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pager">
          <el-pagination v-model:current-page="demandPage" v-model:page-size="pageSize" :total="demandTotal"
            layout="total, prev, pager, next" @current-change="loadDemand" />
        </div>
      </el-tab-pane>

      <!-- ================= Tab 2：我的订单 ================= -->
      <el-tab-pane label="我的订单" name="order">
        <div class="filter-bar">
          <el-select v-model="orderStatus" placeholder="全部状态" clearable style="width: 140px" @change="loadOrder">
            <el-option v-for="(t, k) in O_STATUS" :key="k" :label="t" :value="Number(k)" />
          </el-select>
          <el-button :icon="Refresh" circle @click="loadOrder" />
          <span class="muted">支付、退款均为模拟流程，不涉及真实资金</span>
        </div>

        <el-table :data="orderRows" v-loading="orderLoading" size="small">
          <el-table-column prop="orderNo" label="订单号" width="150" />
          <el-table-column prop="skillName" label="服务项目" width="110" />
          <el-table-column prop="workerNickname" label="钟点工" width="100" />
          <el-table-column prop="serviceStart" label="服务开始" width="160" />
          <el-table-column prop="amount" label="金额(元)" width="95">
            <template #default="{ row }">￥{{ row.amount }}</template>
          </el-table-column>
          <el-table-column label="支付" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="row.payStatus === 1 ? 'success' : row.payStatus === 2 ? 'info' : 'warning'">
                {{ PAY[row.payStatus] }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="O_TAG[row.orderStatus]">{{ O_STATUS[row.orderStatus] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="230" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.orderStatus === 1" link type="primary" @click="pay(row)">模拟支付</el-button>
              <el-button v-if="[1, 2].includes(row.orderStatus)" link type="danger" @click="cancel(row)">取消</el-button>
              <el-button v-if="row.orderStatus === 3" link type="success" @click="finish(row)">确认完成</el-button>
              <el-button v-if="row.orderStatus === 4" link type="warning" @click="openReview(row)">评价</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pager">
          <el-pagination v-model:current-page="orderPage" v-model:page-size="pageSize" :total="orderTotal"
            layout="total, prev, pager, next" @current-change="loadOrder" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 模拟支付弹窗 -->
    <el-dialog v-model="payVisible" title="模拟支付" width="440px">
      <el-alert type="warning" :closable="false" show-icon title="当前为模拟支付，不产生真实扣款" />
      <el-form label-width="80px" class="mt12">
        <el-form-item label="订单号">{{ current.orderNo }}</el-form-item>
        <el-form-item label="应付金额"><strong style="color: #f56c6c">￥{{ current.amount }}</strong></el-form-item>
        <el-form-item label="支付渠道">
          <el-radio-group v-model="channel">
            <el-radio :value="1">微信模拟</el-radio>
            <el-radio :value="2">支付宝模拟</el-radio>
            <el-radio :value="3">余额模拟</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="paying" @click="doPay">确认支付</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewVisible" title="服务评价" width="480px">
      <el-form :model="review" label-width="70px">
        <el-form-item label="评分" required>
          <el-rate v-model="review.score" show-text />
        </el-form-item>
        <el-form-item label="标签">
          <el-checkbox-group v-model="review.tags">
            <el-checkbox v-for="t in TAGS" :key="t" :value="t">{{ t }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="review.content" type="textarea" :rows="3" maxlength="300" show-word-limit />
        </el-form-item>
        <el-form-item label="匿名">
          <el-switch v-model="review.isAnonymous" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { demandApi, orderApi, reviewApi } from '@/api'

const route = useRoute()
const pageSize = ref(10)

/* ---------- Tab 1：需求 ---------- */
const D_STATUS = { 0: '待推荐', 1: '已接单', 2: '服务中', 3: '已完成', 4: '已取消', 5: '已过期' }
const D_TAG = { 0: 'warning', 1: 'success', 2: 'primary', 3: 'info', 4: 'danger', 5: 'info' }
const tab = ref(route.query.tab === 'order' ? 'order' : 'demand')
const demandRows = ref([])
const demandLoading = ref(false)
const status = ref(null)
const demandPage = ref(1)
const demandTotal = ref(0)

async function loadDemand() {
  demandLoading.value = true
  try {
    const data = await demandApi.list({ pageNum: demandPage.value, pageSize: pageSize.value, status: status.value ?? '' })
    demandRows.value = data.list
    demandTotal.value = data.total
  } finally {
    demandLoading.value = false
  }
}

/* ---------- Tab 2：订单 ---------- */
const O_STATUS = { 1: '待支付', 2: '待服务', 3: '服务中', 4: '已完成', 5: '已取消', 6: '退款中' }
const O_TAG = { 1: 'warning', 2: 'success', 3: 'primary', 4: 'info', 5: 'danger', 6: 'warning' }
const PAY = { 0: '未支付', 1: '已支付', 2: '已退款' }
const TAGS = ['准时', '细致', '态度好', '价格合理', '专业']
const orderRows = ref([])
const orderLoading = ref(false)
const orderStatus = ref(null)
const orderPage = ref(1)
const orderTotal = ref(0)

const payVisible = ref(false)
const paying = ref(false)
const channel = ref(1)
const current = ref({})
const reviewVisible = ref(false)
const saving = ref(false)
const review = reactive({ orderId: 0, score: 5, content: '', tags: [], isAnonymous: 0 })

async function loadOrder() {
  orderLoading.value = true
  try {
    const data = await orderApi.list({ pageNum: orderPage.value, pageSize: pageSize.value, orderStatus: orderStatus.value ?? '' })
    orderRows.value = data.list
    orderTotal.value = data.total
  } finally {
    orderLoading.value = false
  }
}
function pay(row) {
  current.value = row
  channel.value = 1
  payVisible.value = true
}
async function doPay() {
  paying.value = true
  try {
    const data = await orderApi.pay({ orderId: current.value.orderId, channel: channel.value })
    ElMessage.success(`支付成功（模拟），流水号 ${data.payNo}`)
    payVisible.value = false
    loadOrder()
  } finally {
    paying.value = false
  }
}
async function cancel(row) {
  const { value } = await ElMessageBox.prompt('请填写取消原因', '取消订单', { inputPlaceholder: '如 时间有变' })
  const data = await orderApi.cancel(row.orderId, { cancelReason: value || '无' })
  ElMessage.success(data.orderStatus === 6 ? '已取消，退款为模拟流程' : '订单已取消')
  loadOrder()
}
async function finish(row) {
  await ElMessageBox.confirm('确认本次服务已完成？确认后将生成结算记录并可按评价。', '确认完成', { type: 'warning' })
  await orderApi.finish(row.orderId)
  ElMessage.success('已确认完成，欢迎评价')
  loadOrder()
}
function openReview(row) {
  Object.assign(review, { orderId: row.orderId, score: 5, content: '', tags: [], isAnonymous: 0 })
  reviewVisible.value = true
}
async function submitReview() {
  saving.value = true
  try {
    const data = await reviewApi.create({ ...review })
    ElMessage.success(`评价已提交，该钟点工当前评分 ${data.ratingAvg}`)
    reviewVisible.value = false
    loadOrder()
  } finally {
    saving.value = false
  }
}

/* ---------- Tab 切换：切到哪个就加载哪个 ---------- */
function onTabChange(name) {
  if (name === 'order') loadOrder()
  else loadDemand()
}
onMounted(() => {
  if (tab.value === 'order') loadOrder()
  else loadDemand()
})
</script>

<style scoped>
.tag-gap {
  margin: 2px 4px 2px 0;
}
</style>