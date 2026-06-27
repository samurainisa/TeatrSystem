import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import { SESSION_STORAGE_KEY } from '@/shared/config/env'
import type { User, UserRole } from '@/shared/types/user'

import { authApi } from '../api/auth-api'
import type { AuthSession, LoginPayload, ProfilePayload, RegisterPayload } from '../types'

function readSession(): AuthSession | null {
  try {
    const raw = localStorage.getItem(SESSION_STORAGE_KEY)
    if (!raw) return null
    return JSON.parse(raw) as AuthSession
  } catch {
    return null
  }
}

function writeSession(session: AuthSession | null): void {
  if (!session) {
    localStorage.removeItem(SESSION_STORAGE_KEY)
    return
  }
  localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(session))
}

export const useAuthStore = defineStore('auth', () => {
  const hydrated = ref(false)
  const access = ref<string | null>(null)
  const refresh = ref<string | null>(null)
  const user = ref<User | null>(null)

  const isAuthenticated = computed((): boolean => Boolean(access.value && user.value))
  const role = computed((): UserRole | null => user.value?.role ?? null)
  const canManageCatalogue = computed((): boolean =>
    ['manager', 'admin'].includes(user.value?.role ?? ''),
  )
  const canSeeAllBookings = computed((): boolean =>
    ['cashier', 'manager', 'admin'].includes(user.value?.role ?? ''),
  )
  const isAdmin = computed((): boolean => user.value?.role === 'admin')

  function hydrate(): void {
    if (hydrated.value) return
    const session = readSession()
    if (session?.access && session?.refresh && session?.user) {
      access.value = session.access
      refresh.value = session.refresh
      user.value = session.user
    }
    hydrated.value = true
  }

  function setSession(session: AuthSession): void {
    access.value = session.access
    refresh.value = session.refresh
    user.value = session.user
    writeSession(session)
  }

  function logout(): void {
    access.value = null
    refresh.value = null
    user.value = null
    writeSession(null)
  }

  async function login(payload: LoginPayload): Promise<AuthSession> {
    const session = await authApi.login(payload)
    setSession(session)
    return session
  }

  async function register(payload: RegisterPayload): Promise<AuthSession> {
    const session = await authApi.register(payload)
    setSession(session)
    return session
  }

  async function refreshAccess(): Promise<string> {
    if (!refresh.value) throw new Error('Нет refresh-токена.')
    const data = await authApi.refresh(refresh.value)
    if (!data.access) throw new Error('Не удалось обновить токен.')
    access.value = data.access
    writeSession({
      access: access.value,
      refresh: refresh.value,
      user: user.value!,
    })
    return data.access
  }

  async function fetchMe(): Promise<User> {
    const currentUser = await authApi.fetchMe()
    user.value = currentUser
    writeSession({
      access: access.value!,
      refresh: refresh.value!,
      user: currentUser,
    })
    return currentUser
  }

  async function updateMe(payload: ProfilePayload): Promise<User> {
    const currentUser = await authApi.updateMe(payload)
    user.value = currentUser
    writeSession({
      access: access.value!,
      refresh: refresh.value!,
      user: currentUser,
    })
    return currentUser
  }

  return {
    hydrated,
    access,
    refresh,
    user,
    isAuthenticated,
    role,
    canManageCatalogue,
    canSeeAllBookings,
    isAdmin,
    hydrate,
    setSession,
    logout,
    login,
    register,
    refreshAccess,
    fetchMe,
    updateMe,
  }
})
