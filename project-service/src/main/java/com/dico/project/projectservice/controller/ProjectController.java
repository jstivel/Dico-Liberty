package com.dico.project.projectservice.controller;

import com.dico.project.projectservice.model.*;
import com.dico.project.projectservice.payload.request.CreateProjectRequest;
import com.dico.project.projectservice.payload.request.StatusUpdateRequest;
import com.dico.project.projectservice.payload.request.UpdateProjectRequest;
import com.dico.project.projectservice.payload.response.ProjectResponse;
import com.dico.project.projectservice.repository.PhotoRecordRepository;
import com.dico.project.projectservice.repository.ProjectRepository;
import com.dico.project.projectservice.service.GoogleDriveService; // <-- Importación
import com.dico.project.projectservice.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final ProjectService projectService; // <-- Inyectamos el nuevo servicio


    private final PhotoRecordRepository photoRecordRepository;

    private final GoogleDriveService googleDriveService;

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProjectResponse>> getAllProjects(@RequestHeader("Authorization") String authorizationHeader) {
        List<Project> projects = projectRepository.findAll();

        List<ProjectResponse> responses = projects.stream()
                //.map(projectService::mapToProjectResponse) // <-- Llamamos al servicio
                .map(project -> projectService.mapToProjectResponse(project, authorizationHeader))
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createProject(@Valid @RequestBody CreateProjectRequest request) {
        Project project = new Project();
        project.setProjectName(request.getProjectName());
        project.setCity(request.getCity());

        project.setEmpalmeriaTechnicianUsername(request.getEmpalmeriaTechnicianUsername());
        project.setExternalTechnicianUsername(request.getExternalTechnicianUsername());
        project.setInternalTechnicianUsername(request.getInternalTechnicianUsername());

        Project savedProject = projectRepository.save(project);

        return ResponseEntity.ok(projectService.mapToProjectResponse(savedProject)); // <-- Llamamos al servicio
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        Optional<Project> projectOptional = projectRepository.findById(id);
        if (projectOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: Proyecto no encontrado.");
        }
        projectRepository.deleteById(id);
        return ResponseEntity.noContent().build(); // 204 No Content para una eliminación exitosa
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProject(@PathVariable Long id, @RequestBody UpdateProjectRequest request) {
        Optional<Project> projectOptional = projectRepository.findById(id);
        if (projectOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: Proyecto no encontrado.");
        }

        Project project = projectOptional.get();

        // Actualizamos el proyecto solo con los datos que se envíen
        if (request.getProjectName() != null) {
            project.setProjectName(request.getProjectName());
        }
        if (request.getCity() != null) {
            project.setCity(request.getCity());
        }
        if (request.getExternalTechnicianUsername() != null) {
            project.setExternalTechnicianUsername(request.getExternalTechnicianUsername());
        }
        if (request.getInternalTechnicianUsername() != null) {
            project.setInternalTechnicianUsername(request.getInternalTechnicianUsername());
        }
        if (request.getEmpalmeriaTechnicianUsername() != null) {
            project.setEmpalmeriaTechnicianUsername(request.getEmpalmeriaTechnicianUsername());
        }
        if (request.getExternalStatus() != null) {
            project.setExternalStatus(request.getExternalStatus());
        }
        if (request.getInternalStatus() != null) {
            project.setInternalStatus(request.getInternalStatus());
        }
        if (request.getEmpalmeriaStatus() != null) {
            project.setEmpalmeriaStatus(request.getEmpalmeriaStatus());
        }

        Project updatedProject = projectRepository.save(project);
        return ResponseEntity.ok(projectService.mapToProjectResponse(updatedProject));
    }
    @GetMapping("/my-projects")
    @PreAuthorize("hasRole('TECHNICIAN')") // Solo los técnicos pueden ver sus proyectos
    public ResponseEntity<List<ProjectResponse>> getMyProjects() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        List<Project> projects = projectRepository.findByExternalTechnicianUsernameOrInternalTechnicianUsernameOrEmpalmeriaTechnicianUsername(
                username, username, username
        );

        List<ProjectResponse> responses = projects.stream()
                .map(projectService::mapToProjectResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }
    @PutMapping("/technician/updateStatus")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<?> updateProjectStatus(@RequestBody StatusUpdateRequest request, Principal principal) {
        try {
            // El nombre de usuario se obtiene directamente del token JWT
            String username = principal.getName();

            projectService.updateProjectStatus(
                    request.getId(),
                    request.getStatusToUpdate(),
                    request.getNewStatus(),
                    username
            );

            return ResponseEntity.ok("Estado del proyecto actualizado correctamente.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/record-photo")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<?> recordPhoto(
            @RequestParam("projectId") Long projectId,
            @RequestParam("phase") String phase,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description
    ) {
        Optional<Project> projectOptional = projectRepository.findById(projectId);
        if (projectOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: Proyecto no encontrado.");
        }

        // --- NUEVA VALIDACIÓN DE ARCHIVO ---
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body("Error: El archivo debe ser una imagen.");
        }
        // --- FIN DE LA NUEVA VALIDACIÓN ---

        Project project = projectOptional.get();

        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        try {
            String photoUrl = googleDriveService.uploadImage(file, project.getId(), project.getProjectName(), phase);

            PhotoRecord photoRecord = new PhotoRecord();
            photoRecord.setProject(project);
            photoRecord.setPhase(phase);

            // Asignamos el username directamente al campo
            photoRecord.setTechnicianUsername(username);

            photoRecord.setPhotoUrl(photoUrl);
            photoRecord.setDescription(description);

            photoRecordRepository.save(photoRecord);

            return ResponseEntity.ok("Registro fotográfico añadido exitosamente.");
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al subir el archivo.");
        }
    }
}