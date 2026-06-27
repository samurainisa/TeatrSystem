export const sessionRoutes = {
  list: () => '/sessions/',
  detail: (id: number) => `/sessions/${id}/`,
} as const
