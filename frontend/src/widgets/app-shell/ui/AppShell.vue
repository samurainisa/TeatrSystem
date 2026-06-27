<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/features/auth/model/auth-store'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const roleLabel = computed(() => {
  const role = auth.role
  if (role === 'admin') return 'Администратор'
  if (role === 'manager') return 'Менеджер'
  if (role === 'cashier') return 'Кассир'
  if (role === 'spectator') return 'Зритель'
  return '—'
})

const navItems = computed(() => {
  const items = [
    { to: '/plays', label: 'Спектакли' },
    { to: '/halls', label: 'Залы' },
    { to: '/sessions', label: 'Сеансы' },
    { to: '/bookings', label: 'Бронирования' },
    { to: '/stats', label: 'Статистика' },
  ]
  if (auth.isAdmin) items.splice(4, 0, { to: '/admin/users', label: 'Пользователи' })
  return items
})

function logout() {
  auth.logout()
  router.push({ name: 'login', query: { next: route.fullPath } })
}
</script>

<template>
  <div class="shell">
    <header class="header">
      <div class="container header-inner">
        <div class="brand">
          <div class="title">Teatr</div>
          <div class="subtitle muted">информационно-справочная система</div>
        </div>

        <div class="spacer" />

        <div class="user">
          <div class="badge">
            {{ auth.user?.username || '—' }}
            <span class="dot">•</span>
            {{ roleLabel }}
          </div>
          <router-link class="link" to="/profile">Профиль</router-link>
          <button class="btn-ghost" type="button" @click="logout">Выйти</button>
        </div>
      </div>
    </header>

    <nav class="nav">
      <div class="container nav-inner">
        <router-link v-for="item in navItems" :key="item.to" class="nav-link" :to="item.to">
          {{ item.label }}
        </router-link>
      </div>
    </nav>

    <main class="container">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.shell {
  min-height: 100vh;
}

.header {
  position: sticky;
  top: 0;
  z-index: 10;
  background: rgba(246, 241, 237, 0.92);
  backdrop-filter: blur(6px);
  border-bottom: 1px solid var(--border);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 18px;
  padding-top: 16px;
  padding-bottom: 12px;
}

.brand .title {
  font-weight: 900;
  letter-spacing: 0.6px;
}
.brand .subtitle {
  font-size: 0.9rem;
}

.user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.link {
  font-weight: 750;
}

.dot {
  opacity: 0.6;
}

.nav {
  border-bottom: 1px solid var(--border);
  background: rgba(255, 253, 250, 0.6);
}

.nav-inner {
  display: flex;
  gap: 10px;
  padding-top: 10px;
  padding-bottom: 10px;
  flex-wrap: wrap;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 12px;
  border: 1px solid transparent;
  font-weight: 750;
  color: var(--text);
}

.nav-link.router-link-active {
  border-color: var(--border);
  background: rgba(126, 143, 166, 0.12);
}
</style>
