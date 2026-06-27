import type { BookingStatus } from '@/entities/booking/types'

export interface Stats {
  users_total: number
  plays_total: number
  halls_total: number
  sessions_total: number
  bookings_total: number
  bookings_by_status: Record<BookingStatus, number>
  avg_booking_confirmation_wait_seconds: number | null
}
