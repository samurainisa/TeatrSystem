<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { storeToRefs } from 'pinia'

import type { Booking, BookingCreateFormState, BookingEditFormState, BookingStatus } from '@/entities/booking/types'
import { useBookingStore } from '@/entities/booking/model/booking-store'
import { useSessionStore } from '@/entities/session/model/session-store'
import { useAuthStore } from '@/features/auth/model/auth-store'
import { getApiErrorMessage } from '@/shared/api/errors'
import { getSelectValue } from '@/shared/lib/dom'
import { formatDateTime } from '@/shared/lib/format'
import { useToastsStore } from '@/shared/stores/toasts-store'
import UiModal from '@/shared/ui/UiModal/UiModal.vue'

const auth = useAuthStore()
const toasts = useToastsStore()
const bookingStore = useBookingStore()
const sessionStore = useSessionStore()

const { items, count, next, previous, loading, query, pageCount } = storeToRefs(bookingStore)
const { allSessions, optionsLoading } = storeToRefs(sessionStore)

const createModalOpen = ref(false)
const createForm = reactive<BookingCreateFormState>({
  session_id: '',
  quantity: 1,
})

const editModalOpen = ref(false)
const editId = ref<number | null>(null)
const editForm = reactive<BookingEditFormState>({
  quantity: 1,
})

function badgeClass(status: BookingStatus) {
  if (status === 'confirmed') return 'badge ok'
  if (status === 'cancelled') return 'badge danger'
  return 'badge warn'
}

function statusLabel(status: BookingStatus) {
  if (status === 'confirmed') return 'Подтверждено'
  if (status === 'cancelled') return 'Отменено'
  return 'Ожидает'
}

