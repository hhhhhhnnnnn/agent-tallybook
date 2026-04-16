<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import DOMPurify from 'dompurify'
import { marked } from 'marked'
import {
  ArrowLeft,
  Delete,
  Document,
  EditPen,
  FolderAdd,
  Grid,
  MagicStick,
  MoreFilled,
  Plus,
  Search,
  Select,
  Star
} from '@element-plus/icons-vue'
import { api } from '../api'
import type { Note, Tag } from '../types'
import { masteryText, masteryType } from '../utils'

const router = useRouter()
const notes = ref<Note[]>([])
const tags = ref<Tag[]>([])
const selectedNoteIds = ref<number[]>([])
const activeTagId = ref<number>()
const keyword = ref('')
const editingId = ref<number>()
const detailOpen = ref(false)
const editorMode = ref<'edit' | 'preview' | 'split'>('split')
const form = reactive({ title: '', content: '', summary: '', tagIds: [] as number[] })

const activeNote = computed(() => notes.value.find((note) => note.id === editingId.value))
const activeKnowledgeName = computed(() => {
  const firstTagId = form.tagIds[0]
  return tags.value.find((tag) => tag.id === firstTagId)?.name || activeNote.value?.tags[0]?.name || '未归档知识库'
})
const practicedCount = computed(() => notes.value.filter((note) => note.masteryStatus !== 'UNPRACTICED').length)
const weakCount = computed(() => notes.value.filter((note) => note.masteryStatus === 'WEAK').length)
const filteredNotes = computed(() => notes.value)
const renderedMarkdown = computed(() => DOMPurify.sanitize(marked.parse(form.content || '') as string))

const load = async () => {
  tags.value = await api.listTags()
  notes.value = await api.listNotes({ keyword: keyword.value || undefined, tagId: activeTagId.value })
}

const setSidebarCollapsed = (value: boolean) => {
  window.dispatchEvent(new CustomEvent('tallybook:sidebar-collapse', { detail: value }))
}

const openNote = (note: Note) => {
  editingId.value = note.id
  detailOpen.value = true
  setSidebarCollapsed(true)
  form.title = note.title
  form.content = note.content
  form.summary = note.summary || ''
  form.tagIds = note.tags.map((tag) => tag.id)
}

const newNote = () => {
  editingId.value = undefined
  detailOpen.value = true
  setSidebarCollapsed(true)
  form.title = ''
  form.content = ''
  form.summary = ''
  form.tagIds = []
}

const backToList = () => {
  detailOpen.value = false
  setSidebarCollapsed(false)
}

const saveNote = async () => {
  const payload = { title: form.title, content: form.content, summary: form.summary, tagIds: form.tagIds }
  const saved = editingId.value ? await api.updateNote(editingId.value, payload) : await api.createNote(payload)
  editingId.value = saved.id
  ElMessage.success(editingId.value ? '笔记已保存' : '笔记已创建')
  await load()
}

const removeNote = async () => {
  if (!editingId.value) return
  await ElMessageBox.confirm('确定删除这篇笔记吗？', '删除笔记', { type: 'warning' })
  await api.deleteNote(editingId.value)
  selectedNoteIds.value = selectedNoteIds.value.filter((id) => id !== editingId.value)
  editingId.value = undefined
  detailOpen.value = false
  await load()
}

const createTag = async () => {
  const name = window.prompt('标签名称')
  if (!name) return
  await api.createTag({ name, color: '#2f6555' })
  await load()
}

const startPractice = async (ids = selectedNoteIds.value) => {
  if (ids.length === 0) {
    ElMessage.warning('请先选择至少一篇笔记')
    return
  }
  await router.push({ path: '/practice', query: { notes: ids.join(',') } })
}

const toggleSelection = (noteId: number, checked: boolean) => {
  selectedNoteIds.value = checked
    ? [...new Set([...selectedNoteIds.value, noteId])]
    : selectedNoteIds.value.filter((id) => id !== noteId)
}

onMounted(load)
</script>

