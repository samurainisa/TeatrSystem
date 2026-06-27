export type UserRole = 'spectator' | 'cashier' | 'manager' | 'admin'

export interface User {
  id: number
  username: string
  email: string
  first_name: string
  last_name: string
  phone: string
  role: UserRole
  is_active?: boolean
  date_joined?: string
}
