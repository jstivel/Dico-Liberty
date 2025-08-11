package com.dico.project.projectservice.service;


import com.dico.project.projectservice.model.Project;
import com.dico.project.projectservice.model.ProjectStatus;
import com.dico.project.projectservice.payload.response.ProjectResponse;
import com.dico.project.projectservice.payload.response.TechnicianDTO;
import com.dico.project.projectservice.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.dico.project.projectservice.clients.AuthServiceClient;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
//@RequiredArgsConstructor
public class ProjectService {

    private final  ProjectRepository projectRepository;
    private final  AuthServiceClient authServiceClient;

    @Autowired
    public ProjectService(ProjectRepository projectRepository,AuthServiceClient authServiceClient) {
        this.authServiceClient = authServiceClient;
        this.projectRepository = projectRepository;
    }

    public ProjectResponse mapToProjectResponse(Project project,String authorizationHeader) {
        ProjectResponse response = new ProjectResponse();

        List<TechnicianDTO> technicians = authServiceClient.getTechnicians(authorizationHeader);

        Map<String, String> technicianNames = technicians.stream()
                .collect(Collectors.toMap(TechnicianDTO::getUsername, TechnicianDTO::getFullName, (existing, replacement) -> existing));

        response.setId(project.getId());
        response.setProjectName(project.getProjectName());
        response.setCity(project.getCity());
        response.setExternalStatus(project.getExternalStatus());
        response.setInternalStatus(project.getInternalStatus());
        response.setEmpalmeriaStatus(project.getEmpalmeriaStatus());

        // AHORA USAMOS DIRECTAMENTE LOS NOMBRES DE USUARIO GUARDADOS COMO STRING
        response.setExternalTechnicianName(technicianNames.getOrDefault(project.getExternalTechnicianUsername(), project.getExternalTechnicianUsername()));
        response.setInternalTechnicianName(technicianNames.getOrDefault(project.getInternalTechnicianUsername(), project.getInternalTechnicianUsername()));
        response.setEmpalmeriaTechnicianName(technicianNames.getOrDefault(project.getEmpalmeriaTechnicianUsername(), project.getEmpalmeriaTechnicianUsername()));

        // Mapeo de Nombres de Usuario (NUEVO)
        response.setExternalTechnicianUsername(project.getExternalTechnicianUsername());
        response.setInternalTechnicianUsername(project.getInternalTechnicianUsername());
        response.setEmpalmeriaTechnicianUsername(project.getEmpalmeriaTechnicianUsername());


        response.setCreatedAt(project.getCreatedAt());

        return response;
    }
    public ProjectResponse mapToProjectResponse(Project project) {
        ProjectResponse response = new ProjectResponse();

        response.setId(project.getId());
        response.setProjectName(project.getProjectName());
        response.setCity(project.getCity());
        response.setExternalStatus(project.getExternalStatus());
        response.setInternalStatus(project.getInternalStatus());
        response.setEmpalmeriaStatus(project.getEmpalmeriaStatus());

        // AHORA USAMOS DIRECTAMENTE LOS NOMBRES DE USUARIO GUARDADOS COMO STRING
        response.setExternalTechnicianName(project.getExternalTechnicianUsername());
        response.setInternalTechnicianName(project.getInternalTechnicianUsername());
        response.setEmpalmeriaTechnicianName(project.getEmpalmeriaTechnicianUsername());

        // Mapeo de Nombres de Usuario (NUEVO)
        response.setExternalTechnicianUsername(project.getExternalTechnicianUsername());
        response.setInternalTechnicianUsername(project.getInternalTechnicianUsername());
        response.setEmpalmeriaTechnicianUsername(project.getEmpalmeriaTechnicianUsername());


        response.setCreatedAt(project.getCreatedAt());

        return response;
    }
    public void updateProjectStatus(Long projectId, String statusToUpdate, String newStatus, String username) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado."));

        boolean canUpdate = false;

        if ("EXTERNAL".equalsIgnoreCase(statusToUpdate) && username.equals(project.getExternalTechnicianUsername())) {
            project.setExternalStatus(ProjectStatus.valueOf(newStatus).name());
            canUpdate = true;
        } else if ("INTERNAL".equalsIgnoreCase(statusToUpdate) && username.equals(project.getInternalTechnicianUsername())) {
            project.setInternalStatus(ProjectStatus.valueOf(newStatus).name());
            canUpdate = true;
        } else if ("EMPALMERIA".equalsIgnoreCase(statusToUpdate) && username.equals(project.getEmpalmeriaTechnicianUsername())) {
            project.setEmpalmeriaStatus(ProjectStatus.valueOf(newStatus).name());
            canUpdate = true;
        }

        if (!canUpdate) {
            throw new RuntimeException("Acceso denegado. No tienes permiso para actualizar esta fase del proyecto.");
        }

        projectRepository.save(project);
    }

}