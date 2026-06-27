<script setup lang="ts">
import { reactive, ref } from 'vue'
import { storeToRefs } from 'pinia'

import type { Play, PlayPayload } from '@/entities/play/types'
import { usePlayStore } from '@/entities/play/model/play-store'
import { useAuthStore } from '@/features/auth/model/auth-store'
import { getApiErrorMessage } from '@/shared/api/errors'
import { getSelectValue } from '@/shared/lib/dom'
import { useToastsStore } from '@/shared/stores/toasts-store'
import UiModal from '@/shared/ui/UiModal/UiModal.vue'

const auth = useAuthStore()
const toasts = useToastsStore()
const playStore = usePlayStore()
const { items, count, next, previous, loading, query, pageCount } = storeToRefs(playStore)

const modalOpen = ref(false)
const modalMode = ref<'create' | 'edit'>('create')
const currentId = ref<number | null>(null)
const form = reactive<PlayPayload>({
  title: '',
  genre: '',
  age_rating: '',
  duration_minutes: 60,
  description: '',
})

function resetForm() {
  form.title = ''
  form.genre = ''
  form.age_rating = ''
  form.duration_minutes = 60
  form.description = ''
  currentId.value = null
}

async function load() {
  try {
    await playStore.fetchList()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

function openCreate() {
  resetForm()
  modalMode.value = 'create'
  modalOpen.value = true
}

function openEdit(play: Play) {
  modalMode.value = 'edit'
  currentId.value = play.id
  form.title = play.title || ''
  form.genre = play.genre || ''
  form.age_rating = play.age_rating || ''
  form.duration_minutes = play.duration_minutes || 60
  form.description = play.description || ''
  modalOpen.value = true
}

async function save() {
  try {
    if (modalMode.value === 'create') {
      await playStore.create({ ...form })
      toasts.success('Спектакль добавлен.')
    } else if (currentId.value !== null) {
      await playStore.update(currentId.value, { ...form })
      toasts.success('Спектакль обновлён.')
    }
    modalOpen.value = false
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function remove(play: Play) {
  if (!window.confirm(`Удалить спектакль «${play.title}»?`)) return
  try {
    await playStore.remove(play.id)
    toasts.success('Спектакль удалён.')
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function search() {
  playStore.setSearch(query.value.search)
  await load()
}

async function setOrdering(value: string) {
  playStore.setOrdering(value)
  await load()
}

async function prevPage() {
  playStore.prevPage()
  await load()
}

async function nextPage() {
  playStore.nextPage()
  await load()
}

load()
</script>

<template>
  <div class="page">
    <div class="head row">
      <div>
        <h1>Спектакли</h1>
        <div class="muted">Таблица спектаклей (поиск, сортировка, CRUD)</div>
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
          <option value="title">Название (А→Я)</option>
          <option value="-title">Название (Я→А)</option>
          <option value="genre">Жанр (А→Я)</option>
          <option value="-genre">Жанр (Я→А)</option>
          <option value="duration_minutes">Длительность ↑</option>
          <option value="-duration_minutes">Длительность ↓</option>
        </select>
      </div>

      <div class="muted meta">Всего: {{ count }}</div>

      <table class="table">
        <thead>
          <tr>
            <th style="width: 56px">ID</th>
            <th>Название</th>
            <th style="width: 140px">Жанр</th>
            <th style="width: 140px">Возраст</th>
            <th style="width: 140px">Длительность</th>
            <th v-if="auth.canManageCatalogue" style="width: 220px">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="items.length === 0">
            <td colspan="6" class="muted">Нет записей.</td>
          </tr>
          <tr v-for="play in items" :key="play.id">
            <td>{{ play.id }}</td>
            <td>
              <div class="title">{{ play.title }}</div>
              <div class="muted desc">{{ play.description || '—' }}</div>
            </td>
            <td>{{ play.genre || '—' }}</td>
            <td>{{ play.age_rating || '—' }}</td>
            <td>{{ play.duration_minutes }} мин</td>
            <td v-if="auth.canManageCatalogue">
              <div class="row">
                <button class="btn-ghost" type="button" @click="openEdit(play)">Редактировать</button>
                <button class="btn-danger" type="button" @click="remove(play)">Удалить</button>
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
      :title="modalMode === 'create' ? 'Новый спектакль' : 'Редактирование'"
      @close="modalOpen = false"
    >
      <form class="form" @submit.prevent="save">
        <div class="grid">
          <label>
            <div class="label">Название *</div>
            <input v-model="form.title" required />
          </label>
          <label>
            <div class="label">Жанр</div>
            <input v-model="form.genre" />
          </label>
          <label>
            <div class="label">Возрастной рейтинг</div>
            <input v-model="form.age_rating" />
          </label>
          <label>
            <div class="label">Длительность (мин) *</div>
            <input v-model.number="form.duration_minutes" type="number" min="1" required />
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
