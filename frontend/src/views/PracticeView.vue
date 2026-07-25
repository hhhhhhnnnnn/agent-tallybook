<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, DataAnalysis, MagicStick, Promotion, SwitchButton } from '@element-plus/icons-vue'
import { api } from '../api'
import type { AnswerFeedbackResponse, CoachOverviewResponse, Note, PracticeSession, QuestionResponse } from '../types'
import { masteryText, masteryType } from '../utils'

const route = useRoute()
const selectedNoteIds = ref<number[]>([])
const notes = ref<Note[]>([])
const session = ref<PracticeSession>()
const question = ref<QuestionResponse>()
const feedback = ref<AnswerFeedbackResponse>()
const answer = ref('')
const loading = ref(false)

// Coach mode
const coachMode = ref(false)
const coachOverview = ref<CoachOverviewResponse>()
const coachLoading = ref(false)
const coachHistory = ref<AnswerFeedbackResponse[]>([])

const selectedNotes = computed(() => notes.value.filter((note) => selectedNoteIds.value.includes(note.id)))

const sessionAverageScore = computed(() => {
  if (coachHistory.value.length === 0) return 0
  const sum = coachHistory.value.reduce((acc, f) => acc + f.score, 0)
  return Math.round(sum / coachHistory.value.length)
})

const coachSummary = computed(() => {
  if (coachHistory.value.length === 0) return null
  const weaknesses = [...new Set(coachHistory.value.flatMap((f) => f.missingPoints))]
  return { weaknessCount: weaknesses.length, weaknesses }
})

watch(coachMode, async (on) => {
  if (on && !session.value) {
    await loadCoachOverview()
  } else if (!on) {
    coachOverview.value = undefined
  }
})

const loadCoachOverview = async () => {
  coachLoading.value = true
  try {
    coachOverview.value = await api.getCoachOverview()
    if (coachOverview.value.suggestedNoteIds.length > 0) {
      selectedNoteIds.value = coachOverview.value.suggestedNoteIds
    }
  } finally {
    coachLoading.value = false
  }
}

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
    if (coachMode.value) {
      question.value = await api.generateCoachQuestion({ sessionId: session.value.id, noteIds: selectedNoteIds.value })
    } else {
      question.value = await api.generateQuestion({ sessionId: session.value.id, noteIds: selectedNoteIds.value })
    }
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
    if (coachMode.value) {
      coachHistory.value.push(feedback.value)
    }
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
  coachHistory.value = []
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
      <div class="coach-toggle" style="margin-top: 14px; display: flex; align-items: center">
        <el-switch v-model="coachMode" :loading="coachLoading" />
        <span style="margin-left: 8px; font-size: 14px; font-weight: 600; color: var(--graphite)">AI 教练模式</span>
        <el-tag v-if="coachMode" type="success" size="small" effect="plain" style="margin-left: 8px">
          问题将针对薄弱点生成
        </el-tag>
      </div>
    </div>

    <div v-if="!session && coachMode && coachOverview" class="surface panel" style="margin-top: 2px">
      <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 16px">
        <el-icon :size="20" color="#2f7cf6"><DataAnalysis /></el-icon>
        <h2 class="panel-title" style="margin: 0">AI 教练分析</h2>
      </div>

      <div style="margin-bottom: 16px">
        <strong style="display: block; margin-bottom: 4px">总体评估</strong>
        <p style="margin: 0; color: var(--muted); line-height: 1.7">{{ coachOverview.overallAssessment }}</p>
      </div>

      <div style="margin-bottom: 16px">
        <strong style="display: block; margin-bottom: 4px">重点方向</strong>
        <el-tag type="danger" effect="plain">{{ coachOverview.focusArea }}</el-tag>
      </div>

      <div style="display: flex; gap: 16px; margin-bottom: 16px">
        <div class="stat-card">
          <span class="stat-value">{{ coachOverview.totalNotes }}</span>
          <span class="stat-label">总笔记</span>
        </div>
        <div class="stat-card">
          <span class="stat-value">{{ coachOverview.openWeaknessCount }}</span>
          <span class="stat-label">待巩固点</span>
        </div>
        <div class="stat-card">
          <span class="stat-value">{{ coachOverview.masteryDistribution.MASTERED || 0 }}</span>
          <span class="stat-label">已掌握</span>
        </div>
        <div class="stat-card">
          <span class="stat-value" style="color: var(--clay)">{{ coachOverview.masteryDistribution.WEAK || 0 }}</span>
          <span class="stat-label">薄弱</span>
        </div>
      </div>

      <div v-if="coachOverview.weakNotes.length">
        <strong style="display: block; margin-bottom: 8px">需重点练习的笔记</strong>
        <el-table :data="coachOverview.weakNotes" style="width: 100%" size="small" :show-header="true">
          <el-table-column prop="noteTitle" label="笔记" min-width="160" />
          <el-table-column prop="averageScore" label="平均分" width="80" align="center" />
          <el-table-column prop="weaknessCount" label="薄弱点" width="80" align="center" />
          <el-table-column label="薄弱点详情" min-width="200">
            <template #default="{ row }">
              <el-tag v-for="w in row.weaknesses.slice(0, 3)" :key="w" type="warning" size="small" style="margin: 2px">
                {{ w }}
              </el-tag>
              <span v-if="row.weaknesses.length > 3" class="muted" style="margin-left: 4px; font-size: 12px">
                +{{ row.weaknesses.length - 3 }} 更多
              </span>
            </template>
          </el-table-column>
        </el-table>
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

    <div v-else-if="coachHistory.length > 0" class="surface panel" style="margin-top: 2px">
      <h2 class="panel-title">训练总结</h2>
      <div style="display: flex; gap: 24px; margin-bottom: 16px">
        <div>
          <span class="muted">本轮平均分</span>
          <div style="font-size: 32px; font-weight: 800; color: var(--sage); line-height: 1.2">{{ sessionAverageScore }}</div>
        </div>
        <div>
          <span class="muted">待巩固知识点</span>
          <div style="font-size: 32px; font-weight: 800; color: var(--clay); line-height: 1.2">{{ coachSummary?.weaknessCount || 0 }}</div>
        </div>
      </div>
      <p class="muted" style="line-height: 1.7">
        <template v-if="sessionAverageScore >= 80">表现不错，继续保持！薄弱点已有明显改善。</template>
        <template v-else-if="sessionAverageScore >= 60">有一定基础，针对遗漏点反复练习效果会更好。</template>
        <template v-else>薄弱点较多，建议继续开启教练模式，让 AI 针对性地出题。</template>
      </p>
      <div v-if="coachSummary?.weaknesses.length">
        <el-tag v-for="point in coachSummary.weaknesses" :key="point" type="warning" style="margin: 4px">
          {{ point }}
        </el-tag>
      </div>
    </div>
    <div v-else class="surface empty-state">{{ coachMode ? 'AI 教练已就绪，选择笔记开始训练' : '选择笔记后开始练习，AI 会基于你的内容生成第一道问题。' }}</div>
  </section>
</template>
