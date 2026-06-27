import { ref } from 'vue'
import { defineStore } from 'pinia'

import { usePaginatedList } from '@/shared/model/use-paginated-list'

import { sessionApi } from '../api/session-api'
import type { Session, SessionPayload } from '../types'

export const useSessionStore = defineStore('session', () => {
  const list = usePaginatedList<Session>('-starts_at')
  const allSessions = ref<Session[]>([])
  const optionsLoading = ref(false)

  async function fetchList(): Promise<void> {
    list.loading.value = true
    try {
      const data = await sessionApi.fetchList(list.query)
      list.applyPage(data)
    } finally {
      list.loading.value = false
    }
  }

  async function fetchAllSessions(): Promise<Session[]> {
    if (allSessions.value.length > 0) return allSessions.value
    optionsLoading.value = true
    try {
      allSessions.value = await sessionApi.fetchAll()
      return allSessions.value
    } finally {
      optionsLoading.value = false
    }
  }

  async function create(payload: SessionPayload): Promise<void> {
    await sessionApi.create(payload)
  }

  async function update(id: number, payload: SessionPayload): Promise<void> {
    await sessionApi.update(id, payload)
  }

  async function remove(id: number): Promise<void> {
    await sessionApi.remove(id)
  }

  return {
    items: list.items,
    count: list.count,
    next: list.next,
    previous: list.previous,
    loading: list.loading,
    query: list.query,
    pageCount: list.pageCount,
    allSessions,
    optionsLoading,
    fetchList,
    fetchAllSessions,
    create,
    update,
    remove,
    setSearch: list.setSearch,
    setOrdering: list.setOrdering,
    prevPage: list.prevPage,
    nextPage: list.nextPage,
  }
})
