import { computed, reactive, ref, type ComputedRef, type Ref } from 'vue'

import { PAGE_SIZE } from '@/shared/config/env'
import type { ListQuery, PaginatedResponse } from '@/shared/types/pagination'

export interface PaginatedListState<T> {
  items: Ref<T[]>
  count: Ref<number>
  next: Ref<string | null>
  previous: Ref<string | null>
  loading: Ref<boolean>
  query: ListQuery
  pageCount: ComputedRef<number>
  applyPage: (data: PaginatedResponse<T>) => void
  setSearch: (search: string) => void
  setOrdering: (ordering: string) => void
  prevPage: () => void
  nextPage: () => void
}

export function usePaginatedList<T>(defaultOrdering: string): PaginatedListState<T> {
  const items = ref<T[]>([]) as Ref<T[]>
  const count = ref(0)
  const next = ref<string | null>(null)
  const previous = ref<string | null>(null)
  const loading = ref(false)
  const query = reactive<ListQuery>({
    search: '',
    ordering: defaultOrdering,
    page: 1,
  })

  const pageCount = computed(() => Math.max(1, Math.ceil(count.value / PAGE_SIZE)))

  function applyPage(data: PaginatedResponse<T>): void {
    items.value = data.results
    count.value = data.count
    next.value = data.next
    previous.value = data.previous
  }

  function setSearch(search: string): void {
    query.search = search
    query.page = 1
  }

  function setOrdering(ordering: string): void {
    query.ordering = ordering
    query.page = 1
  }

  function prevPage(): void {
    if (!previous.value) return
    query.page = Math.max(1, query.page - 1)
  }

  function nextPage(): void {
    if (!next.value) return
    query.page = Math.min(pageCount.value, query.page + 1)
  }

  return {
    items,
    count,
    next,
    previous,
    loading,
    query,
    pageCount,
    applyPage,
    setSearch,
    setOrdering,
    prevPage,
    nextPage,
  }
}
