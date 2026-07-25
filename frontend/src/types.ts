export interface AuthResponse {
  userId: number
  username: string
  token: string
}

export interface WeakNoteSummary {
  noteId: number
  noteTitle: string
  averageScore: number
  masteryStatus: MasteryStatus
  weaknessCount: number
  weaknesses: string[]
}

export interface CoachOverviewResponse {
  overallAssessment: string
  focusArea: string
  weakNotes: WeakNoteSummary[]
  suggestedNoteIds: number[]
  masteryDistribution: Record<string, number>
  totalNotes: number
  openWeaknessCount: number
}

export type MasteryStatus = 'UNPRACTICED' | 'WEAK' | 'PARTIAL' | 'MASTERED'

export interface ApiResponse<T> {
  success: boolean
  data: T
  message?: string
}

export interface Tag {
  id: number
  name: string
  color: string
}

export interface Note {
  id: number
  title: string
  content: string
  summary?: string
  masteryStatus: MasteryStatus
  averageScore: number
  practiceCount: number
  tags: Tag[]
  createdAt: string
  updatedAt: string
}

export interface PracticeSession {
  id: number
  title: string
  noteIds: string
  status: 'ACTIVE' | 'FINISHED'
  startedAt: string
  endedAt?: string
}

export interface PracticeRecord {
  id: number
  sessionId: number
  question: string
  expectedPoints?: string
  userAnswer?: string
  score?: number
  mastery?: MasteryStatus
  feedback?: string
  missingPoints?: string
  referenceAnswer?: string
  followUpQuestion?: string
  createdAt: string
}

export interface QuestionResponse {
  recordId: number
  question: string
  expectedPoints: string[]
  knowledgePoint: string
  difficulty: string
}

export interface AnswerFeedbackResponse {
  recordId: number
  score: number
  mastery: MasteryStatus
  feedback: string
  missingPoints: string[]
  referenceAnswer: string
  followUpQuestion: string
}

export interface Weakness {
  id: number
  noteId: number
  practiceRecordId?: number
  content: string
  status: 'OPEN' | 'IMPROVED'
  occurrenceCount: number
  lastSeenAt: string
}
