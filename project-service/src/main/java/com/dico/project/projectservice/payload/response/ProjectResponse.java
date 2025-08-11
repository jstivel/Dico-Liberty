package com.dico.project.projectservice.payload.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProjectResponse {

    private Long id;
    private String projectName;
    private String city;
    private String externalStatus;
    private String internalStatus;
    private String empalmeriaStatus;
    private String externalTechnicianName;
    private String internalTechnicianName;
    private String empalmeriaTechnicianName;

    // Nombres de usuario de los técnicos (estos son los que faltan)
    private String externalTechnicianUsername;
    private String internalTechnicianUsername;
    private String empalmeriaTechnicianUsername;

    private LocalDateTime createdAt;
}