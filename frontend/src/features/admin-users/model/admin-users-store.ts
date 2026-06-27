import { defineStore } from 'pinia'

import { usePaginatedList } from '@/shared/model/use-paginated-list'
import type { User } from '@/shared/types/user'

import type { AdminUserUpdatePayload } from '@/features/auth/types'

import { adminUsersApi } from '../api/admin-users-api'

export const useAdminUsersStore = defineStore('admin-users', () => {
  const list = usePaginatedList<User>('id')

  async function fetchList(): Promise<void> {
    list.loading.value = true
    try {
      const data = await adminUsersApi.fetchList(list.query)
      list.applyPage(data)
    } finally {
      list.loading.value = false
    }
  }

  async function update(id: number, payload: AdminUserUpdatePayload): Promise<void> {
    await adminUsersApi.update(id, payload)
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
    update,
    setSearch: list.setSearch,
    setOrdering: list.setOrdering,
    prevPage: list.prevPage,
    nextPage: list.nextPage,
  }
})
