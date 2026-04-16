<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, MagicStick, Promotion, SwitchButton } from '@element-plus/icons-vue'
import { api } from '../api'
import type { AnswerFeedbackResponse, Note, PracticeSession, QuestionResponse } from '../types'
import { masteryText, masteryType } from '../utils'

const route = useRoute()
const selectedNoteIds = ref<number[]>([])
const notes = ref<Note[]>([])
const session = ref<PracticeSession>()
const question = ref<QuestionResponse>()
const feedback = ref<AnswerFeedbackResponse>()
const answer = ref('')
const loading = ref(false)

const selectedNotes = computed(() => notes.value.filter((note) => selectedNoteIds.value.includes(note.id)))

const load = async () => {
  notes.value = await api.listNotes()
  const ids = String(route.query.notes || '')
    .split(',')
    .map((item) => Number(item))
    .filter(Boolean)
  selectedNoteIds.value = ids
}

const start = async () => {
  if (selectedNoteIds.value.length === 0) {
    ElMessage.warning('请选择训练笔记')
    return
  }
  loading.value = true
  try {
    session.value = await api.createSession({ noteIds: selectedNoteIds.value })
    await nextQuestion()
  } finally {
    loading.value = false
  }
}

const nextQuestion = async () => {
  if (!session.value) return
  loading.value = true
  answer.value = ''
  feedback.value = undefined
  try {
    question.value = await api.generateQuestion({ sessionId: session.value.id, noteIds: selectedNoteIds.value })
  } finally {
    loading.value = false
  }
}

const submit = async () => {
  if (!question.value || !answer.value.trim()) {
    ElMessage.warning('请先写下你的回答')
    return
  }
  loading.value = true
  try {
    feedback.value = await api.submitAnswer({ recordId: question.value.recordId, userAnswer: answer.value })
  } finally {
    loading.value = false
  }
}

const finish = async () => {
  if (session.value) {
    await api.finishSession(session.value.id)
  }
  session.value = undefined
  question.value = undefined
  feedback.value = undefined
  answer.value = ''
}

onMounted(load)
</script>

<template>
  <section class="page">
    <header class="page-header">
      <div>
        <span class="eyebrow">Practice</span>
        <h1 class="page-title">AI 输出训练</h1>
        <p class="page-subtitle">把选中的笔记变成一次问答练习。系统会评分、指出遗漏，并给出下一步追问。</p>
      </div>
      <div class="command-bar">
        <el-button v-if="!session" class="action-button" :icon="Promotion" :loading="loading" @click="start">
          开始练习
        </el-button>
        <el-button v-else class="ghost-button" :icon="SwitchButton" @click="finish">结束练习</el-button>
      </div>
    </header>

    <div class="workspace-band">
      <div class="toolbar">
        <div>
          <h2 class="panel-title" style="margin: 0 0 8px">本次问题库</h2>
          <span class="muted">已选择 {{ selectedNoteIds.length }} 篇笔记</span>
        </div>
        <el-select v-model="selectedNoteIds" multiple filterable placeholder="选择笔记" style="max-width: 560px; width: 100%">
          <el-option v-for="note in notes" :key="note.id" :label="note.title" :value="note.id" />
        </el-select>
      </div>
      <div class="inline-meta" style="margin-top: 14px">
        <el-tag v-for="note in selectedNotes" :key="note.id" :type="masteryType(note.masteryStatus)">
          {{ note.title }} · {{ masteryText[note.masteryStatus] }}
        </el-tag>
      </div>
    </div>

    <div v-if="question" class="practice-stage">
      <div class="surface panel question-panel">
        <div class="inline-meta">
          <el-tag>{{ question.difficulty }}</el-tag>
          <span>{{ question.knowledgePoint }}</span>
        </div>
        <p class="question-text">{{ question.question }}</p>
        <el-input
          v-model="answer"
          class="answer-box"
          type="textarea"
          placeholder="用自己的话回答。别急着追求完整，先把你真正想起来的内容写下来。"
        />
        <div class="toolbar">
          <el-button class="ghost-button" :disabled="!feedback" :icon="MagicStick" @click="nextQuestion">下一题</el-button>
          <el-button class="action-button" :icon="Check" :loading="loading" @click="submit">提交回答</el-button>
        </div>
      </div>

      <aside class="surface panel">
        <h2 class="panel-title">AI 反馈</h2>
        <div v-if="feedback" class="feedback-block">
          <div class="score-row">
            <div class="score">{{ feedback.score }}</div>
            <el-tag :type="masteryType(feedback.mastery)">{{ masteryText[feedback.mastery] }}</el-tag>
          </div>
          <p>{{ feedback.feedback }}</p>
          <div>
            <strong>遗漏点</strong>
            <el-empty v-if="feedback.missingPoints.length === 0" description="没有明显遗漏" :image-size="72" />
            <el-tag v-for="point in feedback.missingPoints" v-else :key="point" type="warning" style="margin: 8px 8px 0 0">
              {{ point }}
            </el-tag>
          </div>
          <div>
            <strong>参考答案</strong>
            <p class="muted">{{ feedback.referenceAnswer }}</p>
          </div>
          <div v-if="feedback.followUpQuestion">
            <strong>追问</strong>
            <p>{{ feedback.followUpQuestion }}</p>
          </div>
        </div>
        <div v-else class="empty-state">提交答案后，这里会变成你的即时复盘区。</div>
      </aside>
    </div>

    <div v-else class="surface empty-state">选择笔记后开始练习，AI 会基于你的内容生成第一道问题。</div>
  </section>
</template>
