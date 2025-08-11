package com.dico.project.projectservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String projectName;
    private String city;

    private String externalStatus;
    private String internalStatus;
    private String empalmeriaStatus;

    // Asignación de técnicos por fase (ahora es una relación con la entidad Technician)

    @Column(name = "external_technician_username")
    private String externalTechnicianUsername;

    @Column(name = "internal_technician_username")
    private String internalTechnicianUsername;

    @Column(name = "empalmeria_technician_username")
    private String empalmeriaTechnicianUsername;

    // ... El resto de los campos de Project permanecen igual ...
    @Column(columnDefinition = "TEXT")
    private String externalObservations;
    @Column(columnDefinition = "TEXT")
    private String internalObservations;
    @Column(columnDefinition = "TEXT")
    private String empalmeriaObservations;

    private LocalDateTime createdAt;
    private LocalDateTime completionDate;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRecord> materialRecords = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PhotoRecord> photoRecords = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.externalStatus = "PENDIENTE";
        this.internalStatus = "PENDIENTE";
        this.empalmeriaStatus = "PENDIENTE";
    }
}