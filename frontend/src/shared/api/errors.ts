import type { AxiosError } from 'axios'

type ApiErrorData = string | { detail?: string; [key: string]: unknown }

export function getApiErrorMessage(error: unknown): string {
  const fallback = 'Не удалось выполнить запрос. Попробуйте ещё раз.'

  if (!error) return fallback
  if (typeof error === 'string') return error

  const axiosError = error as AxiosError<ApiErrorData>
  const data = axiosError.response?.data
  if (!data) return fallback

  if (typeof data === 'string') return data
  if (typeof data.detail === 'string') return data.detail

  const firstField = Object.keys(data)[0]
  if (!firstField) return fallback

  const value = data[firstField]
  if (Array.isArray(value)) return value.join(' ')
  if (typeof value === 'string') return value

  return fallback
}
