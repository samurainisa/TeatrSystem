<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/features/auth/model/auth-store'
import type { LoginPayload } from '@/features/auth/types'
import { getApiErrorMessage } from '@/shared/api/errors'
import { useToastsStore } from '@/shared/stores/toasts-store'

const auth = useAuthStore()
const toasts = useToastsStore()
const router = useRouter()
const route = useRoute()

const loading = ref(false)
const form = reactive<LoginPayload>({
  username: '',
  password: '',
})

async function submit() {
  loading.value = true
  try {
    await auth.login(form)
    const next = typeof route.query.next === 'string' ? route.query.next : '/plays'
    await router.replace(next)
    toasts.success('Вы вошли в систему.')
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
      <h1>Вход</h1>
      <p class="muted">Доступ к функциям системы возможен только после авторизации.</p>

      <form class="form" @submit.prevent="submit">
        <label>
          <div class="label">Логин</div>
          <input v-model="form.username" autocomplete="username" required />
        </label>

        <label>
          <div class="label">Пароль</div>
          <input v-model="form.password" type="password" autocomplete="current-password" required />
        </label>

        <div class="row">
          <button class="btn-primary" type="submit" :disabled="loading">
            {{ loading ? 'Входим…' : 'Войти' }}
          </button>
          <div class="spacer" />
          <router-link to="/register">Регистрация</router-link>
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
  width: min(520px, 100%);
  padding: 18px 18px 16px;
}

h1 {
  margin: 0 0 6px;
  letter-spacing: 0.3px;
}

.form {
  display: grid;
  gap: 12px;
  margin-top: 14px;
}

.label {
  font-weight: 800;
  margin-bottom: 6px;
}
</style>
