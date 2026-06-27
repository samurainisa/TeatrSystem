<script setup lang="ts">
import { reactive, ref } from 'vue'
import { storeToRefs } from 'pinia'

import { useAdminUsersStore } from '@/features/admin-users/model/admin-users-store'
import type { AdminUserUpdatePayload } from '@/features/auth/types'
import { getApiErrorMessage } from '@/shared/api/errors'
import { getSelectValue } from '@/shared/lib/dom'
import { formatDateTime } from '@/shared/lib/format'
import type { User } from '@/shared/types/user'
import { useToastsStore } from '@/shared/stores/toasts-store'
import UiModal from '@/shared/ui/UiModal/UiModal.vue'

const toasts = useToastsStore()
const adminUsersStore = useAdminUsersStore()
const { items, count, next, previous, loading, query, pageCount } = storeToRefs(adminUsersStore)

const modalOpen = ref(false)
const current = ref<User | null>(null)
const form = reactive<AdminUserUpdatePayload>({
  email: '',
  first_name: '',
  last_name: '',
  phone: '',
  role: 'spectator',
  is_active: true,
})

async function load() {
  try {
    await adminUsersStore.fetchList()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

function openEdit(user: User) {
  current.value = user
  form.email = user.email || ''
  form.first_name = user.first_name || ''
  form.last_name = user.last_name || ''
  form.phone = user.phone || ''
  form.role = user.role || 'spectator'
  form.is_active = Boolean(user.is_active)
  modalOpen.value = true
}

async function save() {
  if (!current.value) return
  try {
    await adminUsersStore.update(current.value.id, { ...form })
    modalOpen.value = false
    toasts.success('Пользователь обновлён.')
    await load()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  }
}

async function search() {
  adminUsersStore.setSearch(query.value.search)
  await load()
}

async function setOrdering(value: string) {
  adminUsersStore.setOrdering(value)
  await load()
}

async function prevPage() {
  adminUsersStore.prevPage()
  await load()
}

async function nextPage() {
  adminUsersStore.nextPage()
  await load()
}

load()
</script>

<template>
  <div class="page">
    <div class="head row">
      <div>
        <h1>Пользователи</h1>
        <div class="muted">Доступно только администратору (изменение ролей)</div>
      </div>
    </div>

    <div class="card box">
      <div class="row filters">
        <input v-model="query.search" placeholder="Поиск…" @keydown.enter="search" />
        <button class="btn-ghost" type="button" @click="search">Найти</button>

        <div class="spacer" />

        <select :value="query.ordering" @change="setOrdering(getSelectValue($event))">
          <option value="id">ID ↑</option>
          <option value="-id">ID ↓</option>
          <option value="username">Логин (А→Я)</option>
          <option value="-username">Логин (Я→А)</option>
          <option value="role">Роль (А→Я)</option>
          <option value="-role">Роль (Я→A)</option>
          <option value="date_joined">Регистрация ↑</option>
          <option value="-date_joined">Регистрация ↓</option>
        </select>
      </div>

      <div class="muted meta">Всего: {{ count }}</div>

      <table class="table">
        <thead>
          <tr>
            <th style="width: 70px">ID</th>
            <th style="width: 160px">Логин</th>
            <th>Контакты</th>
            <th style="width: 140px">Роль</th>
            <th style="width: 130px">Активен</th>
            <th style="width: 180px">Регистрация</th>
            <th style="width: 160px">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="items.length === 0">
            <td colspan="7" class="muted">Нет записей.</td>
          </tr>
          <tr v-for="user in items" :key="user.id">
            <td>{{ user.id }}</td>
            <td class="strong">{{ user.username }}</td>
            <td>
              <div>{{ user.email || '—' }}</div>
              <div class="muted">{{ user.phone || '—' }}</div>
              <div class="muted">{{ [user.first_name, user.last_name].filter(Boolean).join(' ') || '—' }}</div>
            </td>
            <td>{{ user.role }}</td>
            <td>
              <span :class="['badge', user.is_active ? 'ok' : 'danger']">{{ user.is_active ? 'Да' : 'Нет' }}</span>
            </td>
            <td>{{ formatDateTime(user.date_joined) }}</td>
            <td>
              <button class="btn-ghost" type="button" @click="openEdit(user)">Редактировать</button>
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

    <UiModal :open="modalOpen" title="Редактирование пользователя" @close="modalOpen = false">
      <form class="form" @submit.prevent="save">
        <div class="grid">
          <div class="item">
            <div class="label">Логин</div>
            <div class="value">{{ current?.username }}</div>
          </div>
          <label>
            <div class="label">Роль *</div>
            <select v-model="form.role" required>
              <option value="spectator">spectator</option>
              <option value="cashier">cashier</option>
              <option value="manager">manager</option>
              <option value="admin">admin</option>
            </select>
          </label>
          <label>
            <div class="label">Email</div>
            <input v-model="form.email" />
          </label>
          <label>
            <div class="label">Телефон</div>
            <input v-model="form.phone" />
          </label>
          <label>
            <div class="label">Имя</div>
            <input v-model="form.first_name" />
          </label>
          <label>
            <div class="label">Фамилия</div>
            <input v-model="form.last_name" />
          </label>
          <label class="row check">
            <input v-model="form.is_active" type="checkbox" />
            <span class="label">Активен</span>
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

.strong {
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

.value {
  padding: 10px 12px;
  border: 1px solid var(--border);
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.5);
}
</style>
