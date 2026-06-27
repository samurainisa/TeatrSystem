<script setup lang="ts">
import { reactive, ref } from 'vue'
import { storeToRefs } from 'pinia'

import type { Hall, HallPayload } from '@/entities/hall/types'
import { useHallStore } from '@/entities/hall/model/hall-store'
import { useAuthStore } from '@/features/auth/model/auth-store'
import { getApiErrorMessage } from '@/shared/api/errors'
import { getSelectValue } from '@/shared/lib/dom'
import { useToastsStore } from '@/shared/stores/toasts-store'
import UiModal from '@/shared/ui/UiModal/UiModal.vue'

const auth = useAuthStore()
const toasts = useToastsStore()
const hallStore = useHallStore()
const { items, count, next, previous, loading, query, pageCount } = storeToRefs(hallStore)

const modalOpen = ref(false)
const modalMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)
const form = reactive<HallPayload>({
  name: '',
  seats: 100,
  description: '',
})

function resetForm() {
  form.name = ''
  form.seats = 100
  form.description = ''
  currentId.value = null
}

async function load() {
  try {
    await hallStore.fetchList()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

function openCreate() {
  resetForm()
  modalMode.value = 'create'
  modalOpen.value = true
}

function openEdit(hall: Hall) {
  modalMode.value = 'edit'
  currentId.value = hall.id
  form.name = hall.name || ''
  form.seats = hall.seats || 1
  form.description = hall.description || ''
  modalOpen.value = true
}

async function save() {
  try {
    if (modalMode.value === 'create') {
      await hallStore.create({ ...form })
      toasts.success('Зал добавлен.')
    } else if (currentId.value !== null) {
      await hallStore.update(currentId.value, { ...form })
      toasts.success('Зал обновлён.')
    }
    modalOpen.value = false
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function remove(hall: Hall) {
  if (!window.confirm(`Удалить зал «${hall.name}»?`)) return
  try {
    await hallStore.remove(hall.id)
    toasts.success('Зал удалён.')
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function search() {
  hallStore.setSearch(query.value.search)
  await load()
}

async function setOrdering(value: string) {
  hallStore.setOrdering(value)
  await load()
}

async function prevPage() {
  hallStore.prevPage()
  await load()
}

async function nextPage() {
  hallStore.nextPage()
  await load()
}

load()
</script>

<template>
  <div class="page">
    <div class="head row">
      <div>
        <h1>Залы</h1>
        <div class="muted">Таблица залов (поиск, сортировка, CRUD)</div>
      </div>
      <div class="spacer" />
      <button v-if="auth.canManageCatalogue" class="btn-primary" type="button" @click="openCreate">
        Добавить
      </button>
    </div>

    <div class="card box">
      <div class="row filters">
        <input v-model="query.search" placeholder="Поиск…" @keydown.enter="search" />
        <button class="btn-ghost" type="button" @click="search">Найти</button>

        <div class="spacer" />

        <select :value="query.ordering" @change="setOrdering(getSelectValue($event))">
          <option value="name">Название (А→Я)</option>
          <option value="-name">Название (Я→А)</option>
          <option value="seats">Мест ↑</option>
          <option value="-seats">Мест ↓</option>
        </select>
      </div>

      <div class="muted meta">Всего: {{ count }}</div>

      <table class="table">
        <thead>
          <tr>
            <th style="width: 56px">ID</th>
            <th>Название</th>
            <th style="width: 120px">Мест</th>
            <th>Описание</th>
            <th v-if="auth.canManageCatalogue" style="width: 220px">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="items.length === 0">
            <td colspan="5" class="muted">Нет записей.</td>
          </tr>
          <tr v-for="hall in items" :key="hall.id">
            <td>{{ hall.id }}</td>
            <td class="title">{{ hall.name }}</td>
            <td>{{ hall.seats }}</td>
            <td class="muted">{{ hall.description || '—' }}</td>
            <td v-if="auth.canManageCatalogue">
              <div class="row">
                <button class="btn-ghost" type="button" @click="openEdit(hall)">Редактировать</button>
                <button class="btn-danger" type="button" @click="remove(hall)">Удалить</button>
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
      :open="modalOpen"
      :title="modalMode === 'create' ? 'Новый зал' : 'Редактирование'"
      @close="modalOpen = false"
    >
      <form class="form" @submit.prevent="save">
        <div class="grid">
          <label>
            <div class="label">Название *</div>
            <input v-model="form.name" required />
          </label>
          <label>
            <div class="label">Кол-во мест *</div>
            <input v-model.number="form.seats" type="number" min="1" required />
          </label>
          <label class="span">
            <div class="label">Описание</div>
            <textarea v-model="form.description" rows="4" />
          </label>
        </div>

        <div class="row">
          <button class="btn-primary" type="submit">Сохранить</button>
          <button class="btn-ghost" type="button" @click="modalOpen = false">Отмена</button>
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
  min-width: 240px;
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

.form {
  display: grid;
  gap: 12px;
}

.grid {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.span {
  grid-column: span 2;
}

@media (max-width: 720px) {
  .grid {
    grid-template-columns: 1fr;
  }
  .span {
    grid-column: auto;
  }
}

.label {
  font-weight: 850;
  margin-bottom: 6px;
}
</style>
