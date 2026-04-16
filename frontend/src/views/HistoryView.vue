<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { api } from '../api'
import type { PracticeRecord, PracticeSession } from '../types'
import { masteryText, masteryType, safeJsonArray } from '../utils'

const sessions = ref<PracticeSession[]>([])
const activeSession = ref<PracticeSession>()
const records = ref<PracticeRecord[]>([])

const load = async () => {
  sessions.value = await api.listSessions()
  if (!activeSession.value && sessions.value.length) {
    await selectSession(sessions.value[0])
  }
}

const selectSession = async (session: PracticeSession) => {
  activeSession.value = session
  const detail = await api.getSession(session.id)
  records.value = detail.records
}

onMounted(load)
</script>

<template>
  <section class="page">
    <header class="page-header">
      <div>
        <span class="eyebrow">Review</span>
        <h1 class="page-title">历史</h1>
        <p class="page-subtitle">复盘每一次问题、答案、反馈和追问。</p>
      </div>
      <el-button class="ghost-button" :icon="Refresh" @click="load">刷新</el-button>
    </header>

    <div class="split-layout">
      <div class="surface panel">
        <h2 class="panel-title">练习会话</h2>
        <article v-for="session in sessions" :key="session.id" class="note-row" @click="selectSession(session)">
          <h3 class="note-title">{{ session.title }}</h3>
          <div class="note-meta">
            <el-tag size="small" :type="session.status === 'FINISHED' ? 'info' : 'success'">
              {{ session.status === 'FINISHED' ? '已结束' : '进行中' }}
            </el-tag>
            <span>{{ session.startedAt }}</span>
          </div>
        </article>
        <div v-if="sessions.length === 0" class="empty-state">暂无练习历史。</div>
      </div>

      <div class="surface panel">
        <h2 class="panel-title">{{ activeSession?.title || '记录详情' }}</h2>
        <article v-for="record in records" :key="record.id" class="history-record">
          <div class="toolbar">
            <strong>{{ record.question }}</strong>
            <el-tag v-if="record.mastery" :type="masteryType(record.mastery)">
              {{ masteryText[record.mastery] }} · {{ record.score }} 分
            </el-tag>
          </div>
          <p class="muted">你的回答：{{ record.userAnswer || '尚未回答' }}</p>
          <p>{{ record.feedback }}</p>
          <div class="inline-meta">
            <el-tag v-for="point in safeJsonArray(record.missingPoints)" :key="point" type="warning">
              {{ point }}
            </el-tag>
          </div>
          <p v-if="record.referenceAnswer" class="muted">参考答案：{{ record.referenceAnswer }}</p>
          <p v-if="record.followUpQuestion">追问：{{ record.followUpQuestion }}</p>
        </article>
        <div v-if="activeSession && records.length === 0" class="empty-state">这个会话还没有问答记录。</div>
        <div v-if="!activeSession" class="empty-state">选择左侧会话查看记录。</div>
      </div>
    </div>
  </section>
</template>
