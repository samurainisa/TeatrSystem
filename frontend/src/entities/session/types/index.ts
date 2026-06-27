import type { Hall } from '@/entities/hall/types'
import type { Play } from '@/entities/play/types'

export interface Session {
  id: number
  play: Play
  hall: Hall
  starts_at: string
  price: string | number
  is_active: boolean
  reserved_seats: number
  available_seats: number
}

export interface SessionPayload {
  play_id: number | string
  hall_id: number | string
  starts_at: string
  price: number
  is_active: boolean
}

export interface SessionFormState {
  play_id: number | string
  hall_id: number | string
  starts_at_local: string
  price: number
  is_active: boolean
}

export interface BookingFormState {
  session_id: number | null
  quantity: number
}
