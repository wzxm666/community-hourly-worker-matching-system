<template>
  <div class="page-card">
    <h3 class="page-title">
      <el-icon><UserFilled /></el-icon>资质与技能维护
      <el-tag v-if="w.auditStatus === 1" type="success" size="small">审核已通过</el-tag>
      <el-tag v-else-if="w.auditStatus === 2" type="danger" size="small">审核驳回：{{ w.auditRemark }}</el-tag>
      <el-tag v-else type="warning" size="small">待审核</el-tag>
    </h3>

    <el-alert type="info" :closable="false" show-icon class="mb12"
      title="实名与健康证由管理员人工审核（模拟流程，未对接官方核验）；未通过审核的账号不会进入候选推荐。" />

    <el-tabs v-model="tab">
      <el-tab-pane label="基本资料" name="base">
        <el-form :model="base" label-width="100px" style="max-width: 640px" class="mt12">
          <el-form-item label="真实姓名" required><el-input v-model="base.realName" maxlength="32" /></el-form-item>
          <el-form-item label="身份证号" required><el-input v-model="base.idCardNo" maxlength="18" placeholder="模拟填写，展示时脱敏" /></el-form-item>
          <el-form-item label="出生年份"><el-input-number v-model="base.birthYear" :min="1950" :max="2010" /></el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="base.gender">
              <el-radio :value="1">男</el-radio>
              <el-radio :value="2">女</el-radio>
              <el-radio :value="0">不填</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="个人简介"><el-input v-model="base.intro" type="textarea" :rows="3" maxlength="500" show-word-limit /></el-form-item>
          <el-form-item><el-button type="primary" :loading="saving" @click="saveBase">提交审核</el-button></el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="健康证" name="health">
        <el-form :model="health" label-width="110px" style="max-width: 640px" class="mt12">
          <el-form-item label="健康证号" required><el-input v-model="health.healthCertNo" maxlength="64" /></el-form-item>
          <el-form-item label="有效期" required>
            <el-date-picker v-model="health.healthCertExpire" type="date" value-format="YYYY-MM-DD" placeholder="到期日" />
            <span class="muted" style="margin-left: 10px">到期前 30 天提醒，过期后将退出推荐</span>
          </el-form-item>
          <el-form-item label="证件图片">
            <el-input v-model="health.healthCertUrl" placeholder="图片地址（可先用上传接口获取）" />
          </el-form-item>
          <el-form-item><el-button type="primary" :loading="saving" @click="saveHealth">提交核验</el-button></el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="技能标签" name="skill">
        <div class="filter-bar mt12">
          <el-button type="primary" plain :icon="Plus" @click="addSkill">添加技能</el-button>
          <span class="muted">技能为匹配硬条件：须覆盖需求单要求的所有服务项目才进入推荐</span>
        </div>
        <el-table :data="skillRows" size="small">
          <el-table-column label="服务项目" min-width="220">
            <template #default="{ row }">
              <el-select v-model="row.skillId" placeholder="选择项目" style="width: 90%">
                <el-option v-for="s in skills" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="熟练等级" width="180">
            <template #default="{ row }">
              <el-select v-model="row.skillLevel">
                <el-option :label="'初级'" :value="1" />
                <el-option :label="'中级'" :value="2" />
                <el-option :label="'高级'" :value="3" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ $index }">
              <el-button link type="danger" @click="skillRows.splice($index, 1)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="mt12"><el-button type="primary" :loading="saving" @click="saveSkills">保存技能</el-button></div>
      </el-tab-pane>

      <el-tab-pane label="可服务时段" name="schedule">
        <div class="filter-bar mt12">
          <el-button type="primary" plain :icon="Plus" @click="addSch">添加时段</el-button>
          <span class="muted">同一星期内的时段不能重叠</span>
        </div>
        <el-table :data="schRows" size="small">
          <el-table-column label="星期" width="150">
            <template #default="{ row }">
              <el-select v-model="row.weekday">
                <el-option v-for="(n, i) in WEEK" :key="i" :label="n" :value="i + 1" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="开始" width="160">
            <template #default="{ row }"><el-time-picker v-model="row.start" format="HH:mm" value-format="HH:mm" /></template>
          </el-table-column>
          <el-table-column label="结束" width="160">
            <template #default="{ row }"><el-time-picker v-model="row.end" format="HH:mm" value-format="HH:mm" /></template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ $index }">
              <el-button link type="danger" @click="schRows.splice($index, 1)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="mt12"><el-button type="primary" :loading="saving" @click="saveSch">保存时段</el-button></div>
      </el-tab-pane>

      <el-tab-pane label="接单范围" name="radius">
        <el-form :model="radius" label-width="120px" style="max-width: 640px" class="mt12">
          <el-form-item label="接单中心地址">
            <!-- 美团式：先定位当前位置，或者输入关键词从候选地点里选一个 -->
            <div style="display: flex; gap: 8px; width: 100%; max-width: 520px">
              <el-autocomplete
                v-model="radius.address"
                :fetch-suggestions="queryAddress"
                placeholder="输入小区/街道/大厦名，如：荔城街荔乡路"
                clearable
                style="flex: 1"
                @input="onAddressInput"
                @select="onAddressSelect" />
              <el-button :loading="locating" @click="locateMe">定位当前位置</el-button>
            </div>
          </el-form-item>
          <el-form-item label="最大半径（米）">
            <el-slider v-model="radius.serviceRadius" :min="500" :max="10000" :step="500" show-input style="max-width: 520px" />
          </el-form-item>
          <el-form-item>
            <span class="muted">保存时会根据地址自动定位接单中心，超出半径的需求不会出现在接单大厅与候选推荐（最小 500 米，最大 10000 米）</span>
          </el-form-item>
          <el-form-item><el-button type="primary" :loading="saving" @click="saveRadius">保存设置</el-button></el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { workerApi, skillApi } from '@/api'

