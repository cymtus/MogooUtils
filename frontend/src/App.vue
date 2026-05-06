<script setup>
import { useRouter, useRoute } from 'vue-router'
import { computed } from 'vue'
import { Document, Upload, DataAnalysis, Memo } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)

const menuItems = [
  { path: '/details', title: '送货明细', icon: Document },
  { path: '/import', title: '数据导入', icon: Upload },
  { path: '/statistics', title: '统计看板', icon: DataAnalysis },
  { path: '/logs', title: '变更日志', icon: Memo }
]

const handleSelect = (path) => {
  router.push(path)
}
</script>

<template>
  <el-container class="app-container">
    <el-aside width="240px" class="app-aside">
      <div class="logo">
        <div class="logo-icon">📦</div>
        <div class="logo-content">
          <div class="logo-title">食堂送货管理</div>
          <div class="logo-subtitle"></div>
        </div>
      </div>

      <div class="menu-wrapper">
        <el-menu
          :default-active="activeMenu"
          background-color="transparent"
          text-color="#64748b"
          active-text-color="#409eff"
          @select="handleSelect"
        >
          <el-menu-item
            v-for="item in menuItems"
            :key="item.path"
            :index="item.path"
            class="custom-menu-item"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </el-menu>
      </div>
    </el-aside>

    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body, #app { height: 100%; }

.app-container { height: 100vh; }

/* 侧边栏 */
.app-aside {
  background: #ffffff;
  border-right: 1px solid #e2e8f0;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

/* Logo 区域 */
.logo {
  height: 80px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px;
  border-bottom: 1px solid #e2e8f0;
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.logo-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.logo-title {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.logo-subtitle {
  font-size: 11px;
  color: #94a3b8;
  font-weight: 500;
  letter-spacing: 0.5px;
}

/* 菜单区域 */
.menu-wrapper {
  padding: 16px 12px;
  flex: 1;
}

/* Element Plus 菜单覆盖 */
.el-menu {
  border-right: none !important;
  background: transparent !important;
}

.custom-menu-item {
  border-radius: 8px !important;
  margin-bottom: 4px;
  height: 48px !important;
  line-height: 48px !important;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.custom-menu-item:hover {
  background: #f1f5f9 !important;
  color: #409eff !important;
}

.custom-menu-item.is-active {
  background: #ecf5ff !important;
  color: #409eff !important;
  font-weight: 600;
}

.custom-menu-item .el-icon {
  font-size: 18px;
  margin-right: 8px;
}

/* 主内容区 */
.app-main {
  background: #f8fafc;
  padding: 24px;
  overflow-y: auto;
}

/* 滚动条样式 */
.app-aside::-webkit-scrollbar,
.app-main::-webkit-scrollbar {
  width: 6px;
}

.app-aside::-webkit-scrollbar-thumb,
.app-main::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 3px;
}

.app-aside::-webkit-scrollbar-thumb:hover,
.app-main::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>