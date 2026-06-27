import axios from 'axios'

import { API_BASE_URL } from '@/shared/config/env'
import { http } from '@/shared/api/http-client'
import type { User } from '@/shared/types/user'

import { authRoutes } from './routes'
import type { AuthSession, LoginPayload, ProfilePayload, RegisterPayload } from '../types'

class AuthApi {
  login(payload: LoginPayload): Promise<AuthSession> {
    return http.post<AuthSession>(authRoutes.login(), payload).then((response) => response.data)
  }

  register(payload: RegisterPayload): Promise<AuthSession> {
    return http.post<AuthSession>(authRoutes.register(), payload).then((response) => response.data)
  }

  refresh(refreshToken: string): Promise<{ access: string }> {
    return axios
      .post<{ access: string }>(
        `${API_BASE_URL}${authRoutes.refresh()}`,
        { refresh: refreshToken },
        { timeout: 15000 },
      )
      .then((response) => response.data)
  }

  fetchMe(): Promise<User> {
    return http.get<User>(authRoutes.me()).then((response) => response.data)
  }

  updateMe(payload: ProfilePayload): Promise<User> {
    return http.patch<User>(authRoutes.me(), payload).then((response) => response.data)
  }
}

export const authApi = new AuthApi()
