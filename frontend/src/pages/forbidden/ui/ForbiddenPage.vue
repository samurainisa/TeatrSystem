<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="container simple">
    <div class="card box">
      <h1>Доступ запрещён</h1>
      <p class="muted">У вашей роли нет прав на эту страницу.</p>
      <div class="row">
        <button class="btn-primary" type="button" @click="router.push('/plays')">На главную</button>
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
