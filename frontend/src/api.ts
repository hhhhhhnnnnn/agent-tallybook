import axios from 'axios'
import type {
  AnswerFeedbackResponse,
  ApiResponse,
  Note,
  PracticeRecord,
  PracticeSession,
  QuestionResponse,
  Tag,
  Weakness
} from './types'

const client = axios.create({ baseURL: '/api' })

client.interceptors.response.use((response) => {
  const body = response.data as ApiResponse<unknown>
  if (body && body.success === false) {
    throw new Error(body.message || '请求失败')
  }
  return response
})

const unwrap = <T>(promise: Promise<{ data: ApiResponse<T> }>) => promise.then((response) => response.data.data)

export const api = {
  listNotes: (params?: { keyword?: string; tagId?: number }) => unwrap<Note[]>(client.get('/notes', { params })),
  createNote: (payload: { title: string; content: string; summary?: string; tagIds: number[] }) =>
    unwrap<Note>(client.post('/notes', payload)),
  updateNote: (id: number, payload: { title: string; content: string; summary?: string; tagIds: number[] }) =>
    unwrap<Note>(client.put(`/notes/${id}`, payload)),
  deleteNote: (id: number) => unwrap<void>(client.delete(`/notes/${id}`)),
  listTags: () => unwrap<Tag[]>(client.get('/tags')),
  createTag: (payload: { name: string; color: string }) => unwrap<Tag>(client.post('/tags', payload)),
  deleteTag: (id: number) => unwrap<void>(client.delete(`/tags/${id}`)),
  createSession: (payload: { title?: string; noteIds: number[] }) =>
    unwrap<PracticeSession>(client.post('/practice/sessions', payload)),
  listSessions: () => unwrap<PracticeSession[]>(client.get('/practice/sessions')),
  getSession: (id: number) =>
    unwrap<{ session: PracticeSession; records: PracticeRecord[] }>(client.get(`/practice/sessions/${id}`)),
  generateQuestion: (payload: { sessionId: number; noteIds: number[] }) =>
    unwrap<QuestionResponse>(client.post('/practice/questions', payload)),
  submitAnswer: (payload: { recordId: number; userAnswer: string }) =>
    unwrap<AnswerFeedbackResponse>(client.post('/practice/answers', payload)),
  finishSession: (id: number) => unwrap<PracticeSession>(client.post(`/practice/sessions/${id}/finish`)),
  listWeaknesses: () => unwrap<Weakness[]>(client.get('/weaknesses')),
  updateWeaknessStatus: (id: number, status: 'OPEN' | 'IMPROVED') =>
    unwrap<Weakness>(client.put(`/weaknesses/${id}/status`, { status })),
  getLlmConfig: () =>
    unwrap<{ id: number; apiBaseUrl: string; maskedApiKey: string; modelName: string; temperature: number } | null>(
      client.get('/settings/llm')
    ),
  saveLlmConfig: (payload: { apiBaseUrl: string; apiKey: string; modelName: string; temperature: number }) =>
    unwrap(client.put('/settings/llm', payload)),
  testLlm: () => unwrap<{ ok: boolean }>(client.post('/settings/llm/test'))
}
