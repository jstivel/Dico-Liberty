<template>
  <div>
    <h2>Login</h2>
    <form @submit.prevent="handleLogin">
      <div>
        <label for="username">Usuario:</label>
        <input type="text" id="username" v-model="user.username" required />
      </div>
      <div>
        <label for="password">Contraseña:</label>
        <input type="password" id="password" v-model="user.password" required />
      </div>
      <button type="submit">Iniciar Sesión</button>
    </form>
    <div v-if="message" class="message">{{ message }}</div>
  </div>
</template>

<script>
import { ref } from 'vue';
import AuthService from '../services/authService.js';

export default {
  setup(props, { emit }) {
    const user = ref({
      username: '',
      password: ''
    });
    const message = ref('');

    const handleLogin = async () => {
      try {
        const response = await AuthService.login(user.value.username, user.value.password);
        // Si el login es exitoso, emitimos un evento para que el componente padre lo sepa.
        emit('login-success');
        message.value = 'Inicio de sesión exitoso.';
      } catch (error) {
        message.value = 'Error en el inicio de sesión. Verifica tus credenciales.';
        console.error("Error en el login:", error.response || error);
      }
    };

    return {
      user,
      message,
      handleLogin,
    };
  },
};
</script>

<style scoped>
/* Estilos básicos para el formulario */
form div {
  margin-bottom: 1rem;
}
.message {
  margin-top: 1rem;
  color: red;
}
</style>