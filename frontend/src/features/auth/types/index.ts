import type { User, UserRole } from '@/shared/types/user'

export interface AuthSession {
  access: string
  refresh: string
  user: User
}

export interface LoginPayload {
  username: string
  password: string
}

export interface RegisterPayload {
  username: string
  email: string
  first_name: string
  last_name: string
  phone: string
  password: string
  password2: string
}

export interface ProfilePayload {
  first_name: string
  last_name: string
  email: string
  phone: string
}

export interface AdminUserUpdatePayload {
  email: string
  first_name: string
  last_name: string
  phone: string
  role: UserRole
  is_active: boolean
}
