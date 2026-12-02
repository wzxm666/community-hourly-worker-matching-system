<template>
  <div>
    <div class="page-card">
      <h3 class="page-title"><el-icon><Grid /></el-icon>服务项目与参考价</h3>
      <el-radio-group v-model="category" size="small" @change="loadSkills">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button v-for="c in categories" :key="c" :value="c">{{ c }}</el-radio-button>
      </el-radio-group>
      <el-row :gutter="12" class="mt12">
        <el-col v-for="s in skills" :key="s.id" :xs="24" :sm="12" :md="8" :lg="6">
          <div class="skill-card">
            <div class="sk-head">
              <span class="sk-name">{{ s.name }}</span>
              <el-tag size="small" effect="plain">{{ s.category }}</el-tag>
            </div>
            <div class="sk-price">￥{{ s.basePrice }}<span class="muted"> / {{ s.unit.replace('元/', '') }}</span></div>
            <div class="sk-desc">{{ s.description }}</div>
            <div class="sk-code muted">{{ s.code }}</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="page-card mt12">
      <h3 class="page-title"><el-icon><User /></el-icon>平台钟点工</h3>
      <el-row :gutter="12" v-loading="loadingWorker">
        <el-col v-for="w in workers" :key="w.workerId" :xs="24" :sm="12" :md="8">
          <div class="worker-card">
            <div class="w-head">
              <el-avatar :size="46" :src="w.avatar">{{ (w.nickname || '?').slice(0, 1) }}</el-avatar>
              <div class="w-meta">
                <div class="w-name">{{ w.nickname }}</div>
                <el-rate :model-value="Number(w.ratingAvg)" disabled allow-half size="small" />
              </div>
            </div>
            <div class="w-tags">
              <el-tag v-for="t in w.skillTags" :key="t" size="small" class="tag-gap">{{ t }}</el-tag>
              <span v-if="!w.skillTags || !w.skillTags.length" class="muted">暂未填写技能</span>
            </div>
            <div class="w-foot">
              <span>{{ w.workYears }} 年经验</span>
              <span>服务半径 {{ w.serviceRadius }} 米</span>
            </div>
            <div class="w-region muted">{{ w.address || '未填写服务区域' }}</div>
          </div>
        </el-col>
        <el-col v-if="!loadingWorker && !workers.length" :span="24">
          <el-empty description="暂无在岗钟点工" :image-size="70" />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { skillApi } from '@/api'

const skills = ref([])
const workers = ref([])
const category = ref('')
const categories = ['保洁', '清洗', '照料', '烹饪', '其他']
const loadingWorker = ref(false)

async function loadSkills() {
  const data = await skillApi.list(category.value ? { category: category.value } : {})
  skills.value = data.list
}

async function loadWorkers() {
  loadingWorker.value = true
  try {
    const data = await skillApi.workers({ pageNum: 1, pageSize: 10 })
    workers.value = data.list
  } catch (e) {
    workers.value = []
  } finally {
    loadingWorker.value = false
  }
}

onMounted(() => {
  loadSkills()
  loadWorkers()
})
</script>

<style scoped>
.skill-card {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 12px 14px;
  margin-bottom: 12px;
  transition: 0.2s;
  background: #fcfdff;
}
.skill-card:hover {
  border-color: #1890ff;
  box-shadow: 0 4px 14px rgba(24, 144, 255, 0.12);
}
.sk-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.sk-name {
  font-weight: 600;
  font-size: 14px;
}
.sk-price {
  color: #f56c6c;
  font-size: 20px;
  margin: 6px 0 4px;
}
.sk-price span {
  font-size: 12px;
  color: #909399;
}
.sk-desc {
  font-size: 12px;
  color: #606266;
  height: 34px;
  line-height: 17px;
  overflow: hidden;
}
.sk-code {
  margin-top: 4px;
  font-family: monospace;
}
.worker-card {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 14px;
  margin-bottom: 12px;
  background: #fcfdff;
  transition: 0.2s;
}
.worker-card:hover {
  border-color: #1890ff;
  box-shadow: 0 4px 14px rgba(24, 144, 255, 0.12);
}
.w-head {
  display: flex;
  align-items: center;
  gap: 10px;
}
.w-name {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 2px;
}
.w-tags {
  margin: 10px 0 8px;
  min-height: 24px;
}
.w-foot {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #606266;
}
.w-region {
  margin-top: 6px;
  font-size: 12px;
}
.tag-gap {
  margin: 2px 4px 2px 0;
}
</style>