async function load() {
  try {
    await bookingStore.fetchList()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function openCreate() {
  createForm.session_id = ''
  createForm.quantity = 1
  try {
    await sessionStore.fetchAllSessions()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
  createModalOpen.value = true
}

async function create() {
  try {
    await bookingStore.create({
      session_id: createForm.session_id,
      quantity: createForm.quantity,
    })
    toasts.success('Бронирование создано.')
    createModalOpen.value = false
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

function canCancel(booking: Booking) {
  if (booking.status === 'cancelled') return false
  if (auth.canSeeAllBookings) return true
  return booking.user?.id === auth.user?.id
}

function canConfirm(booking: Booking) {
  return (auth.role === 'cashier' || auth.isAdmin) && booking.status === 'pending'
}

function canEdit(booking: Booking) {
  if (booking.status !== 'pending') return false
  return auth.isAdmin || booking.user?.id === auth.user?.id
}

async function confirmBooking(booking: Booking) {
  try {
    await bookingStore.confirm(booking.id)
    toasts.success('Бронирование подтверждено.')
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function cancelBooking(booking: Booking) {
  if (!window.confirm('Отменить бронирование?')) return
  try {
    await bookingStore.cancel(booking.id)
    toasts.success('Бронирование отменено.')
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

function openEdit(booking: Booking) {
  editId.value = booking.id
  editForm.quantity = booking.quantity
  editModalOpen.value = true
}

async function saveEdit() {
  if (editId.value === null) return
  try {
    await bookingStore.update(editId.value, { quantity: editForm.quantity })
    toasts.success('Количество обновлено.')
    editModalOpen.value = false
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function remove(booking: Booking) {
  if (!auth.isAdmin) return
  if (!window.confirm(`Удалить бронирование #${booking.id} из базы?`)) return
  try {
    await bookingStore.remove(booking.id)
    toasts.success('Бронирование удалено.')
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function search() {
  bookingStore.setSearch(query.value.search)
  await load()
}

async function setOrdering(value: string) {
  bookingStore.setOrdering(value)
  await load()
}

async function prevPage() {
  bookingStore.prevPage()
  await load()
}

async function nextPage() {
  bookingStore.nextPage()
  await load()
}

const sessions = computed(() => allSessions.value)

load()
</script>

<template>
  <div class="page">
    <div class="head row">
      <div>
        <h1>Бронирования</h1>
        <div class="muted">
          {{ auth.canSeeAllBookings ? 'Все бронирования' : 'Мои бронирования' }}
        </div>
      </div>
      <div class="spacer" />
      <button class="btn-primary" type="button" @click="openCreate">Создать</button>
    </div>

    <div class="card box">
      <div class="row filters">
        <input v-model="query.search" placeholder="Поиск…" @keydown.enter="search" />
        <button class="btn-ghost" type="button" @click="search">Найти</button>

        <div class="spacer" />

        <select :value="query.ordering" @change="setOrdering(getSelectValue($event))">
          <option value="-created_at">Сначала новые</option>
          <option value="created_at">Сначала старые</option>
          <option value="status">Статус (A→Я)</option>
          <option value="-status">Статус (Я→A)</option>
          <option value="-quantity">Кол-во ↓</option>
          <option value="quantity">Кол-во ↑</option>
        </select>
      </div>

      <div class="muted meta">Всего: {{ count }}</div>

      <table class="table">
        <thead>
          <tr>
            <th style="width: 70px">ID</th>
            <th v-if="auth.canSeeAllBookings">Пользователь</th>
            <th>Сеанс</th>
            <th style="width: 110px">Кол-во</th>
            <th style="width: 170px">Статус</th>
            <th style="width: 190px">Создан</th>
            <th style="width: 320px">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="items.length === 0">
            <td colspan="7" class="muted">Нет записей.</td>
          </tr>
          <tr v-for="booking in items" :key="booking.id">
            <td>#{{ booking.id }}</td>
            <td v-if="auth.canSeeAllBookings">{{ booking.user?.username }}</td>
            <td>
              <div class="title">{{ booking.session?.play?.title }}</div>
              <div class="muted desc">
                {{ booking.session?.hall?.name }} · {{ formatDateTime(booking.session?.starts_at) }}
              </div>
            </td>
            <td>{{ booking.quantity }}</td>
            <td>
              <span :class="badgeClass(booking.status)">{{ statusLabel(booking.status) }}</span>
            </td>
            <td>{{ formatDateTime(booking.created_at) }}</td>
            <td>
              <div class="row">
                <button v-if="canConfirm(booking)" class="btn-primary" type="button" @click="confirmBooking(booking)">
                  Подтвердить
                </button>
                <button v-if="canCancel(booking)" class="btn-ghost" type="button" @click="cancelBooking(booking)">
                  Отменить
                </button>
                <button v-if="canEdit(booking)" class="btn-ghost" type="button" @click="openEdit(booking)">
                  Изменить кол-во
                </button>
                <button v-if="auth.isAdmin" class="btn-danger" type="button" @click="remove(booking)">Удалить</button>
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

    <UiModal :open="createModalOpen" title="Новое бронирование" @close="createModalOpen = false">
      <div v-if="optionsLoading" class="muted">Загружаем сеансы…</div>
      <form v-else class="form" @submit.prevent="create">
        <label>
          <div class="label">Сеанс *</div>
          <select v-model="createForm.session_id" required>
            <option value="" disabled>Выберите сеанс</option>
            <option v-for="session in sessions" :key="session.id" :value="session.id">
              #{{ session.id }} — {{ session.play?.title }} · {{ session.hall?.name }} ·
              {{ formatDateTime(session.starts_at) }} (свободно {{ session.available_seats }})
            </option>
          </select>
        </label>
        <label>
          <div class="label">Кол-во билетов *</div>
          <input v-model.number="createForm.quantity" type="number" min="1" required />
        </label>
        <div class="row">
          <button class="btn-primary" type="submit">Создать</button>
          <button class="btn-ghost" type="button" @click="createModalOpen = false">Отмена</button>
        </div>
      </form>
    </UiModal>

    <UiModal :open="editModalOpen" title="Изменить количество" @close="editModalOpen = false">
      <form class="form" @submit.prevent="saveEdit">
        <label>
          <div class="label">Кол-во билетов *</div>
          <input v-model.number="editForm.quantity" type="number" min="1" required />
        </label>
        <div class="row">
          <button class="btn-primary" type="submit">Сохранить</button>
          <button class="btn-ghost" type="button" @click="editModalOpen = false">Отмена</button>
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
  min-width: 260px;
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

.label {
  font-weight: 850;
  margin-bottom: 6px;
}
</style>
