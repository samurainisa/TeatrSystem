export interface Play {
  id: number
  title: string
  genre: string
  age_rating: string
  duration_minutes: number
  description: string
}

export interface PlayPayload {
  title: string
  genre: string
  age_rating: string
  duration_minutes: number
  description: string
}
