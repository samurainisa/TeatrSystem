export interface PaginatedResponse<T> {
  count: number
  next: string | null
  previous: string | null
  results: T[]
}

export interface ListQuery {
  search: string
  ordering: string
  page: number
}
