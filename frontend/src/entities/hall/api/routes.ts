export const hallRoutes = {
  list: () => '/halls/',
  detail: (id: number) => `/halls/${id}/`,
} as const
