import type { Session } from '@/entities/session/types'
import type { User } from '@/shared/types/user'

export type BookingStatus = 'pending' | 'confirmed' | 'cancelled'

export interface Booking {
  id: number
  user: User
  session: Session
  quantity: number
  status: BookingStatus
  created_at: string
}

export interface BookingCreatePayload {
  session_id: number | string
  quantity: number
}

export interface BookingUpdatePayload {
  quantity: number
}

export interface BookingCreateFormState {
  session_id: number | string
  quantity: number
}

export interface BookingEditFormState {
  quantity: number
}
