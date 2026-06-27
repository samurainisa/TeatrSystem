<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="container simple">
    <div class="card box">
      <h1>Страница не найдена</h1>
      <p class="muted">Проверьте адрес или перейдите в меню.</p>
      <div class="row">
        <button class="btn-primary" type="button" @click="router.push('/plays')">На главную</button>
        <button type="button" class="btn-ghost" @click="router.back()">Назад</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.simple {
  min-height: 100vh;
  display: grid;
  place-items: center;
}
.box {
  width: min(560px, 100%);
  padding: 18px;
}
h1 {
  margin: 0 0 8px;
}
</style>
