import type { MasteryStatus } from './types'

export const masteryText: Record<MasteryStatus, string> = {
  UNPRACTICED: '未练习',
  WEAK: '薄弱',
  PARTIAL: '部分掌握',
  MASTERED: '已掌握'
}

export const masteryType = (status?: MasteryStatus) => {
  if (status === 'MASTERED') return 'success'
  if (status === 'PARTIAL') return 'warning'
  if (status === 'WEAK') return 'danger'
  return 'info'
}

export const safeJsonArray = (value?: string) => {
  if (!value) return []
  try {
    const parsed = JSON.parse(value)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}
