<template>
  <div class="page-card">
    <h3 class="page-title"><el-icon><EditPen /></el-icon>发布服务需求</h3>
    <el-form :model="form" label-width="110px" style="max-width: 720px">
      <el-form-item label="需求标题" required>
        <el-input v-model="form.title" maxlength="100" show-word-limit placeholder="如 周末深度保洁" />
      </el-form-item>
      <el-form-item label="服务项目" required>
        <el-select v-model="form.skillIds" multiple placeholder="可多选，技能需被钟点工全覆盖" style="width: 100%">
          <el-option v-for="s in skills" :key="s.id" :label="`${s.name}（￥${s.basePrice}/${s.unit.replace('元/', '')}）`" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="服务地址" required>
        <el-select v-model="form.addressId" placeholder="选择已保存的地址" style="width: 100%">
          <el-option v-for="a in addresses" :key="a.id" :label="`${a.region} ${a.detail}（${a.contactName}）`" :value="a.id" />
        </el-select>
        <el-link type="primary" class="mt8" @click="$router.push('/app/address')">地址不对？去维护地址</el-link>
      </el-form-item>
      <el-form-item label="服务时段" required>
        <el-date-picker v-model="range" type="datetimerange" range-separator="至" start-placeholder="开始时间"
          end-placeholder="结束时间" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="预算（元）">
        <el-input-number v-model="form.budget" :min="0" :step="10" controls-position="right" />
        <span class="muted" style="margin-left: 10px">预算用于“价格匹配度”评分，可不填</span>
      </el-form-item>
      <el-form-item label="补充说明">
        <el-input v-model="form.description" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="房屋情况、工具需求、注意事项等" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="submit">发布并查看候选推荐</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-alert type="info" :closable="false" show-icon class="mt12"
      title="推荐规则说明：先按“技能全覆盖 + 服务半径 + 可服务时段 + 资质有效”硬性过滤，再按评价 40%、完成率 25%、响应速度 20%、价格匹配度 15% 加权排序，取前 10 名。" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { skillApi, addressApi, demandApi } from '@/api'

const r = useRouter()
const skills = ref([])
const addresses = ref([])
const range = ref([])
const saving = ref(false)
const form = reactive({ title: '', skillIds: [], addressId: null, budget: null, description: '' })

function reset() {
  Object.assign(form, { title: '', skillIds: [], addressId: null, budget: null, description: '' })
  range.value = []
}

async function submit() {
  if (!form.title) return ElMessage.warning('请填写需求标题')
  if (!form.skillIds.length) return ElMessage.warning('请至少选择一个服务项目')
  if (!form.addressId) return ElMessage.warning('请选择服务地址')
  if (!range.value?.length) return ElMessage.warning('请选择服务时段')
  saving.value = true
  try {
    const data = await demandApi.create({
      title: form.title,
      skillIds: form.skillIds,
      addressId: form.addressId,
      serviceStart: range.value[0],
      serviceEnd: range.value[1],
      budget: form.budget || undefined,
      description: form.description
    })
    ElMessage.success(`发布成功，需求单号 ${data.demandNo}`)
    r.push(`/app/candidates/${data.demandId}`)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  const [s, a] = await Promise.all([skillApi.list(), addressApi.list()])
  skills.value = s.list
  addresses.value = a.list
  if (!addresses.value.length) ElMessage.info('还没有服务地址，请先到「我的地址」新增一条')
})
</script>
