import type { UserRole } from '@/shared/types/user'

export interface AppRouteMeta {
  public?: boolean
  requiresAuth?: boolean
  roles?: UserRole[]
}

declare module 'vue-router' {
  interface RouteMeta extends AppRouteMeta {}
}
