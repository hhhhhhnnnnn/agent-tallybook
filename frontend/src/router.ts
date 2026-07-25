import { createRouter, createWebHistory } from 'vue-router'
import NotesView from './views/NotesView.vue'
import PracticeView from './views/PracticeView.vue'
import WeaknessesView from './views/WeaknessesView.vue'
import HistoryView from './views/HistoryView.vue'
import SettingsView from './views/SettingsView.vue'
import LoginView from './views/LoginView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/notes' },
    { path: '/login', component: LoginView },
    { path: '/notes', component: NotesView, meta: { requiresAuth: true } },
    { path: '/practice', component: PracticeView, meta: { requiresAuth: true } },
    { path: '/weaknesses', component: WeaknessesView, meta: { requiresAuth: true } },
    { path: '/history', component: HistoryView, meta: { requiresAuth: true } },
    { path: '/settings', component: SettingsView, meta: { requiresAuth: true } }
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('tallybook_token')
  if (to.meta.requiresAuth && !token) {
    return '/login'
  }
})

export default router
