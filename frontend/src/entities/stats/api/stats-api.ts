import { http } from '@/shared/api/http-client'

import { statsRoutes } from './routes'
import type { Stats } from '../types'

class StatsApi {
  fetchSummary(): Promise<Stats> {
    return http.get<Stats>(statsRoutes.summary()).then((response) => response.data)
  }
}

export const statsApi = new StatsApi()
