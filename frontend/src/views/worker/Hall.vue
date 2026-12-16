<template>
  <div class="page-card">
    <h3 class="page-title"><el-icon><Bell /></el-icon>接单大厅</h3>
    <div class="filter-bar">
      <el-select v-model="skillCode" placeholder="按服务项目筛选" clearable style="width: 190px" @change="load">
        <el-option v-for="s in skills" :key="s.code" :label="s.name" :value="s.code" />
      </el-select>
      <el-button :icon="Refresh" circle @click="load" />
      <span class="muted">仅展示落在你的服务半径内、处于待接状态的居民需求</span>
    </div>

    <el-table :data="rows" v-loading="loading" size="small">
      <el-table-column prop="demandNo" label="需求单号" width="150" />
      <el-table-column prop="title" label="标题" min-width="130" />
      <el-table-column label="服务项目" min-width="150">
        <template #default="{ row }">
          <el-tag v-for="n in row.skillNames" :key="n" size="small" class="tag-gap">{{ n }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="serviceStart" label="服务时段" width="200">
        <template #default="{ row }">{{ row.serviceStart }} ~ {{ row.serviceEnd.slice(11) }}</template>
      </el-table-column>
      <el-table-column label="距离" width="90">
        <template #default="{ row }">{{ row.distance }} 米</template>
      </el-table-column>
      <el-table-column label="预算" width="90">
        <template #default="{ row }">{{ row.budget ? '￥' + row.budget : '未填' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="accept(row)">接 单</el-button>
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
import { workerApi, skillApi } from '@/api'

const rows = ref([])
const skills = ref([])
const loading = ref(false)
const skillCode = ref('')
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function load() {
  loading.value = true
  try {
    const data = await workerApi.hall({ pageNum: page.value, pageSize: pageSize.value, skillCode: skillCode.value })
    rows.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}
async function accept(row) {
  await ElMessageBox.confirm(`确认接受「${row.title}」？接单后请按约上门服务。`, '确认接单', { type: 'warning' })
  const data = await workerApi.accept(row.demandId)
  ElMessage.success(`接单成功，订单号 ${data.orderNo}`)
  load()
}
onMounted(async () => {
  skills.value = (await skillApi.list()).list
  await load()
})
</script>

<style scoped>
.tag-gap {
  margin: 2px 4px 2px 0;
}
</style>
