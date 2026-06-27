import { http } from '@/shared/api/http-client'
import type { ListQuery, PaginatedResponse } from '@/shared/types/pagination'

import { bookingRoutes } from './routes'
import type { Booking, BookingCreatePayload, BookingUpdatePayload } from '../types'

class BookingApi {
  fetchList(query: ListQuery): Promise<PaginatedResponse<Booking>> {
    return http
      .get<PaginatedResponse<Booking>>(bookingRoutes.list(), {
        params: {
          search: query.search || undefined,
          ordering: query.ordering || undefined,
          page: query.page,
        },
      })
      .then((response) => response.data)
  }

  create(payload: BookingCreatePayload): Promise<Booking> {
    return http.post<Booking>(bookingRoutes.list(), payload).then((response) => response.data)
  }

  update(id: number, payload: BookingUpdatePayload): Promise<Booking> {
    return http.patch<Booking>(bookingRoutes.detail(id), payload).then((response) => response.data)
  }

  confirm(id: number): Promise<Booking> {
    return http.post<Booking>(bookingRoutes.confirm(id)).then((response) => response.data)
  }

  cancel(id: number): Promise<Booking> {
    return http.post<Booking>(bookingRoutes.cancel(id)).then((response) => response.data)
  }

  remove(id: number): Promise<void> {
    return http.delete(bookingRoutes.detail(id)).then(() => undefined)
  }
}

export const bookingApi = new BookingApi()
