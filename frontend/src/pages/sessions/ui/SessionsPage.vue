<script setup lang="ts">
import { reactive, ref } from 'vue'
import { storeToRefs } from 'pinia'

import { useBookingStore } from '@/entities/booking/model/booking-store'
import type { Hall } from '@/entities/hall/types'
import { useHallStore } from '@/entities/hall/model/hall-store'
import type { Play } from '@/entities/play/types'
import { usePlayStore } from '@/entities/play/model/play-store'
import type { Session, SessionFormState, SessionPayload, BookingFormState } from '@/entities/session/types'
import { useSessionStore } from '@/entities/session/model/session-store'
import { useAuthStore } from '@/features/auth/model/auth-store'
import { getApiErrorMessage } from '@/shared/api/errors'
import { fromLocalInputValue, toLocalInputValue } from '@/shared/lib/datetime'
import { getSelectValue } from '@/shared/lib/dom'
import { formatDateTime, formatMoney } from '@/shared/lib/format'
import { useToastsStore } from '@/shared/stores/toasts-store'
import UiModal from '@/shared/ui/UiModal/UiModal.vue'

const auth = useAuthStore()
const toasts = useToastsStore()
const sessionStore = useSessionStore()
const playStore = usePlayStore()
const hallStore = useHallStore()
const bookingStore = useBookingStore()

const { items, count, next, previous, loading, query, pageCount } = storeToRefs(sessionStore)

const sessionModalOpen = ref(false)
const sessionModalMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)
const sessionForm = reactive<SessionFormState>({
  play_id: '',
  hall_id: '',
  starts_at_local: '',
  price: 0,
  is_active: true,
})

const bookingModalOpen = ref(false)
const bookingForm = reactive<BookingFormState>({
  session_id: null,
  quantity: 1,
})

const plays = ref<Play[]>([])
const halls = ref<Hall[]>([])
const optionsLoading = ref(false)

function resetSessionForm() {
  sessionForm.play_id = ''
  sessionForm.hall_id = ''
  sessionForm.starts_at_local = ''
  sessionForm.price = 0
  sessionForm.is_active = true
  currentId.value = null
}

