import { http } from '@/shared/api/http-client'
import { fetchAllPages } from '@/shared/api/pagination'
import type { ListQuery, PaginatedResponse } from '@/shared/types/pagination'

import { hallRoutes } from './routes'
import type { Hall, HallPayload } from '../types'

class HallApi {
  fetchList(query: ListQuery): Promise<PaginatedResponse<Hall>> {
    return http
      .get<PaginatedResponse<Hall>>(hallRoutes.list(), {
        params: {
          search: query.search || undefined,
          ordering: query.ordering || undefined,
          page: query.page,
        },
      })
      .then((response) => response.data)
  }

  fetchAll(ordering = 'name'): Promise<Hall[]> {
    return fetchAllPages<Hall>(hallRoutes.list(), { ordering })
  }

  create(payload: HallPayload): Promise<Hall> {
    return http.post<Hall>(hallRoutes.list(), payload).then((response) => response.data)
  }

  update(id: number, payload: HallPayload): Promise<Hall> {
    return http.patch<Hall>(hallRoutes.detail(id), payload).then((response) => response.data)
  }

  remove(id: number): Promise<void> {
    return http.delete(hallRoutes.detail(id)).then(() => undefined)
  }
}

export const hallApi = new HallApi()
