import { defineStore } from 'pinia'

import { usePaginatedList } from '@/shared/model/use-paginated-list'

import { bookingApi } from '../api/booking-api'
import type { Booking, BookingCreatePayload, BookingUpdatePayload } from '../types'

export const useBookingStore = defineStore('booking', () => {
  const list = usePaginatedList<Booking>('-created_at')

  async function fetchList(): Promise<void> {
    list.loading.value = true
    try {
      const data = await bookingApi.fetchList(list.query)
      list.applyPage(data)
    } finally {
      list.loading.value = false
    }
  }

  async function create(payload: BookingCreatePayload): Promise<void> {
    await bookingApi.create(payload)
  }

  async function update(id: number, payload: BookingUpdatePayload): Promise<void> {
    await bookingApi.update(id, payload)
  }

  async function confirm(id: number): Promise<void> {
    await bookingApi.confirm(id)
  }

  async function cancel(id: number): Promise<void> {
    await bookingApi.cancel(id)
  }

  async function remove(id: number): Promise<void> {
    await bookingApi.remove(id)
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
    create,
    update,
    confirm,
    cancel,
    remove,
    setSearch: list.setSearch,
    setOrdering: list.setOrdering,
    prevPage: list.prevPage,
    nextPage: list.nextPage,
  }
})
