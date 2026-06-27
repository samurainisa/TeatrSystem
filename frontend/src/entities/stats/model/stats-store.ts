import { ref } from 'vue'
import { defineStore } from 'pinia'

import { statsApi } from '../api/stats-api'
import type { Stats } from '../types'

export const useStatsStore = defineStore('stats', () => {
  const data = ref<Stats | null>(null)
  const loading = ref(false)

  async function fetchSummary(): Promise<void> {
    loading.value = true
    try {
      data.value = await statsApi.fetchSummary()
    } finally {
      loading.value = false
    }
  }

  return {
    data,
    loading,
    fetchSummary,
  }
})
