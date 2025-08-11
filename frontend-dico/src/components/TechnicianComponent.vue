<template>
  <div>
    <h2 class="mb-4">Mis Proyectos Asignados</h2>
    <table class="table table-striped table-bordered">
      <thead class="table-dark">
      <tr>
        <th>ID</th>
        <th>Proyecto</th>
        <th>Ciudad</th>
        <th>Estado Externo</th>
        <th>Estado Interno</th>
        <th>Estado Empalmería</th>
        <th>Acciones</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="project in projects" :key="project.id">
        <td>{{ project.id }}</td>
        <td>{{ project.projectName }}</td>
        <td>{{ project.city }}</td>
        <td>
          <span v-if="!isAssignedToPhase(project, 'EXTERNAL')" class="text-muted">{{ project.externalStatus }}</span>
          <select v-else v-model="project.externalStatus" class="form-select">
            <option value="PENDIENTE">PENDING</option>
            <option value="IN_PROGRESS">IN_PROGRESS</option>
            <option value="DONE">DONE</option>
          </select>
        </td>
        <td>
          <span v-if="!isAssignedToPhase(project, 'INTERNAL')" class="text-muted">{{ project.internalStatus }}</span>
          <select v-else v-model="project.internalStatus" class="form-select">
            <option value="PENDIENTE">PENDING</option>
            <option value="IN_PROGRESS">IN_PROGRESS</option>
            <option value="DONE">DONE</option>
          </select>
        </td>
        <td>
          <span v-if="!isAssignedToPhase(project, 'EMPALMERIA')" class="text-muted">{{ project.empalmeriaStatus }}</span>
          <select v-else v-model="project.empalmeriaStatus" class="form-select">
            <option value="PENDIENTE">PENDING</option>
            <option value="IN_PROGRESS">IN_PROGRESS</option>
            <option value="DONE">DONE</option>
          </select>
        </td>
        <td>
          <div class="d-flex flex-column gap-2">
            <button @click="saveChanges(project)" class="btn btn-success btn-sm">Guardar</button>
            <button class="btn btn-info btn-sm" @click="uploadPhotoRecord(project)">
              Subir Registro Fotográfico
            </button>
            <button @click="selectProjectForPhoto(project.id)" class="btn btn-info btn-sm">Subir Foto</button>
            <button @click="registerMaterial(project)" class="btn btn-secondary btn-sm">Registrar material</button>
          </div>
        </td>
      </tr>
      </tbody>
    </table>

    <div v-if="selectedProjectId" class="mt-4 p-4 border rounded bg-light">
      <h3 class="mb-3">Subir Foto para el Proyecto #{{ selectedProjectId }}</h3>
      <form @submit.prevent="recordPhoto" enctype="multipart/form-data">
        <div class="mb-3">
          <label for="photoFile" class="form-label">Archivo de Foto</label>
          <input type="file" id="photoFile" @change="handleFileChange" class="form-control" required>
        </div>
        <div class="mb-3">
          <label for="photoPhase" class="form-label">Fase del Proyecto</label>
          <input type="text" id="photoPhase" v-model="photoForm.phase" class="form-control" required>
        </div>
        <div class="mb-3">
          <label for="photoDescription" class="form-label">Descripción (Opcional)</label>
          <textarea id="photoDescription" v-model="photoForm.description" class="form-control"></textarea>
        </div>
        <div class="d-flex">
          <button type="submit" class="btn btn-primary me-2">Subir Foto</button>
          <button @click="selectedProjectId = null" type="button" class="btn btn-secondary">Cancelar</button>
        </div>
      </form>
      <div v-if="message" class="mt-3 alert" :class="message.type === 'success' ? 'alert-success' : 'alert-danger'">
        {{ message.text }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '../services/api';
//import photo from './PhotoRecordComponent.vue';
import authService from '../services/authService.js'; // Importa el servicio de autenticación

//const router = useRouter();
const projects = ref([]);
const currentUser = ref(null);
const selectedProjectId = ref(null);
const photoForm = ref({
  phase: '',
  description: '',
  file: null,
});
const message = ref(null);

const fetchMyProjects = async () => {
  try {
    currentUser.value = authService.getCurrentUser(); // Obtenemos el usuario actual
    const response = await api.get('projects/my-projects');
    projects.value = response.data;
  } catch (error) {
    console.error("Error al cargar los proyectos del técnico:", error);
  }
};

const handleFileChange = (event) => {
  photoForm.value.file = event.target.files[0];
};

const selectProjectForPhoto = (projectId) => {
  selectedProjectId.value = projectId;
  message.value = null;
  photoForm.value = {
    phase: '',
    description: '',
    file: null,
  };
};

const recordPhoto = async () => {
  const formData = new FormData();
  formData.append('projectId', selectedProjectId.value);
  formData.append('phase', photoForm.value.phase);
  formData.append('file', photoForm.value.file);
  formData.append('description', photoForm.value.description);

  try {
    const response = await api.post('projects/record-photo', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });

    if (response.status === 200) {
      message.value = { text: 'Foto subida exitosamente.', type: 'success' };
      selectedProjectId.value = null;
    }
  } catch (error) {
    message.value = { text: 'Error al subir la foto. ' + (error.response?.data || error.message), type: 'danger' };
    console.error("Error al subir la foto:", error.response || error);
  }
};

// NUEVAS FUNCIONES
const isAssignedToPhase = (project, phase) => {
  if (!currentUser.value) return false;

  const username = currentUser.value.username;

  if (phase === 'EXTERNAL' && project.externalTechnicianUsername === username) return true;
  if (phase === 'INTERNAL' && project.internalTechnicianUsername === username) return true;
  if (phase === 'EMPALMERIA' && project.empalmeriaTechnicianUsername === username) return true;

  return false;
};

const saveChanges = async (project) => {
  const userRole = isAssignedToPhase(project, 'EXTERNAL') ? 'EXTERNAL' :
      isAssignedToPhase(project, 'INTERNAL') ? 'INTERNAL' :
          isAssignedToPhase(project, 'EMPALMERIA') ? 'EMPALMERIA' : null;

  if (!userRole) {
    alert('No tienes permiso para actualizar este proyecto.');
    return;
  }

  const newStatus = userRole === 'EXTERNAL' ? project.externalStatus :
      userRole === 'INTERNAL' ? project.internalStatus :
          project.empalmeriaStatus;

  const payload = {
    id: project.id,
    statusToUpdate: userRole,
    newStatus: newStatus
  };
  try {
    const response = await api.put('/projects/technician/updateStatus', payload);

    if (response.status === 200) {
      alert('Estado del proyecto actualizado con éxito.');
      fetchMyProjects(); // Recargamos los proyectos para ver los cambios
    }

  } catch (error) {
    console.error('Error al actualizar el estado del proyecto:', error.response || error);
    alert('Hubo un error al actualizar el estado del proyecto. Por favor, revisa la consola.');
  }
};
// const uploadPhotoRecord = (project) => {
//   // Usamos el router de Vue para navegar a una nueva ruta
//   photo.push({ name: 'photoRecord', params: { projectId: project.id } });
// };
const registerMaterial = (project) => {
  alert(`Registrar material para el proyecto ${project.id}`);
  // Aquí irá la lógica para abrir un modal de registro de materiales
};

onMounted(fetchMyProjects);
</script>