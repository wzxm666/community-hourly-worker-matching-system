<template>
  <div class="page-card">
    <h3 class="page-title"><el-icon><Tickets /></el-icon>我的需求</h3>
    <div class="filter-bar">
      <el-select v-model="status" placeholder="全部状态" clearable style="width: 150px" @change="load">
        <el-option v-for="(t, k) in STATUS" :key="k" :label="t" :value="Number(k)" />
      </el-select>
      <el-button type="primary" plain @click="$router.push('/app/demand')">发布新需求</el-button>
      <el-button :icon="Refresh" circle @click="load" />
    </div>

    <el-table :data="rows" v-loading="loading" size="small">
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
          <el-tag size="small" :type="TAG[row.status]">{{ STATUS[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="primary" @click="$router.push(`/app/candidates/${row.demandId}`)">查看候选</el-button>
          <el-button v-else link type="primary" @click="$router.push('/app/order')">查看订单</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :total="total"
        layout="total, prev, pager, next" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { demandApi } from '@/api'

const STATUS = { 0: '待推荐', 1: '已接单', 2: '服务中', 3: '已完成', 4: '已取消', 5: '已过期' }
const TAG = { 0: 'warning', 1: 'success', 2: 'primary', 3: 'info', 4: 'danger', 5: 'info' }

const rows = ref([])
const loading = ref(false)
const status = ref(null)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function load() {
  loading.value = true
  try {
    const data = await demandApi.list({ pageNum: page.value, pageSize: pageSize.value, status: status.value ?? '' })
    rows.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<style scoped>
.tag-gap {
  margin: 2px 4px 2px 0;
}
</style>
