<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/features/auth/model/auth-store'
import type { RegisterPayload } from '@/features/auth/types'
import { getApiErrorMessage } from '@/shared/api/errors'
import { useToastsStore } from '@/shared/stores/toasts-store'

const auth = useAuthStore()
const toasts = useToastsStore()
const router = useRouter()
const route = useRoute()

const loading = ref(false)
const form = reactive<RegisterPayload>({
  username: '',
  email: '',
  first_name: '',
  last_name: '',
  phone: '',
  password: '',
  password2: '',
})

async function submit() {
  loading.value = true
  try {
    await auth.register(form)
    const next = typeof route.query.next === 'string' ? route.query.next : '/plays'
    await router.replace(next)
    toasts.success('Аккаунт создан.')
  } catch (error) {
    toasts.error(getApiErrorMessage(error))
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="container auth">
    <div class="card auth-card">
      <h1>Регистрация</h1>
      <p class="muted">После регистрации вы войдёте автоматически.</p>

      <form class="form" @submit.prevent="submit">
        <div class="grid">
          <label>
            <div class="label">Логин *</div>
            <input v-model="form.username" autocomplete="username" required />
          </label>
          <label>
            <div class="label">Email</div>
            <input v-model="form.email" autocomplete="email" />
          </label>
          <label>
            <div class="label">Имя</div>
            <input v-model="form.first_name" autocomplete="given-name" />
          </label>
          <label>
            <div class="label">Фамилия</div>
            <input v-model="form.last_name" autocomplete="family-name" />
          </label>
          <label>
            <div class="label">Телефон</div>
            <input v-model="form.phone" autocomplete="tel" />
          </label>
          <div />
          <label>
            <div class="label">Пароль *</div>
            <input v-model="form.password" type="password" autocomplete="new-password" required />
          </label>
          <label>
            <div class="label">Повторите пароль *</div>
            <input v-model="form.password2" type="password" autocomplete="new-password" required />
          </label>
        </div>

        <div class="row">
          <button class="btn-primary" type="submit" :disabled="loading">
            {{ loading ? 'Создаём…' : 'Создать аккаунт' }}
          </button>
          <div class="spacer" />
          <router-link to="/login">Назад ко входу</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.auth {
  min-height: 100vh;
  display: grid;
  place-items: center;
}

.auth-card {
  width: min(720px, 100%);
  padding: 18px;
}

h1 {
  margin: 0 0 6px;
}

.form {
  display: grid;
  gap: 14px;
  margin-top: 14px;
}

.grid {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

@media (max-width: 640px) {
  .grid {
    grid-template-columns: 1fr;
  }
}

.label {
  font-weight: 800;
  margin-bottom: 6px;
}
</style>
