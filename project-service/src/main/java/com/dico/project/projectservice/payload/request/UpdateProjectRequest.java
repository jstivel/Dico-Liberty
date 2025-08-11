package com.dico.project.projectservice.payload.request;

import lombok.Data;

@Data
public class UpdateProjectRequest {

    private String projectName;
    private String city;
    private String externalTechnicianUsername;
    private String internalTechnicianUsername;
    private String empalmeriaTechnicianUsername;
    private String externalStatus;
    private String internalStatus;
    private String empalmeriaStatus;
}