async function load() {
  try {
    await sessionStore.fetchList()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function ensureOptions() {
  if (plays.value.length > 0 && halls.value.length > 0) return
  optionsLoading.value = true
  try {
    const [playsAll, hallsAll] = await Promise.all([playStore.fetchAll(), hallStore.fetchAll()])
    plays.value = playsAll
    halls.value = hallsAll
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  } finally {
    optionsLoading.value = false
  }
}

async function openCreate() {
  resetSessionForm()
  sessionModalMode.value = 'create'
  await ensureOptions()
  sessionModalOpen.value = true
}

async function openEdit(session: Session) {
  sessionModalMode.value = 'edit'
  currentId.value = session.id
  sessionForm.play_id = session.play?.id || ''
  sessionForm.hall_id = session.hall?.id || ''
  sessionForm.starts_at_local = toLocalInputValue(session.starts_at)
  sessionForm.price = Number(session.price || 0)
  sessionForm.is_active = Boolean(session.is_active)
  await ensureOptions()
  sessionModalOpen.value = true
}

async function saveSession() {
  const startsAt = fromLocalInputValue(sessionForm.starts_at_local)
  if (!startsAt) {
    toasts.error('Некорректная дата/время.')
    return
  }

  const payload: SessionPayload = {
    play_id: sessionForm.play_id,
    hall_id: sessionForm.hall_id,
    starts_at: startsAt,
    price: sessionForm.price,
    is_active: sessionForm.is_active,
  }

  try {
    if (sessionModalMode.value === 'create') {
      await sessionStore.create(payload)
      toasts.success('Сеанс добавлен.')
    } else if (currentId.value !== null) {
      await sessionStore.update(currentId.value, payload)
      toasts.success('Сеанс обновлён.')
    }
    sessionModalOpen.value = false
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function removeSession(session: Session) {
  const label = `${session.play?.title || 'сеанс'} — ${formatDateTime(session.starts_at)}`
  if (!window.confirm(`Удалить «${label}»?`)) return
  try {
    await sessionStore.remove(session.id)
    toasts.success('Сеанс удалён.')
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

function openBooking(session: Session) {
  bookingForm.session_id = session.id
  bookingForm.quantity = 1
  bookingModalOpen.value = true
}

async function createBooking() {
  if (bookingForm.session_id === null) return
  try {
    await bookingStore.create({
      session_id: bookingForm.session_id,
      quantity: bookingForm.quantity,
    })
    bookingModalOpen.value = false
    toasts.success('Бронирование создано.')
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function search() {
  sessionStore.setSearch(query.value.search)
  await load()
}

async function setOrdering(value: string) {
  sessionStore.setOrdering(value)
  await load()
}

async function prevPage() {
  sessionStore.prevPage()
  await load()
}

async function nextPage() {
  sessionStore.nextPage()
  await load()
}

function canBook(session: Session) {
  const startsAt = new Date(session.starts_at)
  const inFuture = !Number.isNaN(startsAt.getTime()) && startsAt.getTime() > Date.now()
  return Boolean(session.is_active) && inFuture && Number(session.available_seats || 0) > 0
}

load()
</script>

<template>
  <div class="page">
    <div class="head row">
      <div>
        <h1>Сеансы</h1>
        <div class="muted">Расписание сеансов (поиск, сортировка, CRUD) + бронирование</div>
      </div>
      <div class="spacer" />
      <button v-if="auth.canManageCatalogue" class="btn-primary" type="button" @click="openCreate">Добавить</button>
    </div>

    <div class="card box">
      <div class="row filters">
        <input v-model="query.search" placeholder="Поиск (спектакль/зал)…" @keydown.enter="search" />
        <button class="btn-ghost" type="button" @click="search">Найти</button>

        <div class="spacer" />

        <select :value="query.ordering" @change="setOrdering(getSelectValue($event))">
          <option value="-starts_at">Дата (сначала новые)</option>
          <option value="starts_at">Дата (сначала ранние)</option>
          <option value="price">Цена ↑</option>
          <option value="-price">Цена ↓</option>
          <option value="created_at">Создан ↑</option>
          <option value="-created_at">Создан ↓</option>
        </select>
      </div>

      <div class="muted meta">Всего: {{ count }}</div>

      <table class="table">
        <thead>
          <tr>
            <th style="width: 56px">ID</th>
            <th>Спектакль</th>
            <th style="width: 170px">Зал</th>
            <th style="width: 180px">Дата/время</th>
            <th style="width: 120px">Цена</th>
            <th style="width: 160px">Места</th>
            <th style="width: 220px">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="items.length === 0">
            <td colspan="7" class="muted">Нет записей.</td>
          </tr>
          <tr v-for="session in items" :key="session.id">
            <td>{{ session.id }}</td>
            <td>
              <div class="title">{{ session.play?.title }}</div>
              <div class="muted desc">{{ session.play?.genre || '—' }}</div>
            </td>
            <td>{{ session.hall?.name }}</td>
            <td>{{ formatDateTime(session.starts_at) }}</td>
            <td>{{ formatMoney(session.price) }}</td>
            <td>
              <div class="muted">Занято: {{ session.reserved_seats }}</div>
              <div class="muted">Свободно: {{ session.available_seats }}</div>
              <div class="badge" :class="session.is_active ? 'ok' : 'danger'">
                {{ session.is_active ? 'Активно' : 'Неактивно' }}
              </div>
            </td>
            <td>
              <div class="row">
                <button class="btn-primary" type="button" :disabled="!canBook(session)" @click="openBooking(session)">
                  Забронировать
                </button>
                <button v-if="auth.canManageCatalogue" class="btn-ghost" type="button" @click="openEdit(session)">
                  Редактировать
                </button>
                <button v-if="auth.canManageCatalogue" class="btn-danger" type="button" @click="removeSession(session)">
                  Удалить
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>

      <div class="row pager">
        <button type="button" class="btn-ghost" :disabled="!previous || loading" @click="prevPage">Назад</button>
        <div class="muted">Страница {{ query.page }} / {{ pageCount }}</div>
        <button type="button" class="btn-ghost" :disabled="!next || loading" @click="nextPage">Вперёд</button>
      </div>
    </div>

    <UiModal
      :open="sessionModalOpen"
      :title="sessionModalMode === 'create' ? 'Новый сеанс' : 'Редактирование сеанса'"
      @close="sessionModalOpen = false"
    >
      <div v-if="optionsLoading" class="muted">Загружаем справочники…</div>
      <form v-else class="form" @submit.prevent="saveSession">
        <div class="grid">
          <label>
            <div class="label">Спектакль *</div>
            <select v-model="sessionForm.play_id" required>
              <option value="" disabled>Выберите спектакль</option>
              <option v-for="play in plays" :key="play.id" :value="play.id">{{ play.title }}</option>
            </select>
          </label>
          <label>
            <div class="label">Зал *</div>
            <select v-model="sessionForm.hall_id" required>
              <option value="" disabled>Выберите зал</option>
              <option v-for="hall in halls" :key="hall.id" :value="hall.id">
                {{ hall.name }} ({{ hall.seats }} мест)
              </option>
            </select>
          </label>
          <label>
            <div class="label">Дата/время *</div>
            <input v-model="sessionForm.starts_at_local" type="datetime-local" required />
          </label>
          <label>
            <div class="label">Цена *</div>
            <input v-model.number="sessionForm.price" type="number" min="0" step="0.01" required />
          </label>
          <label class="row check">
            <input v-model="sessionForm.is_active" type="checkbox" />
            <span class="label">Активен</span>
          </label>
        </div>

        <div class="row">
          <button class="btn-primary" type="submit">Сохранить</button>
          <button class="btn-ghost" type="button" @click="sessionModalOpen = false">Отмена</button>
        </div>
      </form>
    </UiModal>

    <UiModal :open="bookingModalOpen" title="Бронирование" @close="bookingModalOpen = false">
      <form class="form" @submit.prevent="createBooking">
        <label>
          <div class="label">Кол-во билетов *</div>
          <input v-model.number="bookingForm.quantity" type="number" min="1" required />
        </label>
        <div class="row">
          <button class="btn-primary" type="submit">Подтвердить</button>
          <button class="btn-ghost" type="button" @click="bookingModalOpen = false">Отмена</button>
        </div>
      </form>
    </UiModal>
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

.box {
  padding: 14px;
}

.filters input {
  min-width: 280px;
}

.meta {
  margin: 10px 0 12px;
  font-weight: 650;
}

.pager {
  margin-top: 12px;
  justify-content: center;
}

.title {
  font-weight: 900;
}

.desc {
  font-size: 0.9rem;
  margin-top: 4px;
}

.form {
  display: grid;
  gap: 12px;
}

.grid {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.check {
  align-items: center;
}

@media (max-width: 720px) {
  .grid {
    grid-template-columns: 1fr;
  }
}

.label {
  font-weight: 850;
  margin-bottom: 6px;
}
</style>
