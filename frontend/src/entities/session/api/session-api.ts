import { http } from '@/shared/api/http-client'
import { fetchAllPages } from '@/shared/api/pagination'
import type { ListQuery, PaginatedResponse } from '@/shared/types/pagination'

import { sessionRoutes } from './routes'
import type { Session, SessionPayload } from '../types'

class SessionApi {
  fetchList(query: ListQuery): Promise<PaginatedResponse<Session>> {
    return http
      .get<PaginatedResponse<Session>>(sessionRoutes.list(), {
        params: {
          search: query.search || undefined,
          ordering: query.ordering || undefined,
          page: query.page,
        },
      })
      .then((response) => response.data)
  }

  fetchAll(ordering = '-starts_at'): Promise<Session[]> {
    return fetchAllPages<Session>(sessionRoutes.list(), { ordering })
  }

  create(payload: SessionPayload): Promise<Session> {
    return http.post<Session>(sessionRoutes.list(), payload).then((response) => response.data)
  }

  update(id: number, payload: SessionPayload): Promise<Session> {
    return http.patch<Session>(sessionRoutes.detail(id), payload).then((response) => response.data)
  }

  remove(id: number): Promise<void> {
    return http.delete(sessionRoutes.detail(id)).then(() => undefined)
  }
}

export const sessionApi = new SessionApi()
