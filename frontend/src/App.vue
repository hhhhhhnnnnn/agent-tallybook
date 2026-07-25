<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'
import { Collection, DataAnalysis, EditPen, Expand, Fold, Histogram, Setting, SwitchButton, UserFilled } from '@element-plus/icons-vue'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const isLoginPage = computed(() => route.path === '/login')

function handleLogout() {
  auth.logout()
  router.push('/login')
}

const navItems = [
  { to: '/notes', label: '笔记', hint: '输入与归档', icon: EditPen },
  { to: '/practice', label: '训练', hint: '提问与反馈', icon: DataAnalysis },
  { to: '/weaknesses', label: '薄弱点', hint: '遗漏沉淀', icon: Histogram },
  { to: '/history', label: '历史', hint: '复盘记录', icon: Collection },
  { to: '/settings', label: '设置', hint: '模型接口', icon: Setting }
]

const collapsed = ref(false)

const handleSidebarCollapse = (event: Event) => {
  const nextValue = (event as CustomEvent<boolean>).detail
  collapsed.value = typeof nextValue === 'boolean' ? nextValue : true
}

onMounted(() => {
  window.addEventListener('tallybook:sidebar-collapse', handleSidebarCollapse)
})

onBeforeUnmount(() => {
  window.removeEventListener('tallybook:sidebar-collapse', handleSidebarCollapse)
})
</script>

<template>
  <RouterView v-if="isLoginPage" />
  <div v-else class="app-shell" :class="{ 'is-collapsed': collapsed }">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">T</div>
        <div class="brand-copy">
          <strong>Agent Tallybook</strong>
          <span>AI 知识训练账本</span>
        </div>
      </div>

      <nav class="nav-list">
        <RouterLink v-for="item in navItems" :key="item.to" :to="item.to" class="nav-item">
          <el-icon><component :is="item.icon" /></el-icon>
          <span class="nav-copy">
            <strong>{{ item.label }}</strong>
            <small>{{ item.hint }}</small>
          </span>
        </RouterLink>
      </nav>

      <div class="sidebar-bottom">
        <div class="sidebar-user">
          <el-icon class="user-icon"><UserFilled /></el-icon>
          <span class="user-name">{{ auth.username }}</span>
          <el-tooltip content="退出登录" placement="right">
            <button class="logout-btn" type="button" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
            </button>
          </el-tooltip>
        </div>
        <div class="sidebar-footer">
          <span>Knowledge loop</span>
          <strong>Input -> Recall -> Improve</strong>
        </div>
        <button class="sidebar-toggle" type="button" :aria-label="collapsed ? '展开导航' : '收起导航'" @click="collapsed = !collapsed">
          <el-icon><component :is="collapsed ? Expand : Fold" /></el-icon>
        </button>
      </div>
    </aside>

    <main class="workspace">
      <RouterView />
    </main>
  </div>
</template>
