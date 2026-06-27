export const bookingRoutes = {
  list: () => '/bookings/',
  detail: (id: number) => `/bookings/${id}/`,
  confirm: (id: number) => `/bookings/${id}/confirm/`,
  cancel: (id: number) => `/bookings/${id}/cancel/`,
} as const
