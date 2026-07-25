import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { client } from '../api'
import type { AuthResponse } from '../types'

const TOKEN_KEY = 'tallybook_token'
const USERNAME_KEY = 'tallybook_username'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const username = ref(localStorage.getItem(USERNAME_KEY) || '')

  const isLoggedIn = computed(() => !!token.value)

  function setAuth(resp: AuthResponse) {
    token.value = resp.token
    username.value = resp.username
    localStorage.setItem(TOKEN_KEY, resp.token)
    localStorage.setItem(USERNAME_KEY, resp.username)
  }

  function clearAuth() {
    token.value = ''
    username.value = ''
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USERNAME_KEY)
  }

  async function login(payload: { username: string; password: string }) {
    const { data } = await client.post<{ success: boolean; data: AuthResponse }>('/api/auth/login', payload)
    setAuth(data.data)
  }

  async function register(payload: { username: string; password: string }) {
    const { data } = await client.post<{ success: boolean; data: AuthResponse }>('/api/auth/register', payload)
    setAuth(data.data)
  }

  function logout() {
    clearAuth()
  }

  return { token, username, isLoggedIn, login, register, logout }
})
