import { defineStore } from 'pinia'

import { usePaginatedList } from '@/shared/model/use-paginated-list'

import { playApi } from '../api/play-api'
import type { Play, PlayPayload } from '../types'

export const usePlayStore = defineStore('play', () => {
  const list = usePaginatedList<Play>('title')

  async function fetchList(): Promise<void> {
    list.loading.value = true
    try {
      const data = await playApi.fetchList(list.query)
      list.applyPage(data)
    } finally {
      list.loading.value = false
    }
  }

  async function fetchAll(): Promise<Play[]> {
    return playApi.fetchAll()
  }

  async function create(payload: PlayPayload): Promise<void> {
    await playApi.create(payload)
  }

  async function update(id: number, payload: PlayPayload): Promise<void> {
    await playApi.update(id, payload)
  }

  async function remove(id: number): Promise<void> {
    await playApi.remove(id)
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
