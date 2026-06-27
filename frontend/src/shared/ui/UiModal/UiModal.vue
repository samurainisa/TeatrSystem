<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'

interface Props {
  title?: string
  open?: boolean
}

withDefaults(defineProps<Props>(), {
  title: '',
  open: false,
})

const emit = defineEmits<{
  close: []
}>()

function onKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') emit('close')
}

onMounted(() => window.addEventListener('keydown', onKeydown))
onUnmounted(() => window.removeEventListener('keydown', onKeydown))
</script>

<template>
  <teleport to="body">
    <div v-if="open" class="overlay" role="dialog" aria-modal="true" @click.self="emit('close')">
      <div class="modal card">
        <div class="head">
          <div class="title">{{ title }}</div>
          <button class="btn-ghost" type="button" @click="emit('close')">Закрыть</button>
        </div>
        <div class="body">
          <slot />
        </div>
      </div>
    </div>
  </teleport>
</template>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  background: rgba(30, 22, 18, 0.35);
  backdrop-filter: blur(3px);
  display: grid;
  place-items: center;
  padding: 16px;
  z-index: 40;
}

.modal {
  width: min(720px, 100%);
  padding: 16px;
}

.head {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border);
}

.title {
  flex: 1 1 auto;
  font-weight: 850;
  font-size: 1.05rem;
}

.body {
  padding-top: 14px;
}
</style>
