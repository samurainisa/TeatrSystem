import { http } from '@/shared/api/http-client'
import { fetchAllPages } from '@/shared/api/pagination'
import type { ListQuery, PaginatedResponse } from '@/shared/types/pagination'

import { playRoutes } from './routes'
import type { Play, PlayPayload } from '../types'

class PlayApi {
  fetchList(query: ListQuery): Promise<PaginatedResponse<Play>> {
    return http
      .get<PaginatedResponse<Play>>(playRoutes.list(), {
        params: {
          search: query.search || undefined,
          ordering: query.ordering || undefined,
          page: query.page,
        },
      })
      .then((response) => response.data)
  }

  fetchAll(ordering = 'title'): Promise<Play[]> {
    return fetchAllPages<Play>(playRoutes.list(), { ordering })
  }

  create(payload: PlayPayload): Promise<Play> {
    return http.post<Play>(playRoutes.list(), payload).then((response) => response.data)
  }

  update(id: number, payload: PlayPayload): Promise<Play> {
    return http.patch<Play>(playRoutes.detail(id), payload).then((response) => response.data)
  }

  remove(id: number): Promise<void> {
    return http.delete(playRoutes.detail(id)).then(() => undefined)
  }
}

export const playApi = new PlayApi()
