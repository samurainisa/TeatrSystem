export const adminUserRoutes = {
  list: () => '/admin/users/',
  detail: (id: number) => `/admin/users/${id}/`,
} as const
