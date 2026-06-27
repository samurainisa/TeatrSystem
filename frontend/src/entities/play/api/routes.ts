export const playRoutes = {
  list: () => '/plays/',
  detail: (id: number) => `/plays/${id}/`,
} as const