const WEEK = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const tab = ref('base')
const saving = ref(false)
const skills = ref([])
const w = reactive({ auditStatus: 0, auditRemark: '' })
const base = reactive({ realName: '', idCardNo: '', birthYear: 1990, gender: 2, intro: '' })
const health = reactive({ healthCertNo: '', healthCertExpire: '', healthCertUrl: '' })
const radius = reactive({ serviceRadius: 3000, address: '', serviceLng: null, serviceLat: null })
const locating = ref(false)
const skillRows = ref([])
const schRows = ref([])

async function load() {
  const detail = await workerApi.detail()
  if (detail) {
    Object.assign(w, { auditStatus: detail.auditStatus, auditRemark: detail.auditRemark })
    Object.assign(base, { realName: detail.realName || '', idCardNo: detail.idCardNo || '', birthYear: detail.birthYear || 1990, gender: detail.gender ?? 2, intro: detail.intro || '' })
    Object.assign(health, { healthCertNo: detail.healthCertNo || '', healthCertExpire: detail.healthCertExpire || '', healthCertUrl: detail.healthCertUrl || '' })
    Object.assign(radius, { serviceRadius: detail.serviceRadius || 3000, address: detail.address || '', serviceLng: detail.serviceLng || null, serviceLat: detail.serviceLat || null })
    skillRows.value = (detail.skills || []).map((s) => ({ ...s }))
    schRows.value = (detail.schedules || []).map((s) => ({ ...s, start: s.startTime, end: s.endTime }))
    w.auditStatus = detail.auditStatus
  }
}
const addSkill = () => skillRows.value.push({ skillId: null, skillLevel: 2 })
const addSch = () => schRows.value.push({ weekday: 1, start: '09:00', end: '18:00' })

