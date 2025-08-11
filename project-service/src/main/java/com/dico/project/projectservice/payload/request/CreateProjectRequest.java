package com.dico.project.projectservice.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateProjectRequest {

    @NotBlank
    private String projectName;

    @NotBlank
    private String city;

    private String externalTechnicianUsername;
    private String internalTechnicianUsername;
    private String empalmeriaTechnicianUsername;
}

