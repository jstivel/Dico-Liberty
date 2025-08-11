<template>
  <header class="bg-dark text-white p-3">
    <h1 class="h3">Gestor de Proyectos Telecom</h1>
  </header>

  <main class="container mt-4">
    <div v-if="!currentUser">
      <LoginComponent @login-success="handleLoginSuccess" />
    </div>
    <div v-else>
      <div class="d-flex justify-content-between align-items-center mb-3">
        <p class="mb-0">Bienvenido, {{ currentUser.username }}</p>
        <button @click="logout" class="btn btn-warning">Cerrar Sesión</button>
      </div>
      <hr />

      <div v-if="currentUser.roles.includes('ROLE_ADMIN')">
        <ProjectComponent />
      </div>
      <div v-else-if="currentUser.roles.includes('ROLE_TECHNICIAN')">
        <TechnicianComponent />
      </div>
      <div v-else>
        <p>Acceso no autorizado.</p>
      </div>
    </div>
  </main>
</template>

<script setup>

import { ref, onMounted } from 'vue';
import LoginComponent from './components/LoginComponent.vue';
import ProjectComponent from './components/ProjectComponent.vue';
import TechnicianComponent from './components/TechnicianComponent.vue';
import AuthService from './services/authService.js';

const currentUser = ref(null);

const handleLoginSuccess = () => {
  currentUser.value = AuthService.getCurrentUser();
};

const logout = () => {
  AuthService.logout();
  currentUser.value = null;
};

onMounted(() => {
  currentUser.value = AuthService.getCurrentUser();
});
</script>

<style scoped>
/* Los estilos de App.vue pueden permanecer igual */
</style>