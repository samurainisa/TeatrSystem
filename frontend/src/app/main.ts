import { createApp } from 'vue'

import App from '@/app/App.vue'
import pinia from '@/app/providers/pinia'
import router from '@/app/router'
import '@/app/styles/index.css'

import { httpClient } from '@/shared/api/http-client'
import { useToastsStore } from '@/shared/stores/toasts-store'
import { useAuthStore } from '@/features/auth/model/auth-store'

const app = createApp(App).use(pinia).use(router)

const auth = useAuthStore()
auth.hydrate()

httpClient.setupInterceptors({
  getAccessToken: () => auth.access,
  getRefreshToken: () => auth.refresh,
  refreshAccess: () => auth.refreshAccess(),
  onSessionExpired: () => {
    auth.logout()
    useToastsStore().error('Сессия истекла. Войдите снова.')
  },
  onServerError: () => {
    useToastsStore().error('Ошибка сервера. Попробуйте позже.')
  },
})

app.mount('#app')
