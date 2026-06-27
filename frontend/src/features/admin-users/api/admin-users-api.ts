import { http } from '@/shared/api/http-client'
import type { ListQuery, PaginatedResponse } from '@/shared/types/pagination'
import type { User } from '@/shared/types/user'

import type { AdminUserUpdatePayload } from '@/features/auth/types'

import { adminUserRoutes } from './routes'

class AdminUsersApi {
  fetchList(query: ListQuery): Promise<PaginatedResponse<User>> {
    return http
      .get<PaginatedResponse<User>>(adminUserRoutes.list(), {
        params: {
          search: query.search || undefined,
          ordering: query.ordering || undefined,
          page: query.page,
        },
      })
      .then((response) => response.data)
  }

  update(id: number, payload: AdminUserUpdatePayload): Promise<User> {
    return http.patch<User>(adminUserRoutes.detail(id), payload).then((response) => response.data)
  }
}

export const adminUsersApi = new AdminUsersApi()
