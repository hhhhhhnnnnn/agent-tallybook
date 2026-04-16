<script setup lang="ts">
import { Collection, DataAnalysis, EditPen, Histogram, Setting } from '@element-plus/icons-vue'

const navItems = [
  { to: '/notes', label: '笔记', hint: '输入与归档', icon: EditPen },
  { to: '/practice', label: '训练', hint: '提问与反馈', icon: DataAnalysis },
  { to: '/weaknesses', label: '薄弱点', hint: '遗漏沉淀', icon: Histogram },
  { to: '/history', label: '历史', hint: '复盘记录', icon: Collection },
  { to: '/settings', label: '设置', hint: '模型接口', icon: Setting }
]
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">T</div>
        <div>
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

      <div class="sidebar-footer">
        <span>Knowledge loop</span>
        <strong>Input -> Recall -> Improve</strong>
      </div>
    </aside>

    <main class="workspace">
      <RouterView />
    </main>
  </div>
</template>
