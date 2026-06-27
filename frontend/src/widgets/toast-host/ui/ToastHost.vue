<script setup lang="ts">
import { computed } from 'vue'

import { useToastsStore } from '@/shared/stores/toasts-store'
import type { ToastType } from '@/shared/stores/toasts-store'

const toasts = useToastsStore()
const items = computed(() => toasts.items)

function typeClass(type: ToastType): string {
  if (type === 'success') return 'toast success'
  if (type === 'error') return 'toast error'
  return 'toast'
}
</script>

<template>
  <div class="toasts" aria-live="polite" aria-relevant="additions removals">
    <div v-for="toast in items" :key="toast.id" :class="typeClass(toast.type)">
      <div class="message">{{ toast.message }}</div>
      <button class="close btn-ghost" type="button" @click="toasts.remove(toast.id)">×</button>
    </div>
  </div>
</template>

<style scoped>
.toasts {
  position: fixed;
  top: 14px;
  right: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  z-index: 50;
  width: min(420px, calc(100vw - 28px));
}

.toast {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  padding: 12px 12px 12px 14px;
  border-radius: 14px;
  border: 1px solid var(--border);
  background: rgba(255, 253, 250, 0.92);
  box-shadow: var(--shadow);
  backdrop-filter: blur(6px);
}

.toast.success {
  border-color: rgba(79, 138, 109, 0.35);
}

.toast.error {
  border-color: rgba(184, 92, 92, 0.45);
}

.message {
  flex: 1 1 auto;
  font-weight: 650;
}

.close {
  border: 0;
  padding: 0 6px;
  font-size: 18px;
  line-height: 18px;
  border-radius: 10px;
}
</style>
