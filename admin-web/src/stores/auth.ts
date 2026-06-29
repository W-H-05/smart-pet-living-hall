import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/modules/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')

  async function login(form: { username: string; password: string }) {
    const res: any = await loginApi(form)
    token.value = res.data.token
    username.value = res.data.username || form.username
    localStorage.setItem('token', token.value)
    localStorage.setItem('username', username.value)
    router.push('/dashboard')
  }

  function logout() {
    token.value = ''
    username.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    router.push('/login')
  }

  return { token, username, login, logout }
})