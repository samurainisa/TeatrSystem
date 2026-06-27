import { defineStore } from 'pinia'

import { usePaginatedList } from '@/shared/model/use-paginated-list'

import { hallApi } from '../api/hall-api'
import type { Hall, HallPayload } from '../types'

export const useHallStore = defineStore('hall', () => {
  const list = usePaginatedList<Hall>('name')

  async function fetchList(): Promise<void> {
    list.loading.value = true
    try {
      const data = await hallApi.fetchList(list.query)
      list.applyPage(data)
    } finally {
      list.loading.value = false
    }
  }

  async function fetchAll(): Promise<Hall[]> {
    return hallApi.fetchAll()
  }

  async function create(payload: HallPayload): Promise<void> {
    await hallApi.create(payload)
  }

  async function update(id: number, payload: HallPayload): Promise<void> {
    await hallApi.update(id, payload)
  }

  async function remove(id: number): Promise<void> {
    await hallApi.remove(id)
  }

  return {
    items: list.items,
    count: list.count,
    next: list.next,
    previous: list.previous,
    loading: list.loading,
    query: list.query,
    pageCount: list.pageCount,
    fetchList,
    fetchAll,
    create,
    update,
    remove,
    setSearch: list.setSearch,
    setOrdering: list.setOrdering,
    prevPage: list.prevPage,
    nextPage: list.nextPage,
  }
})
