<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'

import { useAuthStore } from '@/features/auth/model/auth-store'
import type { ProfilePayload } from '@/features/auth/types'
import { getApiErrorMessage } from '@/shared/api/errors'
import { useToastsStore } from '@/shared/stores/toasts-store'

const auth = useAuthStore()
const toasts = useToastsStore()

const loading = ref(false)
const saving = ref(false)

const form = reactive<ProfilePayload>({
  first_name: '',
  last_name: '',
  email: '',
  phone: '',
})

function syncFromUser() {
  form.first_name = auth.user?.first_name || ''
  form.last_name = auth.user?.last_name || ''
  form.email = auth.user?.email || ''
  form.phone = auth.user?.phone || ''
}

async function load() {
  loading.value = true
  try {
    await auth.fetchMe()
    syncFromUser()
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  } finally {
    loading.value = false
  }
}

async function save() {
  saving.value = true
  try {
    await auth.updateMe({ ...form })
    toasts.success('Профиль обновлён.')
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="head row">
      <div>
        <h1>Профиль</h1>
        <div class="muted">Просмотр и редактирование личной информации</div>
      </div>
      <div class="spacer" />
      <button type="button" class="btn-ghost" :disabled="loading" @click="load">
        {{ loading ? 'Обновляем…' : 'Обновить' }}
      </button>
    </div>

    <div class="card box">
      <div class="grid">
        <div>
          <div class="label">Логин</div>
          <div class="value">{{ auth.user?.username }}</div>
        </div>
        <div>
          <div class="label">Роль</div>
          <div class="value">{{ auth.user?.role }}</div>
        </div>
      </div>

      <form class="form" @submit.prevent="save">
        <div class="grid">
          <label>
            <div class="label">Имя</div>
            <input v-model="form.first_name" />
          </label>
          <label>
            <div class="label">Фамилия</div>
            <input v-model="form.last_name" />
          </label>
          <label>
            <div class="label">Email</div>
            <input v-model="form.email" autocomplete="email" />
          </label>
          <label>
            <div class="label">Телефон</div>
            <input v-model="form.phone" autocomplete="tel" />
          </label>
        </div>

        <div class="row">
          <button type="submit" class="btn-primary" :disabled="saving">
            {{ saving ? 'Сохраняем…' : 'Сохранить' }}
          </button>
        </div>
      </form>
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

.box {
  padding: 16px;
}

.grid {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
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

.form {
  margin-top: 14px;
  display: grid;
  gap: 12px;
}
</style>
