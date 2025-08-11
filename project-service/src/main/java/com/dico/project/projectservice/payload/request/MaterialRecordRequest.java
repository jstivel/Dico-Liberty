package com.dico.project.projectservice.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MaterialRecordRequest {
    @NotNull
    private Long projectId;

    @NotBlank
    private String phase; // "tendido_externo", "tendido_interno", "empalmeria"

    @NotBlank
    private String item;

    @NotNull
    private int quantity;
}