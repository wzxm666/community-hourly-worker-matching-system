<template>
  <div class="map-picker">
    <!-- 有 Key：显示腾讯地图，点击地图即可选接单中心 -->
    <template v-if="hasKey && !loadError">
      <div ref="mapEl" class="map-box" v-loading="loading" />
      <div class="map-tip">
        <el-icon><Location /></el-icon>
        <span v-if="addressText">{{ addressText }}</span>
        <span v-else class="muted">在地图上点击一下，选择你的接单中心位置</span>
      </div>
    </template>

    <!-- 没配 Key 或地图加载失败：自动降级成"选区域"，业务照样能用 -->
    <template v-else>
      <el-alert type="warning" :closable="false" show-icon class="mb8"
        :title="loadError ? '腾讯地图加载失败，已切换为按区域选择' : '未配置腾讯地图 Key（VITE_TENCENT_MAP_KEY），暂用区域选择'" />
      <el-select v-model="district" placeholder="选择你所在/常接单的区域" style="width: 280px" @change="onDistrictChange">
        <el-option v-for="(d, name) in DISTRICTS" :key="name" :label="`广州市${name}区`" :value="name" />
      </el-select>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'

const props = defineProps({
  lng: { type: [Number, String], default: null },
  lat: { type: [Number, String], default: null },
  radius: { type: Number, default: 3000 }
})
const emit = defineEmits(['update:lng', 'update:lat', 'update:address'])

/* 广州 11 个区中心点：没配地图 Key 时兜底用（跟居民地址自动定位同一套坐标） */
const DISTRICTS = {
  越秀: [113.2668, 23.1291], 海珠: [113.3170, 23.0838], 荔湾: [113.2442, 23.1259],
  天河: [113.3612, 23.1247], 白云: [113.2731, 23.1575], 黄埔: [113.4597, 23.1065],
  番禺: [113.3844, 22.9376], 花都: [113.2202, 23.4042], 南沙: [113.5252, 22.8015],
  从化: [113.5867, 23.5487], 增城: [113.8296, 23.2607]
}

const KEY = import.meta.env.VITE_TENCENT_MAP_KEY || ''
const hasKey = computed(() => !!KEY)
const mapEl = ref(null)
const loading = ref(false)
const loadError = ref(false)
const addressText = ref('')
const district = ref('')

let map = null
let marker = null
let circle = null

/* ---------- 工具：当前中心点 ---------- */
function curLng() { return Number(props.lng) || 113.2644 }
function curLat() { return Number(props.lat) || 23.1291 }
function curCenter() { return new window.TMap.LatLng(curLat(), curLng()) }

/* ---------- 动态加载腾讯地图 JS SDK（全局只用加载一次） ---------- */
let sdkPromise = null
function loadSdk() {
  if (window.TMap) return Promise.resolve()
  if (sdkPromise) return sdkPromise
  sdkPromise = new Promise((resolve, reject) => {
    const s = document.createElement('script')
    s.src = `https://map.qq.com/api/gljs?v=1.exp&key=${KEY}`
    s.onload = () => (window.TMap ? resolve() : reject(new Error('TMap 未就绪')))
    s.onerror = () => reject(new Error('腾讯地图脚本加载失败'))
    document.head.appendChild(s)
  })
  return sdkPromise
}

/* ---------- 初始化地图 ---------- */
async function initMap() {
  if (!hasKey.value || !mapEl.value) return
  loading.value = true
  try {
    await loadSdk()
    const TMap = window.TMap
    const center = curCenter()
    map = new TMap.Map(mapEl.value, { center, zoom: 13 })
    marker = new TMap.MultiMarker({
      map,
      geometries: [{ id: 'center', position: center, styleId: 'marker' }]
    })
    circle = new TMap.MultiCircle({
      map,
      geometries: [{ id: 'radius', center, radius: props.radius, styles: { color: 'rgba(64,158,255,0.15)', borderColor: 'rgba(64,158,255,0.6)', borderWidth: 1 } }]
    })
    // 如果后端已有地址描述，先显示出来
    addressText.value = ''
    // 点击地图：更新中心点 + 选点圈 + 逆地址解析出中文地址
    map.on('click', (evt) => {
      const latLng = evt.latLng
      applyCenter(latLng.getLng(), latLng.getLat(), true)
    })
    // 已有坐标时，自动解析一次地址名
    reverseGeocode(center)
  } catch (e) {
    loadError.value = true
    console.warn('腾讯地图初始化失败：', e)
  } finally {
    loading.value = false
  }
}

/* ---------- 点击/外部赋值：统一更新中心点 ---------- */
function applyCenter(lng, lat, geocode) {
  const TMap = window.TMap
  const pos = new TMap.LatLng(Number(lat), Number(lng))
  emit('update:lng', Number(Number(lng).toFixed(6)))
  emit('update:lat', Number(Number(lat).toFixed(6)))
  if (marker) marker.setGeometries([{ id: 'center', position: pos }])
  if (circle) circle.setGeometries([{ id: 'radius', center: pos, radius: props.radius }])
  if (geocode) reverseGeocode(pos)
}

/* ---------- 逆地址解析：经纬度 → 中文地址（走腾讯地图 WebService，同一个 Key） ---------- */
async function reverseGeocode(latLng) {
  try {
    const geo = new window.TMap.service.Geocoder()
    const res = await geo.getAddress({ location: latLng })
    const r = res?.result
    addressText.value = r?.formatted_addresses?.recommend || r?.address || ''
    emit('update:address', addressText.value)
  } catch (e) {
    addressText.value = ''
  }
}

/* ---------- 兜底：选区域自动取坐标 ---------- */
function onDistrictChange(name) {
  const c = DISTRICTS[name]
  if (!c) return
  emit('update:lng', c[0])
  emit('update:lat', c[1])
  emit('update:address', `广州市${name}区`)
}

/* ---------- 半径变化：实时重画圆圈 ---------- */
watch(() => props.radius, (r) => {
  if (circle && window.TMap) {
    circle.setGeometries([{ id: 'radius', center: curCenter(), radius: r }])
  }
})

/* ---------- 父组件数据加载完后，把已有坐标同步到地图 ---------- */
watch(() => [props.lng, props.lat], ([lng, lat]) => {
  if (map && lng && lat && !addressText.value) {
    const pos = new window.TMap.LatLng(Number(lat), Number(lng))
    applyCenter(lng, lat, false)
    reverseGeocode(pos)
  }
})

onMounted(() => {
  if (hasKey.value) nextTick(initMap)
})
onBeforeUnmount(() => {
  map && map.destroy && map.destroy()
  map = marker = circle = null
})
</script>

<style scoped>
.map-box {
  width: 100%;
  height: 320px;
  border-radius: 8px;
  overflow: hidden;
}
.map-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  font-size: 13px;
  color: #303133;
}
.mb8 {
  margin-bottom: 8px;
}
</style>