<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { storeToRefs } from 'pinia'

import type { BookingStatus } from '@/entities/booking/types'
import { useStatsStore } from '@/entities/stats/model/stats-store'
import { getApiErrorMessage } from '@/shared/api/errors'
import { formatDurationSeconds } from '@/shared/lib/format'
import { useToastsStore } from '@/shared/stores/toasts-store'

const toasts = useToastsStore()
const statsStore = useStatsStore()
const { data: stats, loading } = storeToRefs(statsStore)

const statusRows = computed(() => {
  const map = stats.value?.bookings_by_status ?? ({} as Record<BookingStatus, number>)
  const rows = [
    { key: 'pending' as const, label: 'Ожидает', value: map.pending || 0, cls: 'warn' },
    { key: 'confirmed' as const, label: 'Подтверждено', value: map.confirmed || 0, cls: 'ok' },
    { key: 'cancelled' as const, label: 'Отменено', value: map.cancelled || 0, cls: 'danger' },
  ]
  const max = Math.max(1, ...rows.map((row) => row.value))
  return rows.map((row) => ({ ...row, percent: Math.round((row.value / max) * 100) }))
})

async function load() {
  try {
    await statsStore.fetchSummary()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="head row">
      <div>
        <h1>Статистика</h1>
        <div class="muted">Сводка по системе</div>
      </div>
      <div class="spacer" />
      <button class="btn-ghost" type="button" :disabled="loading" @click="load">
        {{ loading ? 'Обновляем…' : 'Обновить' }}
      </button>
    </div>

    <div v-if="stats" class="grid">
      <div class="card stat">
        <div class="k">Пользователи</div>
        <div class="v">{{ stats.users_total }}</div>
      </div>
      <div class="card stat">
        <div class="k">Спектакли</div>
        <div class="v">{{ stats.plays_total }}</div>
      </div>
      <div class="card stat">
        <div class="k">Залы</div>
        <div class="v">{{ stats.halls_total }}</div>
      </div>
      <div class="card stat">
        <div class="k">Сеансы</div>
        <div class="v">{{ stats.sessions_total }}</div>
      </div>
      <div class="card stat">
        <div class="k">Бронирования</div>
        <div class="v">{{ stats.bookings_total }}</div>
      </div>
      <div class="card stat">
        <div class="k">Среднее ожидание подтверждения</div>
        <div class="v small">{{ formatDurationSeconds(stats.avg_booking_confirmation_wait_seconds) }}</div>
      </div>
    </div>

    <div class="card box">
      <h2>Бронирования по статусам</h2>
      <div v-if="!stats" class="muted">Нет данных.</div>
      <div v-else class="bars">
        <div v-for="row in statusRows" :key="row.key" class="bar-row">
          <div class="label">
            <span :class="['badge', row.cls]">{{ row.label }}</span>
            <span class="muted">— {{ row.value }}</span>
          </div>
          <div class="bar">
            <div class="fill" :style="{ width: row.percent + '%' }" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  display: grid;
  gap: 14px;
}

.head h1 {
  margin: 0 0 4px;
}

.grid {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

@media (max-width: 900px) {
  .grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 600px) {
  .grid {
    grid-template-columns: 1fr;
  }
}

.stat {
  padding: 14px;
}

.k {
  font-weight: 850;
  color: var(--muted);
}

.v {
  font-weight: 950;
  font-size: 1.6rem;
  margin-top: 6px;
}

.v.small {
  font-size: 1.2rem;
}

.box {
  padding: 16px;
}

h2 {
  margin: 0 0 12px;
  font-size: 1.05rem;
}

.bars {
  display: grid;
  gap: 10px;
}

.bar-row {
  display: grid;
  gap: 8px;
}

.bar {
  height: 12px;
  border-radius: 999px;
  border: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.6);
  overflow: hidden;
}

.fill {
  height: 100%;
  background: linear-gradient(90deg, rgba(126, 143, 166, 0.55) 0%, rgba(184, 156, 138, 0.45) 100%);
}

.label {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>
