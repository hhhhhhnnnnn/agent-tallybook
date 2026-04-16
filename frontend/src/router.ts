import { createRouter, createWebHistory } from 'vue-router'
import NotesView from './views/NotesView.vue'
import PracticeView from './views/PracticeView.vue'
import WeaknessesView from './views/WeaknessesView.vue'
import HistoryView from './views/HistoryView.vue'
import SettingsView from './views/SettingsView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/notes' },
    { path: '/notes', component: NotesView },
    { path: '/practice', component: PracticeView },
    { path: '/weaknesses', component: WeaknessesView },
    { path: '/history', component: HistoryView },
    { path: '/settings', component: SettingsView }
  ]
})

export default router
