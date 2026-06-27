import { ref } from 'vue'
import { defineStore } from 'pinia'

export type ToastType = 'success' | 'error' | 'info'

export interface ToastItem {
  id: number
  type: ToastType
  message: string
}

let nextId = 1

export const useToastsStore = defineStore('toasts', () => {
  const items = ref<ToastItem[]>([])

  function push(type: ToastType, message: string, timeoutMs = 4500): void {
    const id = nextId++
    items.value.push({ id, type, message })
    window.setTimeout(() => remove(id), timeoutMs)
  }

  function success(message: string): void {
    push('success', message)
  }

  function error(message: string): void {
    push('error', message)
  }

  function info(message: string): void {
    push('info', message)
  }

  function remove(id: number): void {
    items.value = items.value.filter((toast) => toast.id !== id)
  }

  function clear(): void {
    items.value = []
  }

  return {
    items,
    push,
    success,
    error,
    info,
    remove,
    clear,
  }
})
