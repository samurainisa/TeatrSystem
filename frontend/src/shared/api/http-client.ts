import axios, { type AxiosInstance, type InternalAxiosRequestConfig } from 'axios'

import { API_BASE_URL } from '@/shared/config/env'

type RefreshWaiter = (error: unknown, accessToken: string | null) => void

interface HttpInterceptorDeps {
  getAccessToken: () => string | null
  getRefreshToken: () => string | null
  refreshAccess: () => Promise<string>
  onSessionExpired: () => void
  onServerError: () => void
}

class HttpClient {
  private static instance: HttpClient | null = null

  private readonly client: AxiosInstance
  private interceptorsConfigured = false

  private constructor() {
    this.client = axios.create({
      baseURL: API_BASE_URL,
      timeout: 15000,
    })
  }

  static getInstance(): HttpClient {
    if (!HttpClient.instance) {
      HttpClient.instance = new HttpClient()
    }
    return HttpClient.instance
  }

  get axios(): AxiosInstance {
    return this.client
  }

  setupInterceptors(deps: HttpInterceptorDeps): void {
    if (this.interceptorsConfigured) return
    this.interceptorsConfigured = true

    this.client.interceptors.request.use((config) => {
      const access = deps.getAccessToken()
      if (access) {
        config.headers = config.headers ?? {}
        config.headers.Authorization = `Bearer ${access}`
      }
      return config
    })

    let isRefreshing = false
    let refreshWaiters: RefreshWaiter[] = []

    const notifyWaiters = (error: unknown, accessToken: string | null) => {
      const queue = refreshWaiters
      refreshWaiters = []
      queue.forEach((waiter) => waiter(error, accessToken))
    }

    this.client.interceptors.response.use(
      (response) => response,
      async (error: unknown) => {
        if (!axios.isAxiosError(error)) throw error

        const status = error.response?.status
        const original = (error.config ?? {}) as InternalAxiosRequestConfig & { _retry?: boolean }

        if (status === 401 && !original._retry && deps.getRefreshToken()) {
          if (isRefreshing) {
            return new Promise((resolve, reject) => {
              refreshWaiters.push((refreshError, accessToken) => {
                if (refreshError) {
                  reject(refreshError)
                  return
                }
                original.headers = original.headers ?? {}
                original.headers.Authorization = `Bearer ${accessToken}`
                resolve(this.client(original))
              })
            })
          }

          original._retry = true
          isRefreshing = true

          try {
            const accessToken = await deps.refreshAccess()
            isRefreshing = false
            notifyWaiters(null, accessToken)
            original.headers = original.headers ?? {}
            original.headers.Authorization = `Bearer ${accessToken}`
            return this.client(original)
          } catch (refreshError) {
            isRefreshing = false
            notifyWaiters(refreshError, null)
            deps.onSessionExpired()
            throw refreshError
          }
        }

        if (status !== undefined && status >= 500) {
          deps.onServerError()
        }

        throw error
      },
    )
  }
}

export const httpClient = HttpClient.getInstance()
export const http = httpClient.axios
