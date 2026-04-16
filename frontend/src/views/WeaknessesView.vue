<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Select } from '@element-plus/icons-vue'
import { api } from '../api'
import type { Weakness } from '../types'

const weaknesses = ref<Weakness[]>([])

const load = async () => {
  weaknesses.value = await api.listWeaknesses()
}

const markImproved = async (id: number) => {
  await api.updateWeaknessStatus(id, 'IMPROVED')
  ElMessage.success('已标记为改善')
  await load()
}

onMounted(load)
</script>

<template>
  <section class="page">
    <header class="page-header">
      <div>
        <span class="eyebrow">Weakness</span>
        <h1 class="page-title">薄弱点</h1>
        <p class="page-subtitle">把 AI 反馈里的遗漏点沉淀下来，形成下一次训练的入口。</p>
      </div>
      <el-button class="ghost-button" :icon="Refresh" @click="load">刷新</el-button>
    </header>

    <div class="surface panel">
      <el-table v-if="weaknesses.length" :data="weaknesses" style="width: 100%">
        <el-table-column prop="content" label="薄弱点" min-width="260" />
        <el-table-column prop="noteId" label="来源笔记" width="100" />
        <el-table-column prop="occurrenceCount" label="出现次数" width="100" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'IMPROVED' ? 'success' : 'warning'">
              {{ row.status === 'IMPROVED' ? '已改善' : '待巩固' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastSeenAt" label="最近出现" width="190" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button class="ghost-button" size="small" :icon="Select" :disabled="row.status === 'IMPROVED'" @click="markImproved(row.id)">
              标记改善
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-else class="empty-state">还没有薄弱点。完成一次训练后，遗漏点会自动出现在这里。</div>
    </div>
  </section>
</template>
