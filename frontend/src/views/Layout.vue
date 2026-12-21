<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">
        <el-icon><HomeFilled /></el-icon>
        <span>便民钟点工</span>
      </div>
      <el-menu :default-active="route.path" router class="menu">
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="head-left">
          <span class="page-name">{{ route.meta?.title || '' }}</span>
          <el-tag v-if="user.roleCode === 'ADMIN'" type="danger" effect="plain" size="small">管理端</el-tag>
          <el-tag v-else-if="user.roleCode === 'WORKER'" type="warning" effect="plain" size="small">钟点工端</el-tag>
          <el-tag v-else type="success" effect="plain" size="small">居民端</el-tag>
          <el-tag type="info" effect="plain" size="small">模拟数据</el-tag>
        </div>
        <div class="head-right">
          <el-icon class="user-icon"><User /></el-icon>
          <span class="user-name">{{ user.nickname }}</span>
          <span class="muted role-sub">（{{ user.roleName }}）</span>
          <el-button link type="primary" @click="logout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const route = useRoute()
const r = useRouter()
const user = useUserStore()

const MENU_ORDER = [
  '/app/home',
  // 居民
  '/app/demand', '/app/demand/list', '/app/order', '/app/address',
  // 钟点工
  '/app/worker/profile', '/app/worker/hall', '/app/worker/order',
  // 管理员
  '/app/admin/audit'
]

const menus = computed(() => {
  return router.getRoutes()
    .filter((x) => x.path.startsWith('/app/') && x.meta?.title && !x.meta.hidden)
    .filter((x) => !x.meta.roles || x.meta.roles.includes(user.roleCode))
    .map((x) => ({ path: x.path, title: x.meta.title, icon: x.meta.icon }))
    .sort((a, b) => MENU_ORDER.indexOf(a.path) - MENU_ORDER.indexOf(b.path))
})

function logout() {
  user.logout()
  r.replace('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background: #001529;
  display: flex;
  flex-direction: column;
}
.brand {
  height: 56px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 18px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
}
.menu {
  background: transparent;
  border-right: none;
  flex: 1;
}
.menu :deep(.el-menu-item) {
  color: #c9d1d9;
}
.menu :deep(.el-menu-item:hover) {
  background: #112a45;
}
.menu :deep(.el-menu-item.is-active) {
  background: #1890ff;
  color: #fff;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  height: 56px;
}
.head-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  flex-shrink: 0;
}
.page-name {
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
}
.head-right {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  min-width: 0;
  overflow: hidden;
  flex-shrink: 1;
}
.head-right .user-name {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 140px;
}
.head-right .role-sub {
  white-space: nowrap;
}
.head-right .el-button {
  flex-shrink: 0;
}
@media (max-width: 900px) {
  .head-right .role-sub,
  .head-right .user-icon {
    display: none;
  }
}
.head-right .el-button--primary.is-link {
  font-size: 13px;
  padding: 0 4px;
}
.main {
  background: #f5f7fa;
  padding: 16px;
  overflow: auto;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
