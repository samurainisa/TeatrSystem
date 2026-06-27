import type { AxiosResponse } from 'axios'

import { http } from '@/shared/api/http-client'
import type { PaginatedResponse } from '@/shared/types/pagination'

export async function fetchAllPages<T>(
  path: string,
  params?: Record<string, string | number | boolean | undefined>,
): Promise<T[]> {
  let url: string | null = path
  let first = true
  const results: T[] = []

  while (url) {
    const response: AxiosResponse<PaginatedResponse<T>> = await http.get<PaginatedResponse<T>>(
      url,
      first ? { params } : undefined,
    )
    results.push(...(response.data.results ?? []))
    url = response.data.next
    first = false
  }

  return results
}
