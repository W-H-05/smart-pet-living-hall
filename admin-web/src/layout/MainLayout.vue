<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="collapsed ? '64px' : '220px'" class="layout-aside">
      <div class="logo-wrapper">
        <div class="logo-icon">
          <svg viewBox="0 0 100 100" width="22" height="22">
            <ellipse cx="50" cy="62" rx="22" ry="18" fill="#fff"/>
            <ellipse cx="28" cy="35" rx="12" ry="14" fill="#fff" transform="rotate(-15, 28, 35)"/>
            <ellipse cx="42" cy="28" rx="12" ry="14" fill="#fff" transform="rotate(-5, 42, 28)"/>
            <ellipse cx="58" cy="28" rx="12" ry="14" fill="#fff" transform="rotate(5, 58, 28)"/>
            <ellipse cx="72" cy="35" rx="12" ry="14" fill="#fff" transform="rotate(15, 72, 35)"/>
          </svg>
        </div>
        <transition name="fade">
          <span v-show="!collapsed" class="logo-text">黑马宠物生活馆</span>
        </transition>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="#001529"
        text-color="#ffffffb3"
        active-text-color="#fff"
        router
        class="side-menu"
      >
        <template v-for="item in menuItems" :key="item.path">
          <el-menu-item :index="'/' + item.path">
            <el-icon :size="18"><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 右侧区域 -->
    <el-container class="layout-main">
      <!-- 顶部栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon :size="20" class="collapse-btn" @click="toggleCollapsed">
            <Fold v-if="!collapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="layout-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'
import { storeToRefs } from 'pinia'
import { ArrowDown, Expand, Fold, SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const authStore = useAuthStore()
const appStore = useAppStore()
const { collapsed } = storeToRefs(appStore)

const username = computed(() => authStore.username)
const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title as string || '')

const menuItems = route.matched[0]?.children
  ?.filter(r => !r.meta?.hideMenu)
  .map(r => ({ path: r.path, title: r.meta?.title, icon: r.meta?.icon })) || []

function toggleCollapsed() {
  appStore.toggleCollapsed()
}

function logout() {
  authStore.logout()
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
  overflow: hidden;
}

.layout-aside {
  background: var(--sidebar-bg);
  transition: width var(--transition-duration);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.logo-wrapper {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  gap: 10px;
  white-space: nowrap;
}

.logo-icon {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #409eff, #67c23a);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.logo-text {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.side-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;

  .el-menu-item {
    margin: 4px 8px;
    border-radius: 8px;

    &:hover {
      background: rgba(255, 255, 255, 0.08) !important;
    }

    &.is-active {
      background: linear-gradient(135deg, #409eff, #337ecc) !important;
      border-radius: 8px;
    }
  }
}

.layout-main {
  flex-direction: column;
}

.layout-header {
  height: var(--header-height);
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
  color: #606266;
  transition: color 0.2s;

  &:hover {
    color: var(--primary-color);
  }
}

.breadcrumb {
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;

  &:hover {
    background: #f5f7fa;
  }
}

.username {
  font-size: 14px;
  color: #303133;
}

.layout-content {
  background: var(--bg-color);
  overflow-y: auto;
  padding: 20px;
}
</style>