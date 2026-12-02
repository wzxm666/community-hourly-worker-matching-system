<template>
  <div class="page-card">
    <h3 class="page-title"><el-icon><Verified /></el-icon>钟点工资质审核</h3>
    <div class="filter-bar">
      <el-radio-group v-model="auditStatus" size="small" @change="load">
        <el-radio-button :value="0">待审核</el-radio-button>
        <el-radio-button :value="1">已通过</el-radio-button>
        <el-radio-button :value="2">已驳回</el-radio-button>
      </el-radio-group>
      <el-button :icon="Refresh" circle @click="load" />
      <span class="muted">实名与健康证均为用户填报 + 管理员人工审核，未对接官方核验接口</span>
    </div>

    <el-table :data="rows" v-loading="loading" size="small">
      <el-table-column prop="workerId" label="ID" width="60" />
      <el-table-column prop="realName" label="真实姓名" width="100" />
      <el-table-column prop="nickname" label="昵称" width="100" />
      <el-table-column prop="idCardNo" label="身份证号（脱敏）" width="170" />
      <el-table-column prop="healthCertNo" label="健康证号" width="140" />
      <el-table-column label="有效期" width="180">
        <template #default="{ row }">
          {{ row.healthCertExpire || '未填' }}
          <el-tag v-if="row.daysToExpire !== null && row.daysToExpire < 30" type="warning" size="small" class="tag-gap">
            {{ row.daysToExpire < 0 ? '已过期' : row.daysToExpire + ' 天后到期' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="workYears" label="从业年限" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="TAG[row.auditStatus]">{{ STATUS[row.auditStatus] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openAudit(row)">审核</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination v-model:current-page="page" v-model:page-size="pageSize" :total="total" layout="total, prev, pager, next" @current-change="load" />
    </div>

    <el-dialog v-model="visible" title="资质审核" width="560px">
      <el-descriptions :column="1" border size="small">
        <el-descriptions-item label="真实姓名">{{ current.realName }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ current.idCardNo }}</el-descriptions-item>
        <el-descriptions-item label="健康证号">{{ current.healthCertNo }}</el-descriptions-item>
        <el-descriptions-item label="健康证有效期">{{ current.healthCertExpire }}</el-descriptions-item>
        <el-descriptions-item label="个人简介">{{ current.intro }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" class="mt12">
        <el-form-item label="审核结果">
          <el-radio-group v-model="form.auditStatus">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="form.auditRemark" type="textarea" :rows="3" maxlength="200" show-word-limit
            :placeholder="form.auditStatus === 2 ? '驳回必须填写原因' : '可选，如 资料齐全'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { adminApi } from '@/api'

const STATUS = { 0: '待审核', 1: '通过', 2: '驳回' }
const TAG = { 0: 'warning', 1: 'success', 2: 'danger' }
const rows = ref([])
const loading = ref(false)
const auditStatus = ref(0)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const visible = ref(false)
const saving = ref(false)
const current = ref({})
const form = reactive({ auditStatus: 1, auditRemark: '' })

async function load() {
  loading.value = true
  try {
    const data = await adminApi.audits({ pageNum: page.value, pageSize: pageSize.value, auditStatus: auditStatus.value })
    rows.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}
function openAudit(row) {
  current.value = row
  Object.assign(form, { auditStatus: row.auditStatus === 2 ? 1 : 1, auditRemark: '' })
  visible.value = true
}
async function submit() {
  if (form.auditStatus === 2 && !form.auditRemark) return ElMessage.warning('驳回必须填写原因')
  saving.value = true
  try {
    await adminApi.audit(current.value.workerId, { ...form })
    ElMessage.success('审核完成')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
onMounted(load)
</script>

<style scoped>
.tag-gap {
  margin-left: 4px;
}
</style>
