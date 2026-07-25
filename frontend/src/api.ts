import axios from 'axios'
import type {
  AnswerFeedbackResponse,
  ApiResponse,
  CoachOverviewResponse,
  Note,
  PracticeRecord,
  PracticeSession,
  QuestionResponse,
  Tag,
  Weakness
} from './types'

export const client = axios.create({ baseURL: '' })

client.interceptors.request.use((config) => {
  const token = localStorage.getItem('tallybook_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

client.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResponse<unknown>
    if (body && body.success === false) {
      throw new Error(body.message || '请求失败')
    }
    return response
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('tallybook_token')
      localStorage.removeItem('tallybook_username')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

const unwrap = <T>(promise: Promise<{ data: ApiResponse<T> }>) => promise.then((response) => response.data.data)

export const api = {
  listNotes: (params?: { keyword?: string; tagId?: number }) => unwrap<Note[]>(client.get('/api/notes', { params })),
  createNote: (payload: { title: string; content: string; summary?: string; tagIds: number[] }) =>
    unwrap<Note>(client.post('/api/notes', payload)),
  updateNote: (id: number, payload: { title: string; content: string; summary?: string; tagIds: number[] }) =>
    unwrap<Note>(client.put(`/api/notes/${id}`, payload)),
  deleteNote: (id: number) => unwrap<void>(client.delete(`/api/notes/${id}`)),
  listTags: () => unwrap<Tag[]>(client.get('/api/tags')),
  createTag: (payload: { name: string; color: string }) => unwrap<Tag>(client.post('/api/tags', payload)),
  deleteTag: (id: number) => unwrap<void>(client.delete(`/api/tags/${id}`)),
  createSession: (payload: { title?: string; noteIds: number[] }) =>
    unwrap<PracticeSession>(client.post('/api/practice/sessions', payload)),
  listSessions: () => unwrap<PracticeSession[]>(client.get('/api/practice/sessions')),
  getSession: (id: number) =>
    unwrap<{ session: PracticeSession; records: PracticeRecord[] }>(client.get(`/api/practice/sessions/${id}`)),
  generateQuestion: (payload: { sessionId: number; noteIds: number[] }) =>
    unwrap<QuestionResponse>(client.post('/api/practice/questions', payload)),
  submitAnswer: (payload: { recordId: number; userAnswer: string }) =>
    unwrap<AnswerFeedbackResponse>(client.post('/api/practice/answers', payload)),
  finishSession: (id: number) => unwrap<PracticeSession>(client.post(`/api/practice/sessions/${id}/finish`)),
  listWeaknesses: () => unwrap<Weakness[]>(client.get('/api/weaknesses')),
  updateWeaknessStatus: (id: number, status: 'OPEN' | 'IMPROVED') =>
    unwrap<Weakness>(client.put(`/api/weaknesses/${id}/status`, { status })),
  getLlmConfig: () =>
    unwrap<{ id: number; apiBaseUrl: string; maskedApiKey: string; modelName: string; temperature: number } | null>(
      client.get('/api/settings/llm')
    ),
  saveLlmConfig: (payload: { apiBaseUrl: string; apiKey: string; modelName: string; temperature: number }) =>
    unwrap(client.put('/api/settings/llm', payload)),
  testLlm: () => unwrap<{ ok: boolean }>(client.post('/api/settings/llm/test')),
  getCoachOverview: () => unwrap<CoachOverviewResponse>(client.get('/api/coach/overview')),
  generateCoachQuestion: (payload: { sessionId: number; noteIds: number[] }) =>
    unwrap<QuestionResponse>(client.post('/api/coach/questions', payload))
}