async function saveBase() {
  if (!base.realName || !base.idCardNo) return ElMessage.warning('姓名与身份证号必填')
  saving.value = true
  try {
    await workerApi.saveProfile({ ...base })
    ElMessage.success('已提交，等待管理员审核')
    load()
  } finally {
    saving.value = false
  }
}
async function saveHealth() {
  if (!health.healthCertNo || !health.healthCertExpire) return ElMessage.warning('健康证号与有效期必填')
  saving.value = true
  try {
    const d = await workerApi.saveHealthCert({ ...health })
    ElMessage.success(`已提交核验，距到期 ${d.daysToExpire} 天`)
    load()
  } finally {
    saving.value = false
  }
}
async function saveSkills() {
  const items = skillRows.value.filter((s) => s.skillId)
  if (!items.length) return ElMessage.warning('请至少选择一项技能')
  saving.value = true
  try {
    await workerApi.saveSkills(items)
    ElMessage.success('技能已保存')
    load()
  } finally {
    saving.value = false
  }
}
async function saveSch() {
  if (!schRows.value.length) return ElMessage.warning('请至少添加一个时段')
  saving.value = true
  try {
    const items = schRows.value.map((s) => ({ weekday: s.weekday, start: s.start.length === 5 ? s.start + ':00' : s.start, end: s.end.length === 5 ? s.end + ':00' : s.end }))
    await workerApi.saveSchedules(items)
    ElMessage.success('时段已保存')
    load()
  } finally {
    saving.value = false
  }
}
/** 美团式地址联想：输入关键词，后端调腾讯地图返回候选地点 */
async function queryAddress(query, cb) {
  if (!query || !query.trim()) return cb([])
  try {
    const list = await workerApi.suggestAddress(query.trim())
    cb(list.map((it) => ({
      value: it.address ? `${it.title}（${it.address}）` : it.title,
      title: it.title,
      address: it.address,
      lng: it.lng,
      lat: it.lat
    })))
  } catch (e) {
    cb([])
  }
}
/** 手动改地址后，之前选中/定位得到的经纬度作废，保存时由后端重新解析 */
function onAddressInput() {
  radius.serviceLng = null
  radius.serviceLat = null
}
/** 从联想候选里点一条，回填地址与坐标 */
function onAddressSelect(item) {
  radius.address = item.value
  radius.serviceLng = item.lng
  radius.serviceLat = item.lat
}
/** 定位当前位置：优先浏览器定位，拿不到权限就用 IP 粗略定位 */
function locateMe() {
  locating.value = true
  let settled = false   // 防止浏览器定位回调晚到，覆盖掉 IP 兜底的结果
  const finish = (fn) => {
    if (settled) return
    settled = true
    clearTimeout(timer)
    fn().finally(() => { locating.value = false })
  }
  const fallbackIp = async () => {
    try {
      const r = await workerApi.locateByIp()
      Object.assign(radius, { address: r.address, serviceLng: r.lng, serviceLat: r.lat })
      ElMessage.success('已按网络 IP 粗略定位，可再手动修改地址')
    } catch (e) {
      ElMessage.warning('定位失败，请手动输入地址')
    }
  }
  // 浏览器定位弹窗用户一直不点，最多等 6 秒就改用 IP 定位
  const timer = setTimeout(() => finish(fallbackIp), 6000)
  if (!navigator.geolocation) return finish(fallbackIp)
  navigator.geolocation.getCurrentPosition(
    (pos) => finish(async () => {
      try {
        const r = await workerApi.locateAddress(pos.coords.longitude, pos.coords.latitude)
        Object.assign(radius, { address: r.address, serviceLng: r.lng, serviceLat: r.lat })
        ElMessage.success('已定位当前位置')
      } catch (e) {
        await fallbackIp()
      }
    }),
    () => finish(fallbackIp),
    { enableHighAccuracy: false, timeout: 6000, maximumAge: 60000 }
  )
}
async function saveRadius() {
  if (!radius.address || !radius.address.trim()) return ElMessage.warning('请填写接单中心地址')
  saving.value = true
  try {
    const payload = { address: radius.address.trim(), serviceRadius: radius.serviceRadius }
    if (radius.serviceLng && radius.serviceLat) {
      payload.serviceLng = radius.serviceLng
      payload.serviceLat = radius.serviceLat
    }
    await workerApi.saveRadius(payload)
    ElMessage.success('接单范围已保存')
    load()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  skills.value = (await skillApi.list()).list
  await load()
})
</script>

<style scoped>
.mb12 {
  margin-bottom: 12px;
}
</style>