<template>
  <section v-if="!detailOpen" class="notes-home">
    <section class="document-board">
      <div class="document-heading">
        <div>
          <span class="eyebrow">Documents</span>
          <h1>文档</h1>
          <p>管理所有知识笔记，选择文档后进入独立笔记工作区。</p>
        </div>
        <div class="document-filters">
          <el-input
            v-model="keyword"
            clearable
            :prefix-icon="Search"
            placeholder="搜索文档"
            style="width: 280px"
            @change="load"
          />
          <el-select v-model="activeTagId" clearable placeholder="归属" style="width: 150px" @change="load">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
        </div>
      </div>

      <div class="quick-actions">
        <button class="quick-action primary" type="button" @click="newNote">
          <el-icon><Document /></el-icon>
          <span>
            <strong>新建笔记</strong>
            <small>记录知识内容</small>
          </span>
        </button>
        <button class="quick-action" type="button" @click="createTag">
          <el-icon><FolderAdd /></el-icon>
          <span>
            <strong>新建知识库</strong>
            <small>用标签归档</small>
          </span>
        </button>
        <button class="quick-action" type="button">
          <el-icon><Grid /></el-icon>
          <span>
            <strong>模板中心</strong>
            <small>后续扩展</small>
          </span>
        </button>
        <button class="quick-action" type="button" @click="startPractice()">
          <el-icon><MagicStick /></el-icon>
          <span>
            <strong>AI 训练</strong>
            <small>训练选中文档</small>
          </span>
        </button>
      </div>

      <div class="doc-table">
        <div class="doc-table-head">
          <span>标题</span>
          <span>归属</span>
          <span>掌握度</span>
          <span>更新时间</span>
          <span></span>
        </div>

        <article v-for="note in filteredNotes" :key="note.id" class="doc-row" @click="openNote(note)">
          <div class="doc-name">
            <el-checkbox :model-value="selectedNoteIds.includes(note.id)" @click.stop @change="(checked: boolean) => toggleSelection(note.id, checked)" />
            <el-icon class="doc-icon"><Document /></el-icon>
            <strong>{{ note.title }}</strong>
            <el-icon class="row-edit"><EditPen /></el-icon>
          </div>
          <div class="doc-muted">
            {{ note.tags[0]?.name || '默认知识库' }}
          </div>
          <div>
            <el-tag size="small" :type="masteryType(note.masteryStatus)">
              {{ masteryText[note.masteryStatus] }}
            </el-tag>
          </div>
          <div class="doc-muted">{{ note.updatedAt?.slice(0, 16).replace('T', ' ') }}</div>
          <el-icon class="doc-more"><MoreFilled /></el-icon>
        </article>

        <div v-if="notes.length === 0" class="empty-state">还没有文档。从上方“新建笔记”开始。</div>
      </div>
    </section>
  </section>

  <section v-else class="note-workspace">
    <aside class="note-catalog">
      <div class="catalog-title">
        <button class="icon-command" type="button" @click="backToList">
          <el-icon><ArrowLeft /></el-icon>
        </button>
        <strong>{{ activeKnowledgeName }}</strong>
        <button class="catalog-add" type="button" @click="newNote">
          <el-icon><Plus /></el-icon>
        </button>
      </div>

      <nav class="catalog-nav">
        <button class="active" type="button">首页</button>
        <button type="button">目录</button>
      </nav>

      <div class="catalog-list">
        <button
          v-for="note in notes"
          :key="note.id"
          :class="{ active: note.id === editingId }"
          type="button"
          @click="openNote(note)"
        >
          <span>{{ note.title }}</span>
          <small>{{ note.tags[0]?.name || '默认知识库' }}</small>
        </button>
      </div>
    </aside>

    <main class="note-editor-stage">
      <header class="editor-topbar">
        <div class="editor-crumb">
          <span>{{ form.title || '未命名笔记' }}</span>
          <el-tag v-if="activeNote" size="small" :type="masteryType(activeNote.masteryStatus)">
            {{ masteryText[activeNote.masteryStatus] }}
          </el-tag>
        </div>
        <div class="editor-actions">
          <button class="icon-command" type="button" @click="saveNote">
            <el-icon><Select /></el-icon>
          </button>
          <button class="icon-command" type="button" @click="startPractice(editingId ? [editingId] : [])">
            <el-icon><MagicStick /></el-icon>
          </button>
          <button class="icon-command danger" type="button" :disabled="!editingId" @click="removeNote">
            <el-icon><Delete /></el-icon>
          </button>
          <el-icon class="editor-star"><Star /></el-icon>
        </div>
      </header>

      <section class="editor-canvas">
        <div class="editor-meta">
          <el-select v-model="form.tagIds" multiple placeholder="归属知识库" style="width: 280px">
            <el-option v-for="tag in tags" :key="tag.id" :label="tag.name" :value="tag.id" />
          </el-select>
          <span>{{ activeNote?.practiceCount || 0 }} 次练习</span>
          <span>{{ activeNote?.averageScore || 0 }} 平均分</span>
        </div>

        <el-input v-model="form.title" class="canvas-title" placeholder="无标题笔记" />
        <el-input v-model="form.summary" class="canvas-summary" placeholder="添加一句摘要，帮助之后快速回忆这篇笔记" />
        <div class="markdown-toolbar">
          <el-segmented
            v-model="editorMode"
            :options="[
              { label: '编辑', value: 'edit' },
              { label: '分屏', value: 'split' },
              { label: '预览', value: 'preview' }
            ]"
          />
          <span>支持标题、列表、引用、代码块、表格等 Markdown 语法</span>
        </div>
        <div class="markdown-workbench" :class="`mode-${editorMode}`">
          <el-input
            v-if="editorMode !== 'preview'"
            v-model="form.content"
            class="canvas-body markdown-source"
            type="textarea"
            placeholder="例如：&#10;## 核心概念&#10;- 用自己的话解释知识点&#10;- 记录示例和疑问&#10;&#10;```sql&#10;select * from users where id = 1;&#10;```"
          />
          <article v-if="editorMode !== 'edit'" class="markdown-preview" v-html="renderedMarkdown"></article>
        </div>
      </section>
    </main>
  </section>
</template>
