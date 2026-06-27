export const authRoutes = {
  login: () => '/auth/login/',
  register: () => '/auth/register/',
  refresh: () => '/auth/refresh/',
  me: () => '/auth/me/',
} as const
