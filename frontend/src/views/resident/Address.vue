<template>
  <div class="page-card">
    <h3 class="page-title"><el-icon><Location /></el-icon>我的服务地址</h3>
    <div class="filter-bar">
      <el-button type="primary" :icon="Plus" @click="openAdd">新增地址</el-button>
      <span class="muted">系统会根据填写的区域自动定位，无需填写经纬度</span>
    </div>

    <el-table :data="list" v-loading="loading" size="small">
      <el-table-column prop="contactName" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="130" />
      <el-table-column prop="region" label="区域" width="160" />
      <el-table-column prop="detail" label="详细地址" min-width="170" />
      <el-table-column label="默认" width="70">
        <template #default="{ row }">
          <el-tag v-if="row.isDefault" type="success" size="small">默认</el-tag>
          <span v-else class="muted">—</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="form.id ? '编辑地址' : '新增地址'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="联系人"><el-input v-model="form.contactName" maxlength="32" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.contactPhone" maxlength="20" /></el-form-item>
        <el-form-item label="区域"><el-input v-model="form.region" placeholder="如 增城区荔城街、天河区" /></el-form-item>
        <el-form-item label="详细地址"><el-input v-model="form.detail" placeholder="门牌号 / 楼栋房号" /></el-form-item>
        <el-form-item label="设为默认"><el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { addressApi } from '@/api'

const list = ref([])
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const form = reactive({ id: 0, contactName: '', contactPhone: '', region: '', detail: '', isDefault: 0 })

async function load() {
  loading.value = true
  try {
    const data = await addressApi.list()
    list.value = data.list
  } finally {
    loading.value = false
  }
}
function reset() {
  Object.assign(form, { id: 0, contactName: '', contactPhone: '', region: '', detail: '', isDefault: 0 })
}
function openAdd() {
  reset()
  visible.value = true
}
function openEdit(row) {
  // 只带表单需要的字段，经纬度由后端按区域自动算
  Object.assign(form, { id: row.id, contactName: row.contactName, contactPhone: row.contactPhone,
    region: row.region, detail: row.detail, isDefault: row.isDefault })
  visible.value = true
}
async function save() {
  if (!form.contactName || !form.contactPhone || !form.region || !form.detail) {
    return ElMessage.warning('请把联系人、电话、区域、详细地址填写完整')
  }
  saving.value = true
  try {
    if (form.id) await addressApi.update(form.id, { ...form })
    else await addressApi.create({ ...form })
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}
async function remove(row) {
  await ElMessageBox.confirm(`确定删除「${row.region} ${row.detail}」吗？`, '提示', { type: 'warning' })
  await addressApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>