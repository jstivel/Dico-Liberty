<template>
  <div class="container my-5">
    <button @click="router.back()" class="btn btn-secondary mb-3">
      ← Volver a Proyectos
    </button>
    <h2>Registro Fotográfico para el Proyecto #{{ projectId }}</h2>

    <div class="card p-4">
      <form @submit.prevent="generateExcel">
        <div class="row g-3 mb-4">
          <div class="col-md-6">
            <label for="formato" class="form-label">Formato:</label>
            <select id="formato" class="form-select" v-model="form.formato" required>
              <option value="Preventivo">Preventivo</option>
              <option value="Recorredor">Recorredor</option>
              <option value="clientes interno">Clientes Interno</option>
              <option value="clientes externo">Clientes Externo</option>
              <option value="Factibilidades">Factibilidades</option>
              <option value="Cartera">Cartera</option>
            </select>
          </div>
          <div class="col-md-6">
            <label for="ejecutor" class="form-label">Ejecutor:</label>
            <select id="ejecutor" class="form-select" v-model="form.ejecutor" required>
              <option v-for="tecnico in tecnicos" :key="tecnico.username" :value="tecnico.username">
                {{ tecnico.fullName }}
              </option>
            </select>
          </div>
        </div>

        <div class="row g-3 mb-4">
          <div class="col-md-6" v-if="form.formato.includes('clientes') || form.formato === 'Factibilidades'">
            <label for="cliente" class="form-label">Nombre del Sitio:</label>
            <input type="text" id="cliente" class="form-control" v-model="form.cliente" required>
          </div>
          <div class="col-md-6">
            <label for="direccion" class="form-label">Dirección:</label>
            <input type="text" id="direccion" class="form-control" v-model="form.direccion" required>
          </div>
          <div class="col-md-6">
            <label for="fechaVisita" class="form-label">Fecha de la Visita:</label>
            <input type="date" id="fechaVisita" class="form-control" v-model="form.fechaVisita" required>
          </div>
        </div>

        <div class="mb-4">
          <label for="archivos" class="form-label">Subir Registros Fotográficos</label>
          <input type="file" id="archivos" multiple @change="handleFileChange" class="form-control" accept="image/*" required>
        </div>

        <div v-if="form.archivos.length" class="mb-4">
          <h5>Descripción de las Fotos</h5>
          <div v-for="(file, index) in form.archivos" :key="index" class="row align-items-center mb-2">
            <div class="col-md-3">
              <img :src="file.url" alt="Vista Previa" class="img-thumbnail" style="height: 100px;">
            </div>
            <div class="col-md-9">
              <label :for="'descripcion-' + index" class="form-label">Descripción para {{ file.name }}</label>
              <input type="text" :id="'descripcion-' + index" class="form-control" v-model="form.descripciones[index]">
            </div>
          </div>
        </div>

        <button type="submit" class="btn btn-primary">Generar y Descargar Excel</button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import api from '../services/api';
import authService from '../services/authService.js';

const router = useRouter();
const route = useRoute();
const projectId = route.params.projectId;

const tecnicos = ref([]);
const form = ref({
  formato: 'Preventivo',
  ejecutor: '',
  direccion: '',
  fechaVisita: '',
  cliente: '',
  archivos: [],
  descripciones: [],
});

const fetchTechnicians = async () => {
  try {
    const response = await api.get('/auth/technicians');
    tecnicos.value = response.data;
    if (tecnicos.value.length > 0) {
      form.value.ejecutor = tecnicos.value[0].username;
    }
  } catch (error) {
    console.error('Error al cargar la lista de técnicos:', error);
  }
};

const handleFileChange = (event) => {
  form.value.archivos = [];
  form.value.descripciones = [];

  for (const file of event.target.files) {
    const url = URL.createObjectURL(file);
    form.value.archivos.push({ file, name: file.name, url });
    form.value.descripciones.push(''); // Inicializamos la descripción vacía
  }
};

const generateExcel = async () => {
  if (!form.value.archivos.length) {
    alert('Por favor, sube al menos una foto.');
    return;
  }

  const formData = new FormData();
  formData.append('projectId', projectId);
  formData.append('formato', form.value.formato);
  formData.append('ejecutor', form.value.ejecutor);
  formData.append('direccion', form.value.direccion);
  formData.append('fechaVisita', form.value.fechaVisita);

  if (form.value.cliente) {
    formData.append('cliente', form.value.cliente);
  }

  // Agregar cada archivo y su descripción al FormData
  form.value.archivos.forEach((fileObj, index) => {
    formData.append('files', fileObj.file);
    formData.append('descriptions', form.value.descripciones[index]);
  });

  try {
    const response = await api.post('/projects/record-photo', formData, {
      responseType: 'blob', // Importante para descargar el archivo
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    // Crear un enlace temporal para descargar el archivo
    const url = window.URL.createObjectURL(new Blob([response.data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'RegistroFotografico.xlsx');
    document.body.appendChild(link);
    link.click();
    link.remove();

    alert('Excel generado y descargado con éxito.');

  } catch (error) {
    console.error('Error al generar el Excel:', error.response || error);
    alert('Ocurrió un error al generar el archivo. Por favor, revisa la consola.');
  }
};

onMounted(() => {
  fetchTechnicians();
});
</script>

<style scoped>
.img-thumbnail {
  object-fit: cover;
  width: 100%;
}
</style>